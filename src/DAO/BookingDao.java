package DAO;

import static DAO.Jdbc.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import model.ServiceRequestModel;

public final class BookingDao {
    public record Job(int id, int owner, String customer, int providerId, String provider,
                      String category, String title, String description, LocalDate date,
                      String time, String location, String status, int rating, String review,
                      Timestamp completed,String service,java.math.BigDecimal price,Timestamp paid) {
        public String toString() { return "#"+id+"   "+status+"   "+date+"   "+title; }
        public String details() {
            return this+"\n"+category+"\n"+description+"\n"+time+"\n"+location+
                "\nCustomer: "+customer+"\nProvider: "+(provider==null?"Not assigned":provider)+
                (price==null?"":"\n"+service+" | USD "+price+(paid==null?" | Unpaid":" | Paid "+paid))+
                (completed==null?"":"\nCompleted: "+completed)+
                (rating==0?"":"\nReview: "+rating+"/5   "+review);
        }
    }
    public enum Action { ASSIGN, CONFIRM, COMPLETE, CANCEL, REVIEW, EDIT }

    private boolean provider(Connection db,int id) throws SQLException {
        try(var p=db.prepareStatement("SELECT user_id FROM provider_accounts WHERE user_id=?")) {
            p.setInt(1,id);
            try(var r=p.executeQuery()){ return r.next(); }
        }
    }
    public String providerName(int actor) throws SQLException {
        try(var db=open(); var p=bind(db,"SELECT username FROM users JOIN provider_accounts ON user_id=id WHERE id=?",actor);
            var r=p.executeQuery()){
            check(r.next(),"Provider account unavailable.");
            return r.getString(1);
        }
    }
    public boolean isProvider(int id) throws SQLException {
        try(var db=open()){ return provider(db,id); }
    }
    public List<Job> list(int actor, boolean asProvider) throws SQLException {
        check(actor>0,"Sign in first.");
        var jobs=new ArrayList<Job>();
        String sql="""
            SELECT s.*, c.username AS customer, b.provider_id, v.username AS provider,
                   b.rating, b.review, b.completed_at,t.service_title,t.amount,t.paid_at
            FROM service_requests s JOIN users c ON c.id=s.user_id
            LEFT JOIN bookings b ON b.request_id=s.id
            LEFT JOIN booking_terms t ON t.request_id=s.id
            LEFT JOIN users v ON v.id=b.provider_id
            WHERE
            """+(asProvider?"b.provider_id=?":"s.user_id=?")+" ORDER BY s.id DESC";
        try(var db=open(); var p=db.prepareStatement(sql)) {
            check(provider(db,actor)==asProvider,"This account cannot access that list.");
            p.setInt(1,actor);
            try(var r=p.executeQuery()){
                while(r.next()) jobs.add(new Job(r.getInt("id"),r.getInt("user_id"),r.getString("customer"),
                    r.getInt("provider_id"),r.getString("provider"),r.getString("category"),r.getString("title"),
                    r.getString("description"),r.getObject("preferred_date",LocalDate.class),r.getString("time_window"),
                    r.getString("location"),r.getString("status"),r.getInt("rating"),r.getString("review"),r.getTimestamp("completed_at"),r.getString("service_title"),r.getBigDecimal("amount"),r.getTimestamp("paid_at")));
            }
        }
        return jobs;
    }

    public void act(int actor, Job job, Action action) throws SQLException {
        change(actor,job,action,0,null,null,null);
    }
    public void assign(int actor, Job job, MarketDao.Entry offer) throws SQLException {
        check(offer!=null,"Choose a matching listing.");
        change(actor,job,Action.ASSIGN,offer.provider(),null,null,offer);
    }
    public void edit(int actor, Job job, ServiceRequestModel replacement) throws SQLException {
        change(actor,job,Action.EDIT,0,null,replacement,null);
    }
    public void review(int actor, Job job, int rating, String text) throws SQLException {
        change(actor,job,Action.REVIEW,rating,text,null,null);
    }

    // Lock the request first in every operation and reject stale UI selections.
    private void change(int actor, Job job, Action action, int choice, String text, ServiceRequestModel edit, MarketDao.Entry offer) throws SQLException {
        check(actor>0 && job!=null,"Select a request first.");
        try(var db=open()) {
            db.setAutoCommit(false);
            try {
                String sql="SELECT * FROM service_requests WHERE id=? FOR UPDATE";
                int owner;
                String state;
                LocalDate date;
                try(var p=db.prepareStatement(sql)) {
                    p.setInt(1,job.id());
                    try(var r=p.executeQuery()){
                        check(r.next(),"Request unavailable.");
                        owner=r.getInt("user_id");
                        state=r.getString("status");
                        date=r.getObject("preferred_date",LocalDate.class);
                        check(state.equals(job.status()) && Objects.equals(date,job.date()) &&
                            Objects.equals(r.getString("title"),job.title()) && Objects.equals(r.getString("description"),job.description()) &&
                            Objects.equals(r.getString("category"),job.category()) && Objects.equals(r.getString("time_window"),job.time()) &&
                            Objects.equals(r.getString("location"),job.location()),"This request changed. Refresh and try again.");
                    }
                }
                boolean isProvider=provider(db,actor);
                boolean customer=!isProvider && actor==owner;
                int assigned=0;
                try(var p=db.prepareStatement("SELECT provider_id FROM bookings WHERE request_id=?")){
                    p.setInt(1,job.id());
                    try(var r=p.executeQuery()){ if(r.next()) assigned=r.getInt(1); }
                }
                boolean worker=isProvider && actor==assigned;
                String next=null;
                switch(action) {
                    case EDIT -> {
                        check(customer && state.equals("Pending") && assigned==0 && edit!=null,"Only your pending requests can be edited.");
                        check(edit.getPreferredDate()!=null && !edit.getPreferredDate().isBefore(LocalDate.now())
                            && !edit.getTitle().isBlank() && !edit.getDescription().isBlank() && !edit.getLocation().isBlank(),
                            "Check the request details and date.");
                        try (var category = bind(db, "SELECT label FROM market_categories WHERE label=?", edit.getCategory());
                             var rows = category.executeQuery()) {
                            check(rows.next(), "Select an available service category.");
                        }
                        update(db,"UPDATE service_requests SET category=?,title=?,description=?,preferred_date=?,time_window=?,location=? WHERE id=? AND user_id=?",
                            edit.getCategory(),edit.getTitle(),edit.getDescription(),edit.getPreferredDate(),edit.getTimeWindow(),edit.getLocation(),job.id(),actor);
                    }
                    case ASSIGN -> {
                        check(customer && state.equals("Pending") && assigned==0,"Only pending requests can be assigned.");
                        check(date!=null && !date.isBefore(LocalDate.now()),"Edit the request and select a current or future date.");
                        check(choice!=actor && provider(db,choice),"Choose an existing provider.");
                        update(db,"INSERT INTO bookings(request_id,provider_id) VALUES(?,?)",job.id(),choice);
                        check(offer!=null && offer.kind()==MarketDao.Kind.Listing && job.category().equals(offer.category()),"Choose a matching listing.");
                        MarketDao.recordTerms(db,job.id(),offer);
                        next="Assigned";
                    }
                    case CONFIRM -> {
                        check(worker && state.equals("Assigned"),"Only the selected provider can confirm an assignment.");
                        check(date!=null && !date.isBefore(LocalDate.now()),"This request has expired. Decline it instead.");
                        update(db,"UPDATE bookings SET confirmed_at=CURRENT_TIMESTAMP WHERE request_id=?",job.id());
                        next="Confirmed";
                    }
                    case COMPLETE -> {
                        check(worker && state.equals("Confirmed"),"Only a confirmed booking can be completed by its provider.");
                        check(date!=null && !date.isAfter(LocalDate.now()),"Wait until the service date to mark it complete.");
                        update(db,"UPDATE bookings SET completed_at=CURRENT_TIMESTAMP WHERE request_id=?",job.id());
                        next="Completed";
                    }
                    case CANCEL -> {
                        check((customer || worker) && Set.of("Pending","Assigned","Confirmed").contains(state),"This request cannot be cancelled.");
                        try(var guard=bind(db,"SELECT request_id FROM booking_terms WHERE request_id=? AND (checkout_id IS NOT NULL OR paid_at IS NOT NULL) FOR UPDATE",job.id());var r=guard.executeQuery()){
                            check(!r.next(),"A payment is pending or paid. Resolve checkout first.");
                        }
                        if(assigned>0) update(db,"UPDATE bookings SET cancelled_at=CURRENT_TIMESTAMP WHERE request_id=?",job.id());
                        next="Cancelled";
                    }
                    case REVIEW -> {
                        check(customer && state.equals("Completed") && choice>=1 && choice<=5 && text!=null && text.length()<=500,
                                "Only completed bookings can be reviewed. Use 1 to 5 stars and up to 500 characters.");
                        check(update(db,"UPDATE bookings SET rating=?,review=? WHERE request_id=? AND rating IS NULL",choice,text.strip(),job.id())==1,
                                "This booking has already been reviewed.");
                    }
                }
                if(next!=null) check(update(db,"UPDATE service_requests SET status=? WHERE id=? AND status=?",next,job.id(),state)==1,
                        "Request changed. Refresh the list.");
                db.commit();
            } catch(SQLException | RuntimeException ex) {
                db.rollback();
                throw ex;
            }
        }
    }
}