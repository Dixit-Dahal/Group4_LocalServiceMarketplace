package DAO;

import static DAO.Jdbc.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public final class MarketDao {
    public enum Kind { Skill, Experience, Listing }
    public record Entry(int id,int provider,Kind kind,String title,String category,BigDecimal price,
                        String details,String area,boolean active,Integer start,Integer end) {
        public String toString(){
            return switch(kind){
                case Skill -> title;
                case Experience -> title+"  ("+start+" - "+end+", "+(end-start)+" years)  "+details;
                case Listing -> title+" | "+category+" | USD "+price+" | "+area+(active?"":" [inactive]");
            };
        }
    }
    public record Offer(Entry service,String name,double rating,int count) {
        public String toString(){
            return (rating>=4?"[Popular] ":"")+service+" | "+name+" | "+
                (count==0?"New":String.format(Locale.ROOT,"%.1f/5 (%d)",rating,count));
        }
    }
    public static List<String> categories() throws SQLException {
        var labels=new ArrayList<String>();
        try(var db=open();var p=db.prepareStatement("SELECT label FROM market_categories ORDER BY position_no,label");var r=p.executeQuery()){
            while(r.next()) labels.add(r.getString(1));
        }
        return labels;
    }
    private static Entry entry(ResultSet r) throws SQLException {
        return new Entry(r.getInt("id"),r.getInt("provider_id"),Kind.valueOf(r.getString("kind")),
            r.getString("title"),r.getString("category"),r.getBigDecimal("amount"),r.getString("details"),
            r.getString("area"),r.getBoolean("active"),r.getObject("start_year",Integer.class),r.getObject("end_year",Integer.class));
    }
    public static List<Entry> entries(int actor,Kind kind) throws SQLException {
        var result=new ArrayList<Entry>();
        try(var db=open();var p=bind(db,"SELECT * FROM provider_entries WHERE provider_id=? AND kind=? ORDER BY title",actor,kind.name());
            var r=p.executeQuery()){while(r.next()) result.add(entry(r));}
        return result;
    }
    public static void save(int actor,Entry e) throws SQLException {
        check(actor==e.provider() && new BookingDao().isProvider(actor),"Sign in with the correct provider account.");
        check(!e.title().isBlank() && e.title().length()<=100,"Enter 1 to 100 characters for the title or skill.");
        if(e.kind()!=Kind.Skill) check(!e.details().isBlank() && e.details().length()<=1000,"Enter 1 to 1000 characters of detail.");
        if(e.kind()==Kind.Experience)
            check(e.start()!=null && e.end()!=null && e.start()>=1900 && e.end()>=e.start() &&
                e.end()<=java.time.Year.now().getValue(),"Enter a valid range of past or current years.");
        if(e.kind()==Kind.Listing){
            check(categories().contains(e.category()),"Select a valid category.");
            check(!e.area().isBlank() && e.area().length()<=100,"Enter an area up to 100 characters.");
            check(e.price()!=null && e.price().scale()<=2 && e.price().compareTo(new BigDecimal("0.50"))>=0 &&
                e.price().compareTo(new BigDecimal("999999.99"))<=0,"Enter USD 0.50 to 999999.99 with up to two decimal places.");
        }
        try(var db=open()){
            if(e.id()==0) update(db,"INSERT INTO provider_entries(title,category,amount,details,area,active,start_year,end_year,provider_id,kind) VALUES(?,?,?,?,?,?,?,?,?,?)",
                e.title(),e.category(),e.price(),e.details(),e.area(),e.active(),e.start(),e.end(),actor,e.kind().name());
            else check(update(db,"UPDATE provider_entries SET title=?,category=?,amount=?,details=?,area=?,active=?,start_year=?,end_year=? WHERE provider_id=? AND kind=? AND id=?",
                e.title(),e.category(),e.price(),e.details(),e.area(),e.active(),e.start(),e.end(),actor,e.kind().name(),e.id())==1,"Entry no longer available.");
        }catch(SQLIntegrityConstraintViolationException ex){throw new IllegalArgumentException("Check for a duplicate title or invalid category.");}
    }
    public static void remove(int actor,int id) throws SQLException {
        try(var db=open()){check(update(db,"DELETE FROM provider_entries WHERE provider_id=? AND id=?",actor,id)==1,"Entry unavailable.");}
    }
    private static final String OFFER_SQL="""
        SELECT e.*,u.username,COALESCE(score.stars,0) AS stars,COALESCE(score.votes,0) AS votes
        FROM provider_entries e JOIN users u ON u.id=e.provider_id
        LEFT JOIN (SELECT provider_id,AVG(rating*1.0) stars,COUNT(rating) votes FROM bookings GROUP BY provider_id) score
        ON score.provider_id=e.provider_id
        WHERE e.kind='Listing' AND e.active=TRUE AND EXISTS
        (SELECT 1 FROM provider_entries sk WHERE sk.provider_id=e.provider_id AND sk.kind='Skill')
        """;
    public static List<Offer> search(String term,String category,String area,BigDecimal max,int min) throws SQLException {
        check(max==null || max.signum()>=0,"Maximum price cannot be negative.");
        var list=new ArrayList<Offer>();
        String sql=OFFER_SQL+"""
            AND LOCATE(LOWER(?),LOWER(CONCAT(e.title,' ',e.details,' ',e.category,' ',u.username)))>0
            AND (?='' OR e.category=?) AND LOCATE(LOWER(?),LOWER(e.area))>0
            AND e.amount<=? AND COALESCE(score.stars,0)>=?
            ORDER BY stars DESC,votes DESC,e.id DESC
            """;
        try(var db=open();var p=bind(db,sql,term.strip(),category,category,area.strip(),max==null?1000000:max,min);
            var r=p.executeQuery()){
            while(r.next()) list.add(new Offer(entry(r),r.getString("username"),r.getDouble("stars"),r.getInt("votes")));
        }
        return list;
    }
    static void recordTerms(Connection db,int request,Entry offer) throws SQLException {
        try(var p=bind(db,"SELECT * FROM provider_entries WHERE id=? AND active=TRUE FOR UPDATE",offer.id());var r=p.executeQuery()){
            check(r.next() && entry(r).equals(offer),"Listing changed. Refresh and select again.");
        }
        try(var p=bind(db,"SELECT id FROM provider_entries WHERE provider_id=? AND kind='Skill' FOR UPDATE",offer.provider());var r=p.executeQuery()){
            check(r.next(),"This profile is no longer public.");
        }
        update(db,"INSERT INTO booking_terms(request_id,service_title,amount) VALUES(?,?,?)",request,offer.title(),offer.price());
    }
    public static String profile(int actor) throws SQLException {
        var skills=entries(actor,Kind.Skill);
        check(!skills.isEmpty(),"A skill is needed to publish this profile.");
        var body=new StringBuilder("Skills   "+skills+"\n\nExperience\n");
        for(var e:entries(actor,Kind.Experience)) body.append(e).append("\n");
        int total=0,n=0;
        try(var db=open();var p=bind(db,"SELECT rating,review FROM bookings WHERE provider_id=? AND rating IS NOT NULL ORDER BY completed_at DESC",actor);
                var r=p.executeQuery()){
            body.append("\nReviews\n");
            while(r.next()){n++;total+=r.getInt(1);body.append(r.getInt(1)+"/5   "+r.getString(2)+"\n");}
        }
        return (n==0?"No ratings yet":String.format(Locale.ROOT,"Average %.1f/5 (%d)",(double)total/n,n))+"\n\n"+body;
    }
    public static String address(int actor,String value) throws SQLException {
        check(actor>0 && !new BookingDao().isProvider(actor),"Sign in as a customer.");
        try(var db=open()){
            if(value!=null){
                check(!value.isBlank() && value.length()<=300,"Enter an address of 1 to 300 characters.");
                update(db,"INSERT INTO customer_addresses(user_id,address_line) VALUES(?,?) ON DUPLICATE KEY UPDATE address_line=?",actor,value,value);
            }
            try(var p=bind(db,"SELECT address_line FROM customer_addresses WHERE user_id=?",actor);var r=p.executeQuery()){
                return r.next()?r.getString(1):"";
            }
        }
    }
}