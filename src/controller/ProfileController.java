package controller;

import DAO.ProfileDao;
import DAO.ProfileDao.Profile;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import view.DateControl;
import view.Register;
import view.ServiceRequest;

public final class ProfileController {
    private final ProfileDao dao=new ProfileDao();
    private final JFrame frame;
    private final ServiceRequest home;
    private final JTextField[] fields;
    private final JLabel name, preview;
    private final int id;
    private byte[] photo;
    private Profile saved;

    public ProfileController(JFrame frame, ServiceRequest home, int id, JTextField[] fields, JLabel name, JLabel preview,
                   JTextField search, JButton upload, JButton remove, JButton save, JButton cancel,
                   JButton about, JButton menu, JButton back) {
        this.frame=frame;
        this.home=home;
        this.id=id;
        this.fields=fields;
        this.name=name;
        this.preview=preview;
        name.putClientProperty("html.disable",true);
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { leave(false); }
        });
        DateControl.attach(fields[4], true);
        fields[3].setToolTipText("Nepal number or international number with +country code");
        for (int i=0;i<fields.length;i++) {
            int next=i+1;
            fields[i].addActionListener(e->{if (next<fields.length) fields[next].requestFocusInWindow(); else save.doClick();});
        }
        save.addActionListener(e->save());
        cancel.addActionListener(e->restore());
        upload.addActionListener(e->upload());
        remove.addActionListener(e->{photo=null; refreshPhoto();});
        back.addActionListener(e->leave(false));
        about.addActionListener(e->about(frame));
        menu.addActionListener(e->{
            JPopupMenu popup=new JPopupMenu();
            popup.add("Service requests").addActionListener(a->leave(false));
            popup.add("My Requests").addActionListener(a->{ if(home!=null) home.showRequests(frame); else signIn(); });
            popup.add(id>0?"Sign out":"Register").addActionListener(a->leave(true));
            if(id>0) popup.add("Home address").addActionListener(a->editAddress());
            popup.show(menu,0,menu.getHeight());
        });
        search.addFocusListener(new FocusAdapter(){
            public void focusGained(FocusEvent e){search.selectAll();}
        });
        search.addActionListener(e->{
            if (home==null) {signIn();return;}
            if (!canLeave()) return;
            if (home.selectCategory(search.getText())) returnHome();
            else message("No matching service category.");
        });
        try {
            if(id>0) saved=dao.load(id);
        } catch (java.sql.SQLException ex) {message("Cannot load your profile. Check the database connection.");}
        catch (IllegalArgumentException ex) {message(ex.getMessage());}
        if (saved==null) {
            for (var field:fields) {field.setText("");field.setEnabled(false);}
            name.setText("Signed out");
            for (var button:new JButton[]{upload,remove,save,cancel}) button.setEnabled(false);
        } else restore();
    }
    private void message(String text) {JOptionPane.showMessageDialog(frame,text);}
    public static void about(Component owner) {
        JOptionPane.showMessageDialog(owner,"Setyu connects customers with local services.\nSearch by category, submit a request or check My Requests.");
    }
    private Profile read() {
        return new Profile(fields[0].getText().strip(),fields[1].getText().strip(),fields[2].getText().strip(),
            fields[3].getText().strip(),fields[4].getText().strip(),fields[5].getText().strip(),photo);
    }
    private void restore() {
        String[] values={saved.first(),saved.last(),saved.email(),saved.phone(),saved.birth(),saved.language()};
        for(int i=0;i<values.length;i++) fields[i].setText(values[i]);
        name.setText((saved.first()+" "+saved.last()).strip());
        name.setToolTipText(name.getText());
        photo=saved.photo();
        refreshPhoto();
    }
    private void editAddress() {
        try {
            String current = DAO.MarketDao.address(id, null);
            String value = JOptionPane.showInputDialog(frame, "Home address", current);
            if (value == null) return;
            DAO.MarketDao.address(id, value.strip());
            message("Address saved.");
        } catch (IllegalArgumentException ex) {
            message(ex.getMessage());
        } catch (java.sql.SQLException ex) {
            message(RequestActions.databaseMessage(ex));
        }
    }

    private void save() {
        try {
            var value=read();
            dao.save(id,value);
            saved=value;
            restore();
            message("Profile saved.");
        } catch (IllegalArgumentException ex) {message(ex.getMessage());}
        catch (java.sql.SQLException ex) {message("Could not confirm the save. Check your database and reopen the profile.");}
    }
    private void refreshPhoto() {
        int side=preview==name?24:70;
        preview.setIcon(photo==null?null:new ImageIcon(new ImageIcon(photo).getImage().getScaledInstance(side,side,Image.SCALE_SMOOTH)));
        if(preview!=name) preview.setText(photo==null?"No Photo":"");
    }
    private void upload() {
        JFileChooser picker=new JFileChooser();
        picker.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG or JPEG","png","jpg","jpeg"));
        if (picker.showOpenDialog(frame)!=JFileChooser.APPROVE_OPTION) return;
        try {
            photo=thumbnail(picker.getSelectedFile());
            refreshPhoto();
        } catch(IOException | RuntimeException ex) {message("Choose a valid PNG or JPEG up to 5 MB and 16 megapixels.");}
    }
    static byte[] thumbnail(File file) throws IOException {
        if(file.length()>5*1024*1024) throw new IOException();
        try(var input=ImageIO.createImageInputStream(file)) {
            if(input==null) throw new IOException();
            var readers=ImageIO.getImageReaders(input);
            if(!readers.hasNext()) throw new IOException();
            var reader=readers.next();
            try {
                reader.setInput(input);
                if(!reader.getFormatName().matches("(?i)jpeg|png") || (long)reader.getWidth(0)*reader.getHeight(0)>16000000) throw new IOException();
                var source=reader.read(0);
                int side=Math.min(source.getWidth(),source.getHeight());
                var crop=source.getSubimage((source.getWidth()-side)/2,(source.getHeight()-side)/2,side,side);
                var small=new java.awt.image.BufferedImage(160,160,java.awt.image.BufferedImage.TYPE_INT_ARGB);
                Graphics2D g=small.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(crop,0,0,160,160,null);g.dispose();
                var out=new ByteArrayOutputStream();
                ImageIO.write(small,"png",out);
                return out.toByteArray();
            } finally {reader.dispose();}
        }
    }
    private boolean canLeave() {
        return saved==null || saved.equals(read()) || JOptionPane.showConfirmDialog(frame,"Discard unsaved changes?",
                "My profile",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }
    private void leave(boolean logout) {
        if (!canLeave()) return;
        if (logout || home==null) signIn(); else returnHome();
    }
    private void returnHome() {frame.dispose();home.setVisible(true);}
    private void signIn() {
        if(home!=null) home.dispose();
        frame.dispose();
        Register login = new Register();
        new controller.RegisterController(login).open();
    }
}