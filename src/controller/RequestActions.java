package controller;

import DAO.BookingDao;
import DAO.BookingDao.Job;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.*;
import view.ServiceRequest;
import static javax.swing.JOptionPane.*;

public final class RequestActions {
    private final BookingDao dao = new BookingDao();
    private final int customer;
    private final Component owner;
    public RequestActions(int customer, Component owner) {
        this.customer=customer;
        this.owner=owner;
    }
    public void show() {
        if(customer<=0) { showMessageDialog(owner,"Sign in as a customer first."); return; }
        try {
            var jobs=dao.list(customer,false);
            if(jobs.isEmpty()) {showMessageDialog(owner,"No requests yet. Submit a request first.");return;}
            Job selected=(Job)showInputDialog(owner,"Select a request to see details and actions.",
                    "My Requests",PLAIN_MESSAGE,null,jobs.toArray(),jobs.getFirst());
            if(selected==null)return;
            var options=new ArrayList<String>();
            switch(selected.status()) {
                case "Pending" -> { options.add("Choose provider"); options.add("Edit"); options.add("Cancel request"); }
                case "Assigned","Confirmed" -> { if(selected.paid()==null) options.add("Cancel booking"); }
                case "Completed" -> { if(selected.rating()==0) options.add("Review"); }
            }
            if(selected.price()!=null && selected.paid()==null && java.util.Set.of("Confirmed","Completed").contains(selected.status())){
                options.add("Pay / check Stripe");
                options.add("End checkout");
            }
            options.add("Close");
            int index=showOptionDialog(owner,details(selected),"Request #"+selected.id(),DEFAULT_OPTION,
                    PLAIN_MESSAGE,null,options.toArray(),"Close");
            if(index<0)return;
            switch(options.get(index)) {
                case "Pay / check Stripe","End checkout" -> {
                    boolean expire=options.get(index).equals("End checkout");
                    if(expire && showConfirmDialog(owner,"End any open unpaid Stripe session?","End checkout",YES_NO_OPTION)!=YES_OPTION)return;
                    var progress=new JDialog(SwingUtilities.getWindowAncestor(owner),"Checking Stripe",Dialog.ModalityType.APPLICATION_MODAL);
                    progress.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
                    progress.add(new JLabel("    Contacting Stripe test mode...    "));
                    progress.pack();progress.setLocationRelativeTo(owner);
                    new SwingWorker<DAO.Checkout.Result,Void>(){
                        protected DAO.Checkout.Result doInBackground()throws Exception{
                            return DAO.Checkout.process(customer,selected.id(),expire);
                        }
                        protected void done(){
                            progress.dispose();
                            try{
                                var result=get();
                                if(result.url()!=null) Desktop.getDesktop().browse(result.url());
                                showMessageDialog(owner,result.message());
                            }catch(Exception ex){
                                showMessageDialog(owner,ex.getCause() instanceof IllegalArgumentException cause?cause.getMessage():
                                    "Unable to open or verify checkout. Check the connection and retry from My Requests.");
                            }
                        }
                    }.execute();
                    progress.setVisible(true);
                }
                case "Edit" -> {
                    var editor=new ServiceRequest(customer);
                    editor.startEdit(selected);
                    editor.setLocationRelativeTo(owner);
                    editor.setVisible(true);
                    java.awt.Window parent=SwingUtilities.getWindowAncestor(owner);
                    if(owner instanceof java.awt.Window window) parent=window;
                    if(parent!=null) {
                        final var previous=parent;
                        previous.setVisible(false);
                        editor.addWindowListener(new java.awt.event.WindowAdapter(){
                            public void windowClosed(java.awt.event.WindowEvent event){previous.setVisible(true);}
                        });
                    }
                }
                case "Choose provider" -> {
                    var providers=DAO.MarketDao.search("",selected.category(),"",null,0);
                    if(providers.isEmpty()){showMessageDialog(owner,"No published services in this category yet. Your request stays pending.");return;}
                    DAO.MarketDao.Offer choice=(DAO.MarketDao.Offer)showInputDialog(owner,"Choose a provider to invite.",
                            "Assign booking",PLAIN_MESSAGE,null,providers.toArray(),providers.getFirst());
                    if(choice==null)return;
                    dao.assign(customer,selected,choice.service());
                    showMessageDialog(owner,"Assigned. The provider can now confirm or decline.");
                }
                case "Cancel booking","Cancel request" -> {
                    if(showConfirmDialog(owner,"Cancel request #"+selected.id()+"? This cannot be undone.",
                            "Confirm cancellation",YES_NO_OPTION)!=YES_OPTION)return;
                    dao.act(customer,selected,BookingDao.Action.CANCEL);
                    showMessageDialog(owner,"Cancelled.");
                }
                case "Review" -> {
                    var stars=new JComboBox<>(new Integer[]{5,4,3,2,1});
                    var note=new JTextArea(4,30);
                    note.setLineWrap(true);
                    if(showConfirmDialog(owner,new Object[]{"Stars",stars,"Review (up to 500 characters)",new JScrollPane(note)},
                            "Rate this service",OK_CANCEL_OPTION)!=OK_OPTION)return;
                    dao.review(customer,selected,(Integer)stars.getSelectedItem(),note.getText());
                    showMessageDialog(owner,"Review saved.");
                }
            }
        } catch(IllegalArgumentException ex){showMessageDialog(owner,ex.getMessage());}
        catch(SQLException ex){showMessageDialog(owner,databaseMessage(ex));}
    }
    public static String databaseMessage(SQLException ex) {
        return ex.getErrorCode()==1146 ? "Booking table missing. Run marketplace-migration.sql in Workbench."
            : "Database operation failed. Check the connection, then refresh before retrying.";
    }
    public static JScrollPane details(Job job) {
        var text=new JTextArea(job.details(),11,42);
        text.setEditable(false);text.setLineWrap(true);text.setWrapStyleWord(true);text.setCaretPosition(0);
        return new JScrollPane(text);
    }
}