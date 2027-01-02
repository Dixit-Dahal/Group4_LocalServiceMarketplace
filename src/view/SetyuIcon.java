package view;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.text.JTextComponent;

/** Shared 24-unit line drawings rendered at the display's scale. */
public enum SetyuIcon implements Icon {
    HOME, USER, MENU, INFO, SEARCH, CALENDAR, CHECK, CLOSE, SEND, RESET,
    UPLOAD, REMOVE, EXIT, REFRESH, LIST, SERVICES, MAIL, LOCK, LOCATION;

    private static final Color TEAL = new Color(0, 117, 110);

    public int getIconWidth() { return 17; }
    public int getIconHeight() { return 17; }

    @Override public void paintIcon(Component c, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.translate(x, y);
            g.scale(17.0 / 24, 17.0 / 24);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(!c.isEnabled() ? new Color(142, 156, 170)
                    : c.getForeground().getRed() > 235 && c.getForeground().getGreen() > 235 ? Color.WHITE : TEAL);
            switch (this) {
                case HOME -> line(g,3,11,12,3,21,11,21,21,15,21,15,14,9,14,9,21,3,21,3,11);
                case USER -> {
                    g.drawOval(8,3,8,8);
                    g.draw(new CubicCurve2D.Double(4,21,4,11,20,11,20,21));
                }
                case MENU -> { for (int h : new int[]{5,12,19}) g.drawLine(3,h,21,h); }
                case INFO -> { g.drawOval(2,2,20,20); g.drawLine(12,11,12,17); g.fillOval(10,6,4,3); }
                case SEARCH -> { g.drawOval(3,3,13,13); g.drawLine(15,15,21,21); }
                case CALENDAR -> {
                    g.drawRoundRect(3,5,18,16,4,4);
                    g.drawLine(7,3,7,7); g.drawLine(17,3,17,7); g.drawLine(3,10,21,10);
                    g.fillRect(7,14,3,3); g.fillRect(14,14,3,3);
                }
                case CHECK -> line(g,3,12,9,18,21,5);
                case CLOSE -> { g.drawLine(5,5,19,19); g.drawLine(5,19,19,5); }
                case SEND -> line(g,21,3,3,10,10,13,14,21,21,3,10,13);
                case RESET -> { g.drawArc(4,4,16,16,145, -280); line(g,3,3,3,9,9,9); }
                case UPLOAD -> { line(g,6,9,12,3,18,9);g.drawLine(12,3,12,16);line(g,3,15,3,21,21,21,21,15); }
                case REMOVE -> { line(g,5,6,6,21,18,21,19,6);g.drawLine(3,6,21,6);line(g,9,6,9,3,15,3,15,6);g.drawLine(10,10,10,17);g.drawLine(14,10,14,17); }
                case EXIT -> { line(g,10,3,3,3,3,21,10,21);g.drawLine(9,12,21,12);line(g,16,7,21,12,16,17); }
                case REFRESH -> { g.drawArc(3,3,18,18,30,150);g.drawArc(3,3,18,18,210,150);line(g,21,3,21,9,15,9);line(g,3,21,3,15,9,15); }
                case LIST -> { for(int h : new int[]{5,12,19}){g.fillOval(2,h-1,3,3);g.drawLine(9,h,21,h);} }
                case SERVICES -> { for(int a:new int[]{3,14}) for(int b:new int[]{3,14}) g.drawRoundRect(a,b,7,7,2,2); }
                case MAIL -> {g.drawRoundRect(2,5,20,14,4,4);line(g,3,6,12,13,21,6);}
                case LOCK -> {g.drawRoundRect(5,10,14,11,4,4);g.drawArc(8,2,8,12,0,180);g.drawLine(12,14,12,17);}
                case LOCATION -> {g.drawOval(9,7,6,6);g.drawArc(4,2,16,16,-30,240);line(g,5,14,12,22,19,14);}
            }
        } finally { g.dispose(); }
    }

    private static void line(Graphics2D g, int... points) {
        Path2D path = new Path2D.Double();
        path.moveTo(points[0], points[1]);
        for (int i=2; i<points.length; i+=2) path.lineTo(points[i], points[i+1]);
        g.draw(path);
    }

    /** Reserve input space without changing the existing component bounds. */
    void inside(JTextComponent field) {
        field.setBorder(BorderFactory.createCompoundBorder(field.getBorder(), new AbstractBorder() {
            @Override public Insets getBorderInsets(Component c, Insets insets) {
                insets.set(0, 25, 0, 0);
                return insets;
            }
            @Override public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                paintIcon(c, g, x+2, y+(height-getIconHeight())/2);
            }
        }));
    }
}

