package controller;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.List;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

final class PhotoEditor {
    interface Factory { CameraFeed open() throws IOException; }
    private final JFrame owner;
    private final Factory factory;
    static final String DENIED="Camera access denied. Allow desktop apps in Windows Settings > Privacy & security > Camera, or upload a photo.";
    static final String UNAVAILABLE="Camera unavailable. Close other camera apps, check Windows camera permissions or choose Upload Photo.";

    PhotoEditor(JFrame owner, Factory factory) {
        this.owner=owner;
        this.factory=factory;
    }

    private int choose(String title, Object content, String... labels) {
        var pane=new JOptionPane(content,JOptionPane.PLAIN_MESSAGE,JOptionPane.DEFAULT_OPTION,null,labels,labels[0]);
        var dialog=pane.createDialog(owner,title);
        try {
            dialog.setVisible(true);
            return java.util.Arrays.asList(labels).indexOf(pane.getValue());
        } finally { dialog.dispose(); }
    }

    byte[] edit(boolean existing) {
        int action=choose(existing?"Change Profile Photo":"Add Profile Photo",
                "Choose a JPG, JPEG or PNG (up to 5 MB), or start your camera.",
                "Upload Photo","Take Photo","Cancel");
        while (action==0 || action==1) {
            boolean camera=action==1;
            try {
                byte[] image;
                if (camera) {
                    var shot=capture();
                    if (shot==null) return null;
                    image=Avatar.encode(shot);
                } else {
                    var picker=new JFileChooser();
                    picker.setAcceptAllFileFilterUsed(false);
                    picker.setFileFilter(new FileNameExtensionFilter("JPG, JPEG or PNG","jpg","jpeg","png"));
                    if (picker.showOpenDialog(owner)!=JFileChooser.APPROVE_OPTION) return null;
                    image=load(picker.getSelectedFile());
                    if (image==null) return null;
                }
                int choice=preview(image,camera);
                if (choice==0) return image;
                if (choice==1) action=0;
                else if (choice==2 && camera) action=1;
                else return null;
            } catch (IOException | RuntimeException failure) {
                JOptionPane.showMessageDialog(owner,camera?UNAVAILABLE:
                        "Choose a valid JPG, JPEG or PNG up to 5 MB and 16 megapixels.",
                        "Profile photo",JOptionPane.WARNING_MESSAGE);
                return null;
            }
        }
        return null;
    }

    int preview(byte[] bytes,boolean camera) {
        var image=new JLabel(new ImageIcon(bytes),SwingConstants.CENTER);
        image.setBorder(BorderFactory.createEmptyBorder(12,0,12,0));
        return choose("Preview profile photo",new Object[]{image,"Select Use Photo, then Save profile to keep this change."},
                camera?new String[]{"Use Photo","Replace","Retake","Cancel"}:
                       new String[]{"Use Photo","Replace","Cancel"});
    }

    private byte[] load(File file) throws IOException {
        var dialog=new JDialog(owner,"Preparing photo",true);
        dialog.add(new JLabel("Reading image…",SwingConstants.CENTER));
        dialog.setSize(240,100);
        dialog.setLocationRelativeTo(owner);
        var task=new SwingWorker<byte[],Void>() {
            protected byte[] doInBackground() throws IOException { return Avatar.upload(file); }
            protected void done() { dialog.dispose(); }
        };
        task.execute();
        dialog.setVisible(true);
        dialog.dispose();
        if (!task.isDone()) { task.cancel(true); return null; }
        try { return task.get(); }
        catch (Exception failure) { throw new IOException(failure); }
    }

    BufferedImage capture() {
        var dialog=new JDialog(owner,"Take Photo",true);
        var display=new JLabel("Starting camera…",SwingConstants.CENTER);
        display.setPreferredSize(new Dimension(340,282));
        var snap=new JButton("Capture");
        snap.setBackground(new Color(0,117,110));
        snap.setForeground(Color.WHITE);
        snap.setEnabled(false);
        var cancel=new JButton("Cancel");
        var buttons=new JPanel();
        buttons.add(snap);
        buttons.add(cancel);
        dialog.add(display);
        dialog.add(buttons,BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        var current=new BufferedImage[1];
        var selected=new BufferedImage[1];
        var error=new String[1];
        var timeout=new Timer(15000,e->{error[0]=UNAVAILABLE;dialog.dispose();});
        timeout.setRepeats(false);
        class Preview extends SwingWorker<Void,BufferedImage> {
            volatile CameraFeed feed;
            protected Void doInBackground() throws Exception {
                try (CameraFeed camera=factory.open()) {
                    feed=camera;
                    while (!isCancelled()) publish(camera.next());
                }
                return null;
            }
            protected void process(List<BufferedImage> images) {
                if (!dialog.isShowing()) return;
                current[0]=images.get(images.size()-1);
                display.setText("");
                display.setIcon(new ImageIcon(Avatar.circle(current[0],256)));
                snap.setEnabled(true);
                timeout.restart();
            }
            protected void done() {
                if (isCancelled() || !dialog.isShowing()) return;
                try { get(); }
                catch (Exception ex) {
                    Throwable cause=ex.getCause();
                    error[0]=cause instanceof SecurityException?DENIED:
                            cause instanceof IOException && cause.getMessage()!=null &&
                            cause.getMessage().startsWith("No camera detected")?cause.getMessage():UNAVAILABLE;
                    dialog.dispose();
                }
            }
        }
        var task=new Preview();
        snap.addActionListener(e->{selected[0]=current[0];dialog.dispose();});
        cancel.addActionListener(e->dialog.dispose());
        timeout.start();
        task.execute();
        try { dialog.setVisible(true); }
        finally {
            timeout.stop();
            dialog.dispose();
            task.cancel(true);
            if (task.feed!=null) task.feed.close();
        }
        if (error[0]!=null) JOptionPane.showMessageDialog(owner,error[0],"Camera",JOptionPane.WARNING_MESSAGE);
        return selected[0];
    }
}
