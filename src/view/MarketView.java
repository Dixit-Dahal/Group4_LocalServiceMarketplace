package view;

import DAO.MarketDao;
import DAO.MarketDao.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import javax.swing.*;
import view.RequestActions;
import view.ServiceRequest;
import static javax.swing.JOptionPane.*;

final class MarketView {
    interface Work { void run() throws SQLException; }
    static void attempt(Component parent,Work action){
        try {action.run();}
        catch(NumberFormatException e){showMessageDialog(parent,"Use numeric prices and four-digit years.");}
        catch(IllegalArgumentException e){showMessageDialog(parent,e.getMessage());}
        catch(SQLException e){showMessageDialog(parent,RequestActions.databaseMessage(e));}
    }
    static void address(Component parent,int id){
        attempt(parent,()->{
            String value=showInputDialog(parent,"Home address",MarketDao.address(id,null));
            if(value!=null){MarketDao.address(id,value.strip());showMessageDialog(parent,"Address saved.");}
        });
    }
    static void provider(JFrame parent,int id,JMenu menu,Runnable refresh){
        for(var kind:Kind.values()) menu.add("Manage "+kind.name().toLowerCase()+"s").addActionListener(e->{
            attempt(parent,()->manage(parent,id,kind));
            refresh.run();
        });
        menu.add("Preview public profile").addActionListener(e->attempt(parent,()->preview(parent,id,"My public profile")));
    }
    static void preview(Component parent,int id,String title)throws SQLException {
        var text=new JTextArea(MarketDao.profile(id),15,45);
        text.setEditable(false);text.setLineWrap(true);text.setWrapStyleWord(true);
        showMessageDialog(parent,new JScrollPane(text),title,PLAIN_MESSAGE);
    }
    private static void manage(Component parent,int id,Kind kind)throws SQLException {
        while(true){
            var list=new JList<>(MarketDao.entries(id,kind).toArray(Entry[]::new));
            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            if(list.getModel().getSize()>0) list.setSelectedIndex(0);
            var pane=new JScrollPane(list);
            pane.setPreferredSize(new Dimension(560,175));
            int action=showOptionDialog(parent,new Object[]{"Your first skill publishes your profile. Removing the last hides all listings.",pane},
                kind+"s",DEFAULT_OPTION,PLAIN_MESSAGE,null,new String[]{"Add","Edit","Delete","Close"},"Close");
            if(action<0 || action==3)return;
            var selected=list.getSelectedValue();
            if(action!=0 && selected==null){showMessageDialog(parent,"Select an entry first.");continue;}
            if(action==2){
                if(showConfirmDialog(parent,"Remove this entry?","Delete",YES_NO_OPTION)==YES_OPTION)
                    MarketDao.remove(id,selected.id());
            } else edit(parent,id,kind,action==0?null:selected);
        }
    }
    private static void edit(Component parent,int id,Kind kind,Entry old)throws SQLException {
        var title=new JTextField(old==null?"":old.title(),32);
        var details=new JTextArea(old==null?"":old.details(),4,30);
        details.setLineWrap(true);details.setWrapStyleWord(true);
        var category=new JComboBox<>(MarketDao.categories().toArray(String[]::new));
        if(old!=null)category.setSelectedItem(old.category());
        var price=new JTextField(old==null?"":String.valueOf(old.price()));
        var area=new JTextField(old==null?"":old.area());
        var active=new JCheckBox("Active",old==null || old.active());
        var start=new JTextField(old==null?"":String.valueOf(old.start()));
        var end=new JTextField(old==null?"":String.valueOf(old.end()));
        boolean listing=kind==Kind.Listing,exp=kind==Kind.Experience;
        Object[] fields=switch(kind){
            case Skill -> new Object[]{"Skill name",title};
            case Experience -> new Object[]{"Role or project",title,"Start year",start,"End year (current year if ongoing)",end,"Past work",new JScrollPane(details)};
            case Listing -> new Object[]{"Service title",title,"Category",category,"Price in USD",price,"Service area",area,"Description",new JScrollPane(details),active};
        };
        while(showConfirmDialog(parent,fields,kind.name(),OK_CANCEL_OPTION,PLAIN_MESSAGE)==OK_OPTION){
            try{
                MarketDao.save(id,new Entry(old==null?0:old.id(),id,kind,title.getText().strip(),
                    listing?(String)category.getSelectedItem():null,listing?new BigDecimal(price.getText().strip()):null,
                    details.getText().strip(),area.getText().strip(),active.isSelected(),
                    exp?Integer.valueOf(start.getText().strip()):null,exp?Integer.valueOf(end.getText().strip()):null));
                return;
            }catch(NumberFormatException ex){showMessageDialog(parent,"Enter a numeric price or whole years.");}
            catch(IllegalArgumentException ex){showMessageDialog(parent,ex.getMessage());}
        }
    }
    static void discover(ServiceRequest parent,String initial)throws SQLException {
        var dialog=new JDialog(parent,"Discover services",true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        var panel=new JPanel(new BorderLayout(8,10));
        panel.setBorder(BorderFactory.createEmptyBorder(14,14,14,14));
        dialog.setContentPane(panel);
        var filters=new JPanel(new GridLayout(2,5,6,4));
        for(String label:new String[]{"Keyword","Category","Area","Max USD","Minimum stars"})filters.add(new JLabel(label));
        var term=new JTextField(initial);
        var category=new JComboBox<>(MarketDao.categories().toArray(String[]::new));
        category.insertItemAt("All categories",0);category.setSelectedIndex(0);
        var area=new JTextField();
        var price=new JTextField();
        var stars=new JComboBox<>(new Integer[]{0,1,2,3,4,5});
        filters.add(term);filters.add(category);filters.add(area);filters.add(price);filters.add(stars);
        panel.add(filters,BorderLayout.NORTH);
        var list=new JList<Offer>();
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(list));
        var bottom=new JPanel();
        var status=new JLabel();
        var refresh=new JButton("Search / refresh");
        var profile=new JButton("Service & provider");
        var use=new JButton("Use in request");
        bottom.add(status);bottom.add(refresh);bottom.add(profile);bottom.add(use);
        panel.add(bottom,BorderLayout.SOUTH);
        Runnable load=()->attempt(dialog,()->{
            list.setListData(new Offer[0]);profile.setEnabled(false);use.setEnabled(false);
            status.setText("Check filters");
            var offers=MarketDao.search(term.getText(),category.getSelectedIndex()==0?"":(String)category.getSelectedItem(),
                area.getText(),price.getText().isBlank()?null:new BigDecimal(price.getText().strip()),stars.getSelectedIndex());
            list.setListData(offers.toArray(Offer[]::new));
            status.setText(offers.isEmpty()?"No matching services":offers.size()+" services");
            if(!offers.isEmpty()){list.setSelectedIndex(0);profile.setEnabled(true);use.setEnabled(true);}
        });
        refresh.addActionListener(e->load.run());
        category.addActionListener(e->load.run());stars.addActionListener(e->load.run());
        dialog.getRootPane().setDefaultButton(refresh);
        profile.addActionListener(e->attempt(dialog,()->{
            var offer=list.getSelectedValue();if(offer==null)return;
            var text=new JTextArea(offer+"\n\n"+offer.service().details()+"\n\n"+MarketDao.profile(offer.service().provider()),17,52);
            text.setEditable(false);text.setLineWrap(true);text.setWrapStyleWord(true);
            showMessageDialog(dialog,new JScrollPane(text),"Service & provider",PLAIN_MESSAGE);
        }));
        use.addActionListener(e->{
            if(list.getSelectedValue()==null)return;
            var service=list.getSelectedValue().service();
            parent.getCategoryCombo().setSelectedItem(service.category());
            if(parent.getTitleField().getText().isBlank())parent.getTitleField().setText(service.title());
            dialog.dispose();
        });
        load.run();dialog.setSize(800,400);dialog.setLocationRelativeTo(parent);dialog.setVisible(true);
    }
}