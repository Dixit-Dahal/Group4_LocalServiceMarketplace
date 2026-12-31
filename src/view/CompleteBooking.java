/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;
import controller.RequestActions;
import javax.swing.*;
import java.awt.*;
import DAO.BookingDao.Job;

/**
 *
 * @author acer
 */
public class CompleteBooking extends javax.swing.JFrame {
    

    /**
     * Creates new form CompleteBooking
     */
    private final controller.BookingController bookings;
    private final int actor;
    private static final Color NAVY=new Color(18,43,86), TEAL=new Color(0,118,110),
        PALE=new Color(222,247,241), PAPER=new Color(243,246,250), MUTED=new Color(80,98,121);
    private final JList<Job> rows=new JList<>();
    private final JMenu identity=new JMenu("Provider");
    private java.util.List<Job> jobs=java.util.List.of();
    private String filter="All";
    private boolean unavailable;

    public CompleteBooking(){this(0);}
    public CompleteBooking(int providerId){
        actor=providerId;
        bookings=new controller.BookingController(providerId);
        initComponents();
        setTitle("Setyu  |  Provider Portal  |  Complete Booking");
        profession.putClientProperty("html.disable",true);
        if(actor>0){
            MarketView.provider(this,actor,identity,this::refresh);
            identity.addSeparator();
            identity.add("Sign out").addActionListener(e->exit());
            identity.putClientProperty("html.disable",true);
            identity.setForeground(NAVY);
            identity.setFont(new Font("Dialog",Font.BOLD,14));
            var menu=new JMenuBar();
            menu.add(identity);
            menu.setBorder(null);
            menu.setBackground(Color.WHITE);
            userBox.remove(namePreview);
            userBox.add(menu,BorderLayout.NORTH);
            userBox.setPreferredSize(new Dimension(190,50));
        } else {
            namePreview.setText("Guest");
            logout.setText("Register");
        }
        style(logout,false);
        logout.addActionListener(e->exit());
        JButton[] buttons={jButton1,jButton2,jButton3,cancelledTab};
        for(var button:buttons){
            style(button,button==jButton1);
            button.addActionListener(e->{
                filter=button.getText();
                for(var b:buttons)style(b,b==button);
                applyFilter();
            });
        }
        query.setToolTipText("Search booking number, service, customer, date or location");
        query.setMargin(new Insets(4,8,4,8));
        query.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){applyFilter();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){applyFilter();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){applyFilter();}
        });
        style(reload,false);
        reload.addActionListener(e->refresh());
        rows.setBackground(PAPER);
        rows.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        rows.setCellRenderer((list,job,index,selected,focus)->card(job,selected));
        rows.addListSelectionListener(e->{if(!e.getValueIsAdjusting())display();});
        scroll.setBorder(null);
        scroll.getViewport().setBackground(PAPER);
        for(var b:new JButton[]{details,cancel,primary})style(b,b==primary);
        details.addActionListener(e->{
            if(current()!=null) JOptionPane.showMessageDialog(this,RequestActions.details(current()),"Booking details",JOptionPane.PLAIN_MESSAGE);
        });
        primary.addActionListener(e->transition(false));
        cancel.addActionListener(e->transition(true));

        var bounds=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(660,bounds.width),Math.min(500,bounds.height)));
        setSize(Math.min(1060,bounds.width),Math.min(760,bounds.height));
        setLocationRelativeTo(null);
        refresh();
    }
    private static JPanel panel(LayoutManager layout,Color color,int y,int x){
        var p=new JPanel(layout);
        p.setBackground(color);
        p.setBorder(BorderFactory.createEmptyBorder(y,x,y,x));
        return p;
    }
    private static JLabel label(String text,int size,Color color){
        var l=new JLabel();
        l.putClientProperty("html.disable",true);
        l.setText(text);
        l.setForeground(color);
        l.setFont(new Font("Segoe UI",size>=16?Font.BOLD:Font.PLAIN,size));
        return l;
    }
    private static void style(AbstractButton button,boolean selected){
        button.setFont(new Font("Segoe UI",Font.BOLD,13));
        button.setOpaque(true);
        button.setBackground(selected?TEAL:Color.WHITE);
        button.setForeground(selected?Color.WHITE:NAVY);
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(selected?TEAL:new Color(205,216,230)),
            BorderFactory.createEmptyBorder(9,12,9,12)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
    private void exit(){
        dispose();
        Register form = new Register();
        new controller.RegisterController(form).open();
    }
    private JPanel card(Job job,boolean selected){
        var card=panel(new BorderLayout(10,5),Color.WHITE,13,16);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,8,0,PAPER),
            BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,4,0,0,selected?TEAL:Color.WHITE),card.getBorder())));
        var info=panel(new GridLayout(3,1,0,4),Color.WHITE,0,0);
        info.add(label("BK-"+job.id()+"     "+(job.service()==null?job.title():job.service()),17,NAVY));
        info.add(label(job.date()+"   /   "+job.time()+"     \u2022     "+job.customer(),14,NAVY));
        info.add(label(job.location()+"     \u2022     "+job.category(),13,MUTED));
        card.add(info);
        var meta=panel(new GridLayout(2,1,0,5),Color.WHITE,0,0);
        var status=label(job.status(),14,TEAL);
        status.setOpaque(true);status.setBackground(PALE);
        if(job.status().equals("Cancelled")){status.setForeground(MUTED);status.setBackground(PAPER);}
        if(job.status().equals("Assigned")){status.setForeground(NAVY);status.setBackground(new Color(227,237,255));}
        status.setHorizontalAlignment(SwingConstants.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(4,14,4,14));meta.add(status);
        var price=label(job.price()==null?"Price unavailable":"USD "+job.price(),16,NAVY);
        price.setHorizontalAlignment(SwingConstants.RIGHT);meta.add(price);
        card.add(meta,BorderLayout.EAST);
        return card;
    }
    private Job current(){return rows.getSelectedValue();}
    private void refresh(){
        unavailable=false;
        jobs=java.util.List.of();
        if(actor>0)try{
            var portal = bookings.load();
            jobs = portal.jobs();
            identity.setText(portal.name()+"  \u25bc");
            profession.setText(portal.profession());
        }catch(java.sql.SQLException | IllegalArgumentException ex){
            unavailable=true;
            jobs=java.util.List.of();
            JOptionPane.showMessageDialog(this,ex instanceof java.sql.SQLException sql?RequestActions.databaseMessage(sql):ex.getMessage());
        }
        applyFilter();
    }
    private void applyFilter(){
        int previous=current()==null?-1:current().id();
        String term=query.getText().strip().toLowerCase(java.util.Locale.ROOT);
        var visible=jobs.stream().filter(j->filter.equals("All") || filter.equals(j.status()) ||
            filter.equals("Active") && (j.status().equals("Assigned") || j.status().equals("Confirmed")))
            .filter(j->("BK-"+j.id()+" "+j.title()+" "+java.util.Objects.toString(j.service(),"")+" "+j.customer()+" "+j.location()+" "+j.category()+" "+j.date())
                .toLowerCase(java.util.Locale.ROOT).contains(term)).toArray(Job[]::new);
        rows.setListData(visible);
        if(visible.length>0){
            int index=0;
            for(int i=0;i<visible.length;i++)if(visible[i].id()==previous)index=i;
            rows.setSelectedIndex(index);rows.ensureIndexIsVisible(index);
        }
        total.setText(visible.length+" of "+jobs.size()+" bookings     /     "+jobs.stream().filter(j->j.status().equals("Confirmed")).count()+
            " confirmed     /     "+jobs.stream().filter(j->j.status().equals("Completed")).count()+" completed     /     "+
            jobs.stream().filter(j->j.rating()>0).count()+" reviews");
        empty.setText(actor<=0?"Sign in as a provider":unavailable?"Unable to load bookings. Try Refresh.":
            jobs.isEmpty()?"No assignments yet. Add a skill and a listing from your account menu.":"No matches. Try All or clear your search.");
        if(scroll.getViewport().getView()!=(visible.length==0?previewPanel:rows))
            scroll.setViewportView(visible.length==0?previewPanel:rows);
        display();
    }
    private void display(){
        var j=current();
        var state = bookings.controls(j);
        boolean own = state.owned();
        boolean assigned = state.assigned();
        boolean eligible = state.enabled();
        primary.setText(assigned?"Confirm":"Mark Complete");
        primary.setEnabled(eligible);
        primary.setBackground(eligible?TEAL:PAPER);
        cancel.setText(assigned?"Decline":"Cancel booking");
        cancel.setEnabled(state.canCancel());
        details.setEnabled(own);
        hint.setText(!own?"Select an assigned booking to see actions.":"BK-"+j.id()+"   /   "+switch(j.status()){
            case "Assigned" -> eligible?"Confirm this assignment or decline it.":"Expired assignment. You can decline it.";
            case "Confirmed" -> eligible?"Mark complete only after delivering the service.":"Completion available on "+j.date()+".";
            case "Completed" -> "Completed "+j.completed()+(j.rating()>0?"   /   "+j.rating()+"/5":"   /   Customer review unlocked");
            default -> "Cancelled. No further actions available.";
        });
    }
    private void transition(boolean cancelling){
        var job=current();
        if(job==null)return;
        var action = bookings.action(job, cancelling);
        String verb=cancelling?cancel.getText():primary.getText();
        String message=verb+" booking BK-"+job.id()+"?\n"+job.title()+"  /  "+job.date()+
            (action==DAO.BookingDao.Action.COMPLETE?"\nConfirm delivery to unlock the customer's review.":"");
        if(JOptionPane.showConfirmDialog(this,message,verb,JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        try{
            bookings.apply(job,action);
            JOptionPane.showMessageDialog(this,"BK-"+job.id()+switch(action){
                case COMPLETE -> " completed. The customer can now review your service.";
                case CONFIRM -> " confirmed.";
                default -> " cancelled.";
            });
        }catch(IllegalArgumentException ex){JOptionPane.showMessageDialog(this,ex.getMessage());}
        catch(java.sql.SQLException ex){JOptionPane.showMessageDialog(this,RequestActions.databaseMessage(ex));}
        refresh();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        header = new javax.swing.JPanel();
        top = new javax.swing.JPanel();
        logo = new javax.swing.JLabel();
        portalNav = new javax.swing.JPanel();
        badge = new javax.swing.JLabel();
        account = new javax.swing.JPanel();
        userBox = new javax.swing.JPanel();
        namePreview = new javax.swing.JLabel();
        profession = new javax.swing.JLabel();
        logout = new javax.swing.JButton();
        titleBar = new javax.swing.JPanel();
        feature = new javax.swing.JLabel();
        titleLabel = new javax.swing.JLabel();
        body = new javax.swing.JPanel();
        filters = new javax.swing.JPanel();
        tabs = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        cancelledTab = new javax.swing.JButton();
        searchBox = new javax.swing.JPanel();
        searchLabel = new javax.swing.JLabel();
        query = new javax.swing.JTextField();
        reload = new javax.swing.JButton();
        total = new javax.swing.JLabel();
        scroll = new javax.swing.JScrollPane();
        previewPanel = new javax.swing.JPanel();
        previewHeader = new javax.swing.JPanel();
        serviceLabel = new javax.swing.JLabel();
        stateLabel = new javax.swing.JLabel();
        empty = new javax.swing.JLabel();
        previewFooter = new javax.swing.JPanel();
        scheduleLabel = new javax.swing.JLabel();
        priceLabel = new javax.swing.JLabel();
        footer = new javax.swing.JPanel();
        hint = new javax.swing.JLabel();
        actions = new javax.swing.JPanel();
        details = new javax.swing.JButton();
        cancel = new javax.swing.JButton();
        primary = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new java.awt.BorderLayout(8, 6));

        header.setBackground(new java.awt.Color(255, 255, 255));
        header.setLayout(new java.awt.BorderLayout(8, 6));

        top.setBackground(new java.awt.Color(255, 255, 255));
        top.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 22, 8, 22));
        top.setLayout(new java.awt.BorderLayout(8, 6));

        logo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Setyuuuuu (1) (1).jpg"))); // NOI18N
        top.add(logo, java.awt.BorderLayout.WEST);

        portalNav.setBackground(new java.awt.Color(255, 255, 255));

        badge.setText("Provider Portal");
        badge.setBackground(new java.awt.Color(222, 247, 241));
        badge.setForeground(new java.awt.Color(0, 118, 110));
        badge.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        badge.setOpaque(true);
        badge.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12));
        portalNav.add(badge);

        top.add(portalNav, java.awt.BorderLayout.CENTER);

        account.setBackground(new java.awt.Color(255, 255, 255));
        account.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 0, 6, 0));
        account.setLayout(new java.awt.BorderLayout(8, 6));

        userBox.setBackground(new java.awt.Color(255, 255, 255));
        userBox.setLayout(new java.awt.BorderLayout(8, 6));

        namePreview.setText("Provider account  ▼");
        namePreview.setForeground(new java.awt.Color(18, 43, 86));
        namePreview.setFont(new java.awt.Font("Dialog", 1, 15)); // NOI18N
        userBox.add(namePreview, java.awt.BorderLayout.NORTH);

        profession.setText("Service provider");
        profession.setForeground(new java.awt.Color(80, 98, 121));
        profession.setFont(new java.awt.Font("Dialog", 0, 13)); // NOI18N
        userBox.add(profession, java.awt.BorderLayout.SOUTH);

        account.add(userBox, java.awt.BorderLayout.CENTER);

        logout.setIcon(view.SetyuIcon.EXIT);
        logout.setIconTextGap(6);
        logout.setText("Sign out");
        logout.setForeground(new java.awt.Color(18, 43, 86));
        logout.setFont(new java.awt.Font("Dialog", 1, 13)); // NOI18N
        account.add(logout, java.awt.BorderLayout.EAST);

        top.add(account, java.awt.BorderLayout.EAST);

        header.add(top, java.awt.BorderLayout.NORTH);

        titleBar.setBackground(new java.awt.Color(18, 43, 86));
        titleBar.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 24, 12, 24));
        titleBar.setLayout(new java.awt.BorderLayout(8, 6));

        feature.setText("F4  •  US15");
        feature.setForeground(new java.awt.Color(124, 231, 211));
        feature.setFont(new java.awt.Font("Dialog", 0, 13)); // NOI18N
        titleBar.add(feature, java.awt.BorderLayout.NORTH);

        titleLabel.setText("Complete Booking");
        titleLabel.setForeground(new java.awt.Color(255, 255, 255));
        titleLabel.setFont(new java.awt.Font("Dialog", 1, 25)); // NOI18N
        titleBar.add(titleLabel, java.awt.BorderLayout.CENTER);

        header.add(titleBar, java.awt.BorderLayout.CENTER);

        getContentPane().add(header, java.awt.BorderLayout.NORTH);

        body.setBackground(new java.awt.Color(243, 246, 250));
        body.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 22, 16, 22));
        body.setLayout(new java.awt.BorderLayout(8, 6));

        filters.setBackground(new java.awt.Color(243, 246, 250));
        filters.setLayout(new java.awt.BorderLayout(8, 6));

        tabs.setBackground(new java.awt.Color(243, 246, 250));

        jButton1.setText("All");
        jButton1.setBackground(new java.awt.Color(0, 118, 110));
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setFont(new java.awt.Font("Dialog", 1, 13)); // NOI18N
        tabs.add(jButton1);

        jButton2.setText("Active");
        jButton2.setForeground(new java.awt.Color(18, 43, 86));
        jButton2.setFont(new java.awt.Font("Dialog", 1, 13)); // NOI18N
        tabs.add(jButton2);

        jButton3.setText("Completed");
        jButton3.setForeground(new java.awt.Color(18, 43, 86));
        jButton3.setFont(new java.awt.Font("Dialog", 1, 13)); // NOI18N
        tabs.add(jButton3);

        cancelledTab.setText("Cancelled");
        cancelledTab.setForeground(new java.awt.Color(18, 43, 86));
        cancelledTab.setFont(new java.awt.Font("Dialog", 1, 13)); // NOI18N
        tabs.add(cancelledTab);

        filters.add(tabs, java.awt.BorderLayout.WEST);

        searchBox.setBackground(new java.awt.Color(243, 246, 250));
        searchBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 0, 5, 0));
        searchBox.setLayout(new java.awt.BorderLayout(8, 6));

        searchLabel.setIcon(view.SetyuIcon.SEARCH);
        searchLabel.setIconTextGap(6);
        searchLabel.setText("Search");
        searchLabel.setForeground(new java.awt.Color(80, 98, 121));
        searchLabel.setFont(new java.awt.Font("Dialog", 0, 13)); // NOI18N
        searchBox.add(searchLabel, java.awt.BorderLayout.WEST);
        searchBox.add(query, java.awt.BorderLayout.CENTER);

        reload.setIcon(view.SetyuIcon.REFRESH);
        reload.setIconTextGap(6);
        reload.setText("Refresh");
        reload.setForeground(new java.awt.Color(18, 43, 86));
        reload.setFont(new java.awt.Font("Dialog", 1, 13)); // NOI18N
        searchBox.add(reload, java.awt.BorderLayout.EAST);

        filters.add(searchBox, java.awt.BorderLayout.CENTER);

        total.setText("Assigned bookings    /    Confirmed    /    Completed    /    Reviews");
        total.setForeground(new java.awt.Color(80, 98, 121));
        total.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        filters.add(total, java.awt.BorderLayout.SOUTH);

        body.add(filters, java.awt.BorderLayout.NORTH);

        scroll.setPreferredSize(new java.awt.Dimension(860, 290));

        previewPanel.setBackground(new java.awt.Color(255, 255, 255));
        previewPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 20, 18, 20));
        previewPanel.setLayout(new java.awt.BorderLayout(8, 6));

        previewHeader.setBackground(new java.awt.Color(255, 255, 255));
        previewHeader.setLayout(new java.awt.BorderLayout(8, 6));

        serviceLabel.setText("Service and booking number");
        serviceLabel.setForeground(new java.awt.Color(18, 43, 86));
        serviceLabel.setFont(new java.awt.Font("Dialog", 1, 17)); // NOI18N
        previewHeader.add(serviceLabel, java.awt.BorderLayout.WEST);

        stateLabel.setText("Booking status");
        stateLabel.setBackground(new java.awt.Color(222, 247, 241));
        stateLabel.setForeground(new java.awt.Color(0, 118, 110));
        stateLabel.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        stateLabel.setOpaque(true);
        stateLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 14, 6, 14));
        previewHeader.add(stateLabel, java.awt.BorderLayout.EAST);

        previewPanel.add(previewHeader, java.awt.BorderLayout.NORTH);

        empty.setText("No assigned bookings yet");
        empty.setForeground(new java.awt.Color(80, 98, 121));
        empty.setFont(new java.awt.Font("Dialog", 0, 16)); // NOI18N
        empty.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        previewPanel.add(empty, java.awt.BorderLayout.CENTER);

        previewFooter.setBackground(new java.awt.Color(255, 255, 255));
        previewFooter.setLayout(new java.awt.BorderLayout(8, 6));

        scheduleLabel.setText("Date and time    /    Customer    /    Location");
        scheduleLabel.setForeground(new java.awt.Color(80, 98, 121));
        scheduleLabel.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        previewFooter.add(scheduleLabel, java.awt.BorderLayout.WEST);

        priceLabel.setText("Service price");
        priceLabel.setForeground(new java.awt.Color(18, 43, 86));
        priceLabel.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        previewFooter.add(priceLabel, java.awt.BorderLayout.EAST);

        previewPanel.add(previewFooter, java.awt.BorderLayout.SOUTH);

        scroll.setViewportView(previewPanel);

        body.add(scroll, java.awt.BorderLayout.CENTER);

        getContentPane().add(body, java.awt.BorderLayout.CENTER);

        footer.setBackground(new java.awt.Color(255, 255, 255));
        footer.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 22, 10, 22));
        footer.setLayout(new java.awt.BorderLayout(8, 6));

        hint.setText("Select a confirmed booking after delivering the service.");
        hint.setForeground(new java.awt.Color(80, 98, 121));
        hint.setFont(new java.awt.Font("Dialog", 0, 13)); // NOI18N
        footer.add(hint, java.awt.BorderLayout.NORTH);

        actions.setBackground(new java.awt.Color(255, 255, 255));

        details.setIcon(view.SetyuIcon.LIST);
        details.setIconTextGap(6);
        details.setText("Details");
        details.setForeground(new java.awt.Color(18, 43, 86));
        details.setFont(new java.awt.Font("Dialog", 1, 13)); // NOI18N
        actions.add(details);

        cancel.setIcon(view.SetyuIcon.CLOSE);
        cancel.setIconTextGap(6);
        cancel.setText("Cancel booking");
        cancel.setForeground(new java.awt.Color(18, 43, 86));
        cancel.setFont(new java.awt.Font("Dialog", 1, 13)); // NOI18N
        actions.add(cancel);

        primary.setIcon(view.SetyuIcon.CHECK);
        primary.setIconTextGap(6);
        primary.setText("Mark Complete");
        primary.setBackground(new java.awt.Color(0, 118, 110));
        primary.setForeground(new java.awt.Color(255, 255, 255));
        primary.setFont(new java.awt.Font("Dialog", 1, 13)); // NOI18N
        actions.add(primary);

        footer.add(actions, java.awt.BorderLayout.EAST);

        getContentPane().add(footer, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new CompleteBooking().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel account;
    private javax.swing.JPanel actions;
    private javax.swing.JLabel badge;
    private javax.swing.JPanel body;
    private javax.swing.JButton cancel;
    private javax.swing.JButton cancelledTab;
    private javax.swing.JButton details;
    private javax.swing.JLabel empty;
    private javax.swing.JLabel feature;
    private javax.swing.JPanel filters;
    private javax.swing.JPanel footer;
    private javax.swing.JPanel header;
    private javax.swing.JLabel hint;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel logo;
    private javax.swing.JButton logout;
    private javax.swing.JLabel namePreview;
    private javax.swing.JPanel portalNav;
    private javax.swing.JPanel previewFooter;
    private javax.swing.JPanel previewHeader;
    private javax.swing.JPanel previewPanel;
    private javax.swing.JLabel priceLabel;
    private javax.swing.JButton primary;
    private javax.swing.JLabel profession;
    private javax.swing.JTextField query;
    private javax.swing.JButton reload;
    private javax.swing.JLabel scheduleLabel;
    private javax.swing.JScrollPane scroll;
    private javax.swing.JPanel searchBox;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JLabel serviceLabel;
    private javax.swing.JLabel stateLabel;
    private javax.swing.JPanel tabs;
    private javax.swing.JPanel titleBar;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JPanel top;
    private javax.swing.JLabel total;
    private javax.swing.JPanel userBox;
    // End of variables declaration//GEN-END:variables
}