import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.geom.*;
import java.util.Locale;

final class Theme {
    // Burgundy, warm white and rose: the palette is shared by every screen.
    static final Color BG = new Color(250, 246, 247), WHITE = Color.WHITE,
        INK = new Color(49, 29, 38), MUTED = new Color(112, 86, 98),
        BORDER = new Color(235, 219, 225), RED = new Color(174, 31, 67),
        RED_DARK = new Color(114, 16, 43), ROSE = new Color(253, 232, 239),
        NAV = new Color(75, 13, 34), NAV_ACTIVE = new Color(126, 29, 55),
        NAV_HOVER = new Color(99, 23, 47), NAV_TEXT = new Color(248, 218, 228),
        NAV_MUTED = new Color(218, 171, 188),
        GREEN = new Color(20, 116, 85), GREEN_BG = new Color(225, 247, 236),
        AMBER = new Color(154, 94, 9), AMBER_BG = new Color(255, 246, 222),
        BLUE = new Color(143, 48, 100), BLUE_BG = new Color(250, 234, 244);
    private Theme() {}
    static Font font(int size, boolean bold) { return new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size); }

    static void install() {
        try {
            MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme(){
                protected ColorUIResource getPrimary1(){return new ColorUIResource(114,16,43);}
                protected ColorUIResource getPrimary2(){return new ColorUIResource(198,127,150);}
                protected ColorUIResource getPrimary3(){return new ColorUIResource(251,229,237);}
                protected ColorUIResource getSecondary1(){return new ColorUIResource(116,83,97);}
                protected ColorUIResource getSecondary2(){return new ColorUIResource(224,201,210);}
                protected ColorUIResource getSecondary3(){return new ColorUIResource(250,246,247);}
            });
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ignored) {}
        String[] keys = {"Label.font","Button.font","TextField.font","PasswordField.font",
            "ComboBox.font","RadioButton.font","Spinner.font","Menu.font","MenuItem.font",
            "Table.font","TableHeader.font","OptionPane.messageFont"};
        for (String key : keys) UIManager.put(key,font(13,false));
        UIManager.put("Panel.background", BG);
        UIManager.put("Label.foreground", INK);
        UIManager.put("TextField.background", WHITE);
        UIManager.put("TextField.foreground", INK);
        UIManager.put("TextField.caretForeground", RED);
        UIManager.put("ComboBox.background", WHITE);
        UIManager.put("ComboBox.foreground", INK);
        UIManager.put("Table.selectionBackground", ROSE);
        UIManager.put("Table.selectionForeground", INK);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
    }
    static JLabel label(String s,int size,boolean bold,Color color) {
        JLabel l = new JLabel(s); l.setFont(font(size,bold)); l.setForeground(color); return l;
    }
    static JPanel transparent(LayoutManager layout) {
        JPanel p = new JPanel(layout); p.setOpaque(false); return p;
    }
    static JPanel card(LayoutManager layout, int inset) {
        JPanel p = new JPanel(layout) {
            protected void paintComponent(Graphics g) {
                Graphics2D a=(Graphics2D)g.create();
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                a.setColor(WHITE); a.fillRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);
                a.setColor(BORDER); a.drawRoundRect(0,0,getWidth()-1,getHeight()-1,20,20); a.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false); p.setBorder(new EmptyBorder(inset,inset,inset,inset)); return p;
    }
    static JButton button(String text, boolean primary) { return new ModernButton(text,primary); }
    static class ModernButton extends JButton {
        final boolean primary;
        ModernButton(String s, boolean primary) {
            super(s);this.primary=primary;
            setFont(font(12,true)); setForeground(primary?WHITE:INK);
            setContentAreaFilled(false); setOpaque(false); setBorderPainted(false);
            setFocusPainted(false);setRolloverEnabled(true);setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9,13,9,13));
        }
        protected void paintComponent(Graphics g) {
            Graphics2D a=(Graphics2D)g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = primary ? (getModel().isPressed()||getModel().isRollover()?RED_DARK:RED)
                : (getModel().isPressed()||getModel().isRollover()?ROSE:WHITE);
            if (!isEnabled()) bg=BORDER;
            a.setColor(bg);a.fillRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
            if (!primary) { a.setColor(BORDER);a.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10); }
            a.dispose();super.paintComponent(g);
        }
    }
    static void input(JComponent c) {
        if(c instanceof JTextField) {
            c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(6,9,6,9)));
        } else if(c instanceof JComboBox) {
            c.setBorder(BorderFactory.createLineBorder(BORDER));
        }
        c.setPreferredSize(new Dimension(Math.max(90,c.getPreferredSize().width),29));
    }
    static JPanel heading(String title,String hint) {
        JPanel p=new JPanel();p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.add(label(title,25,true,INK));p.add(Box.createVerticalStrut(5));p.add(label(hint,13,false,MUTED));return p;
    }
    static JScrollPane scroll(Component c) {
        JScrollPane pane=new JScrollPane(c);pane.setBorder(null);pane.getViewport().setBackground(WHITE);
        pane.getVerticalScrollBar().setUnitIncrement(16);
        modernScrollbar(pane.getVerticalScrollBar());modernScrollbar(pane.getHorizontalScrollBar());return pane;
    }
    private static void modernScrollbar(JScrollBar bar) {
        bar.setPreferredSize(bar.getOrientation()==Adjustable.VERTICAL?new Dimension(10,1):new Dimension(1,10));
        bar.setUI(new BasicScrollBarUI(){
            protected JButton createDecreaseButton(int orientation){return invisibleButton();}
            protected JButton createIncreaseButton(int orientation){return invisibleButton();}
            private JButton invisibleButton(){JButton b=new JButton();b.setPreferredSize(new Dimension(0,0));return b;}
            protected void paintTrack(Graphics g,JComponent c,Rectangle r){g.setColor(BG);g.fillRect(r.x,r.y,r.width,r.height);}
            protected void paintThumb(Graphics gr,JComponent c,Rectangle r){
                if(r.isEmpty()||!bar.isEnabled())return;
                Graphics2D g=(Graphics2D)gr.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(isThumbRollover()?RED:new Color(208,159,177));
                g.fillRoundRect(r.x+2,r.y+2,Math.max(1,r.width-4),Math.max(1,r.height-4),8,8);g.dispose();
            }
        });
    }
    static void styleTable(JTable t) {
        t.setRowHeight(38); t.setFillsViewportHeight(true);
        t.setShowGrid(false); t.setIntercellSpacing(new Dimension(0,0));
        t.setBackground(WHITE);t.setForeground(INK);
        t.setSelectionBackground(ROSE); t.setSelectionForeground(INK);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(1,38));
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable table,Object value,boolean s,boolean f,int row,int col){
                super.getTableCellRendererComponent(table,value,false,false,row,col);
                setBackground(BG);setForeground(MUTED);setFont(font(11,true));
                setBorder(new EmptyBorder(0,10,0,8)); return this;
            }
        });
        DefaultTableCellRenderer cells = new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable table,Object value,boolean sel,boolean focus,int row,int col){
                super.getTableCellRendererComponent(table,value,sel,focus,row,col);
                String v=String.valueOf(value);
                setFont(font(12,false));setForeground(INK);setBackground(sel?ROSE:row%2==0?WHITE:BG);
                setBorder(new EmptyBorder(0,10,0,8));
                if(value instanceof BloodGroup) {setForeground(RED);setFont(font(12,true));}
                if(value instanceof Availability || value instanceof RequestStatus) {
                    Color fg=MUTED, chip=BORDER;
                    if(v.equals("Available")||v.equals("Completed")){fg=GREEN;chip=GREEN_BG;}
                    else if(v.equals("Pending")){fg=AMBER;chip=AMBER_BG;}
                    else if(v.equals("Matched")){fg=BLUE;chip=BLUE_BG;}
                    final Color fgc=fg, bgc=chip, rowbg=getBackground();
                    JPanel pill=new JPanel(){
                        protected void paintComponent(Graphics gr){
                            super.paintComponent(gr);Graphics2D a=(Graphics2D)gr.create();
                            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                            a.setFont(font(11,true));int w=Math.min(getWidth()-12,a.getFontMetrics().stringWidth(v)+20);
                            a.setColor(bgc);a.fillRoundRect(7,(getHeight()-23)/2,w,23,12,12);
                            a.setColor(fgc);a.drawString(v,16,getHeight()/2+4);a.dispose();
                        }
                    };pill.setBackground(rowbg);pill.setToolTipText(v);return pill;
                }
                setToolTipText(v);
                return this;
            }
        };
        t.setDefaultRenderer(Object.class,cells);
        t.setDefaultRenderer(Number.class,cells);
    }
    static Icon mark(int size, Color color) {
        return new Icon(){
            public int getIconWidth(){return size;}public int getIconHeight(){return size;}
            public void paintIcon(Component c,Graphics g,int x,int y){
                Graphics2D a=(Graphics2D)g.create();a.translate(x,y);a.scale(size/48.0,size/48.0);
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Path2D p=new Path2D.Double();p.moveTo(24,2);p.curveTo(19,10,8,20,8,31);
                p.curveTo(8,41,15,46,24,46);p.curveTo(34,46,40,40,40,31);
                p.curveTo(40,20,29,10,24,2);p.closePath();
                a.setColor(color);a.fill(p);a.setColor(color.equals(WHITE)?RED:WHITE);
                a.setStroke(new BasicStroke(3f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                a.drawLine(18,29,30,29);a.drawLine(24,23,24,35);a.dispose();
            }
        };
    }
    static JPanel stat(String title, String number, String sub, Color accent) {
        JPanel p=card(new BorderLayout(0,6),15);
        p.add(label(title,12,true,MUTED),BorderLayout.NORTH);
        p.add(label(number,29,true,accent),BorderLayout.CENTER);
        p.add(label(sub,11,false,MUTED),BorderLayout.SOUTH);return p;
    }
    static String initials(String name) {
        StringBuilder s=new StringBuilder();for(String part:name.trim().split("\\s+"))if(!part.isEmpty()&&s.length()<2)s.append(part.charAt(0));
        return s.length()==0?"U":s.toString().toUpperCase(Locale.ROOT);
    }
}
