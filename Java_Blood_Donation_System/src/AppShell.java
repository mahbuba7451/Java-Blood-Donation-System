import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class AppShell extends JPanel {
    public AppShell(JPanel page,String active,boolean admin,String name,String email,
                    Runnable overview,Runnable donors,Runnable requests,Runnable matches,Runnable reports,Runnable seed,Runnable logout,boolean canSeed) {
        super(new BorderLayout());setBackground(Theme.BG);
        JPanel sidebar=new JPanel(new BorderLayout());sidebar.setBackground(Theme.NAV);
        sidebar.setPreferredSize(new Dimension(210,600));sidebar.setBorder(new EmptyBorder(22,14,17,14));
        JPanel brand=Theme.transparent(new BorderLayout(9,0));
        JLabel mark=new JLabel(Theme.mark(31,Theme.WHITE));brand.add(mark,BorderLayout.WEST);
        JPanel names=Theme.transparent(new GridLayout(2,1,0,0));
        names.add(Theme.label("BloodLink",20,true,Theme.WHITE));names.add(Theme.label("Donation management",10,false,Theme.NAV_MUTED));
        brand.add(names,BorderLayout.CENTER);sidebar.add(brand,BorderLayout.NORTH);
        JPanel menu=new JPanel();menu.setOpaque(false);menu.setLayout(new BoxLayout(menu,BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(33,0,0,0));
        menu.add(sideLabel("WORKSPACE"));menu.add(Box.createVerticalStrut(9));
        nav(menu,"Overview","Dashboard",active,overview);
        nav(menu,"Donors",admin?"Donor registry":"Available donors",active,donors);
        nav(menu,"Requests",admin?"Blood requests":"My requests",active,requests);
        if(admin){nav(menu,"Matching","Matching center",active,matches);nav(menu,"Reports","Reports & analytics",active,reports);}
        if(admin&&canSeed){
            menu.add(Box.createVerticalStrut(21));menu.add(sideLabel("DEMONSTRATION"));menu.add(Box.createVerticalStrut(8));
            nav(menu,"Demo data","Load sample records",active,seed);
        }
        menu.add(Box.createVerticalGlue());sidebar.add(menu,BorderLayout.CENTER);
        JPanel bottom=Theme.transparent(new BorderLayout(0,10));
        bottom.add(Theme.label("ACADEMIC PROJECT  /  JAVA",10,true,Theme.NAV_MUTED),BorderLayout.NORTH);
        JButton signout=navButton("Sign out",false);signout.addActionListener(e->logout.run());bottom.add(signout,BorderLayout.SOUTH);
        sidebar.add(bottom,BorderLayout.SOUTH);add(sidebar,BorderLayout.WEST);
        JPanel center=new JPanel(new BorderLayout());center.setBackground(Theme.BG);
        JPanel header=new JPanel(new BorderLayout());header.setBackground(Theme.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER),new EmptyBorder(11,22,11,22)));
        JPanel context=Theme.transparent(new GridLayout(2,1,0,1));
        context.add(Theme.label(admin?"ADMIN WORKSPACE":"USER WORKSPACE",10,true,Theme.RED));
        context.add(Theme.label(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")),12,false,Theme.MUTED));
        header.add(context,BorderLayout.WEST);
        JPanel profile=Theme.transparent(new BorderLayout(10,0));
        JLabel avatar=Theme.label(Theme.initials(name),13,true,Theme.WHITE);
        avatar.setHorizontalAlignment(SwingConstants.CENTER);avatar.setOpaque(true);avatar.setBackground(Theme.RED);avatar.setPreferredSize(new Dimension(39,39));
        profile.add(avatar,BorderLayout.EAST);
        JPanel identity=Theme.transparent(new GridLayout(2,1,0,1));JLabel n=Theme.label(name,13,true,Theme.INK);n.setHorizontalAlignment(SwingConstants.RIGHT);
        JLabel role=Theme.label(admin?"Administrator":"Registered user",11,false,Theme.MUTED);role.setHorizontalAlignment(SwingConstants.RIGHT);
        identity.add(n);identity.add(role);profile.add(identity,BorderLayout.CENTER);profile.setToolTipText(email);
        header.add(profile,BorderLayout.EAST);
        center.add(header,BorderLayout.NORTH);center.add(page,BorderLayout.CENTER);add(center,BorderLayout.CENTER);
    }
    private JLabel sideLabel(String s){JLabel l=Theme.label(s,10,true,Theme.NAV_MUTED);l.setBorder(new EmptyBorder(0,10,0,0));l.setAlignmentX(Component.LEFT_ALIGNMENT);return l;}
    private void nav(JPanel menu,String key,String title,String active,Runnable action){
        JButton b=navButton(title,key.equals(active));b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setMaximumSize(new Dimension(Integer.MAX_VALUE,41));
        b.addActionListener(e->action.run());menu.add(b);menu.add(Box.createVerticalStrut(5));
    }
    private JButton navButton(String title,boolean active){
        JButton b=new JButton(title){
            protected void paintComponent(Graphics g){
                Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(active||getModel().isRollover()){
                    a.setColor(active?Theme.NAV_ACTIVE:Theme.NAV_HOVER);a.fillRoundRect(0,0,getWidth()-1,getHeight()-1,11,11);
                }
                if(active){a.setColor(new Color(252,111,141));a.fillRoundRect(0,7,4,getHeight()-14,4,4);}a.dispose();super.paintComponent(g);
            }
        };
        b.setForeground(active?Theme.WHITE:Theme.NAV_TEXT);b.setFont(Theme.font(13,active));
        b.setHorizontalAlignment(SwingConstants.LEFT);b.setContentAreaFilled(false);b.setBorderPainted(false);b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(11,12,11,9));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.setRolloverEnabled(true);return b;
    }
}
