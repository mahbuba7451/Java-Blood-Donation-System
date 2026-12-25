import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

public class Dashboard extends JPanel {
    public Dashboard(DataStore store,boolean admin,String email,String name){
        this(store,admin,email,name,()->{},()->{},()->{},()->{});
    }
    public Dashboard(DataStore store,boolean admin,String email,String name,
                     Runnable donors,Runnable requests,Runnable matching,Runnable reports){
        super(new BorderLayout());setBackground(Theme.BG);
        DashboardBody body=new DashboardBody();
        body.setBackground(Theme.BG);body.setBorder(BorderFactory.createEmptyBorder(20,23,22,23));
        JScrollPane pageScroll=Theme.scroll(body);
        pageScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pageScroll.getViewport().setBackground(Theme.BG);add(pageScroll,BorderLayout.CENTER);
        Analytics a=new Analytics(store,admin,email);
        JPanel top=Theme.transparent(new BorderLayout(0,12));
        JPanel title=Theme.transparent(new BorderLayout());
        title.add(Theme.heading("Dashboard","Welcome, "+name+".  Here is your latest activity."),BorderLayout.WEST);
        JButton primary=Theme.button(admin?"Open matching center":"New blood request",true);
        primary.addActionListener(e->{if(admin)matching.run();else requests.run();});
        JPanel action=Theme.transparent(new FlowLayout(FlowLayout.RIGHT,0,4));action.add(primary);
        title.add(action,BorderLayout.EAST);top.add(title,BorderLayout.NORTH);
        JPanel stats=Theme.transparent(new GridLayout(1,4,12,0));
        stats.add(Theme.stat("AVAILABLE DONORS",String.valueOf(a.available(null)),admin?a.allDonors(null)+" total registered":"All blood groups",Theme.RED));
        stats.add(Theme.stat(admin?"PENDING REQUESTS":"MY PENDING",String.valueOf(a.requests(RequestStatus.Pending,null)),"Awaiting allocation",Theme.AMBER));
        stats.add(Theme.stat(admin?"ALLOCATED UNITS":"MY ALLOCATED",String.valueOf(a.allocated(null)),"Of "+a.requested(null)+" requested units",Theme.BLUE));
        stats.add(Theme.stat(admin?"COMPLETED REQUESTS":"MY COMPLETED",String.valueOf(a.requests(RequestStatus.Completed,null)),"Request records completed",Theme.GREEN));
        top.add(stats,BorderLayout.CENTER);body.add(top,BorderLayout.NORTH);

        JPanel content=Theme.transparent(new BorderLayout(0,12));
        JPanel plots=Theme.transparent(new GridLayout(1,2,12,0));
        plots.add(groupCard(a));plots.add(statusCard(a));
        content.add(plots,BorderLayout.NORTH);
        JPanel recent=Theme.card(new BorderLayout(0,9),14);
        JPanel recentTitle=Theme.transparent(new BorderLayout());recentTitle.add(Theme.label(admin?"Recent blood requests":"My recent requests",16,true,Theme.INK),BorderLayout.WEST);
        JButton view=Theme.button("View requests",false);view.addActionListener(e->requests.run());recentTitle.add(view,BorderLayout.EAST);
        recent.add(recentTitle,BorderLayout.NORTH);
        DefaultTableModel model=new DefaultTableModel(new String[]{"ID","Patient","Group","Status","Units","Date"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        ArrayList<BloodRequest> sorted=new ArrayList<>(store.requests);sorted.sort(Comparator.comparing((BloodRequest r)->r.requestDate).reversed());
        for(BloodRequest r:sorted)if(a.visible(r)&&model.getRowCount()<6)
            model.addRow(new Object[]{r.id,r.patientName,r.bloodGroup,r.status,store.allocated(r.id)+"/"+r.quantity,FormPanel.dateText(r.requestDate)});
        JTable table=new JTable(model);Theme.styleTable(table);table.setRowHeight(33);
        JScrollPane sc=Theme.scroll(table);sc.setColumnHeaderView(table.getTableHeader());
        sc.setPreferredSize(new Dimension(10,140));recent.add(sc,BorderLayout.CENTER);
        if(model.getRowCount()==0)recent.add(Theme.label("No requests yet. Create a request to begin.",12,false,Theme.MUTED),BorderLayout.SOUTH);
        content.add(recent,BorderLayout.CENTER);
        body.add(content,BorderLayout.CENTER);
        JPanel alert=Theme.card(new BorderLayout(9,0),12);
        alert.add(Theme.label(a.outstanding(null)+" units outstanding  •  "+a.unmatched()+" open requests without a currently available same-group donor",12,true,Theme.AMBER),BorderLayout.CENTER);
        JButton more=Theme.button(admin?"Reports":"Available donors",false);more.addActionListener(e->{if(admin)reports.run();else donors.run();});alert.add(more,BorderLayout.EAST);
        body.add(alert,BorderLayout.SOUTH);
    }
    private static class DashboardBody extends JPanel implements Scrollable {
        DashboardBody(){super(new BorderLayout(14,14));}
        public Dimension getPreferredSize(){Dimension d=super.getPreferredSize();return new Dimension(d.width,Math.max(760,d.height));}
        public Dimension getPreferredScrollableViewportSize(){return getPreferredSize();}
        public int getScrollableUnitIncrement(Rectangle r,int o,int d){return 18;}
        public int getScrollableBlockIncrement(Rectangle r,int o,int d){return Math.max(40,r.height-40);}
        public boolean getScrollableTracksViewportWidth(){return true;}
        public boolean getScrollableTracksViewportHeight(){return getParent() instanceof JViewport && getParent().getHeight()>=getPreferredSize().height;}
    }
    static JPanel groupCard(Analytics a){
        JPanel p=Theme.card(new BorderLayout(0,8),14);
        p.add(Theme.label("Donor availability by blood group",16,true,Theme.INK),BorderLayout.NORTH);
        JPanel list=Theme.transparent(new GridLayout(8,1,0,4));
        int maximum=1;for(BloodGroup group:BloodGroup.values())maximum=Math.max(maximum,a.available(group));
        for(BloodGroup g:BloodGroup.values()){
            JPanel row=Theme.transparent(new BorderLayout(10,0));
            JLabel name=Theme.label(g.toString(),12,true,Theme.RED);name.setPreferredSize(new Dimension(35,18));row.add(name,BorderLayout.WEST);
            final int n=a.available(g);final int max=maximum;
            JComponent bar=new JComponent(){protected void paintComponent(Graphics g){
                Graphics2D b=(Graphics2D)g.create();b.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int y=(getHeight()-8)/2;b.setColor(Theme.BORDER);b.fillRoundRect(0,y,getWidth(),8,8,8);
                b.setColor(Theme.RED);if(n>0)b.fillRoundRect(0,y,(int)Math.round(getWidth()*n/(double)max),8,8,8);b.dispose();
            }};
            bar.setPreferredSize(new Dimension(130,18));row.add(bar,BorderLayout.CENTER);
            JLabel value=Theme.label(String.valueOf(n),12,true,Theme.INK);value.setHorizontalAlignment(SwingConstants.RIGHT);value.setPreferredSize(new Dimension(24,18));row.add(value,BorderLayout.EAST);list.add(row);
        }
        p.add(list,BorderLayout.CENTER);return p;
    }
    static JPanel statusCard(Analytics a){
        JPanel p=Theme.card(new BorderLayout(0,8),14);p.add(Theme.label("Blood request status",16,true,Theme.INK),BorderLayout.NORTH);
        int[] counts={a.requests(RequestStatus.Pending,null),a.requests(RequestStatus.Matched,null),a.requests(RequestStatus.Completed,null),a.requests(RequestStatus.Cancelled,null)};
        Color[] colors={new Color(226,156,46),new Color(184,62,117),new Color(38,164,117),new Color(184,163,175)};
        String[] names={"Pending","Matched","Completed","Cancelled"};
        int total=Arrays.stream(counts).sum();
        JComponent chart=new JComponent(){
            protected void paintComponent(Graphics gr){
                Graphics2D g=(Graphics2D)gr.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int size=Math.min(getWidth()-26,getHeight()-12);if(size<30){g.dispose();return;}
                int x=(getWidth()-size)/2,y=(getHeight()-size)/2;
                g.setStroke(new BasicStroke(18,BasicStroke.CAP_BUTT,BasicStroke.JOIN_ROUND));
                g.setColor(Theme.BORDER);g.drawOval(x+9,y+9,size-18,size-18);
                double angle=90;
                for(int i=0;i<4;i++)if(counts[i]>0){double extent=360.0*counts[i]/Math.max(1,total);g.setColor(colors[i]);g.draw(new Arc2D.Double(x+9,y+9,size-18,size-18,angle,-extent,Arc2D.OPEN));angle-=extent;}
                g.setColor(Theme.INK);g.setFont(Theme.font(25,true));String s=String.valueOf(total);
                g.drawString(s,(getWidth()-g.getFontMetrics().stringWidth(s))/2,getHeight()/2+3);
                g.setFont(Theme.font(11,false));g.setColor(Theme.MUTED);String t="Requests";g.drawString(t,(getWidth()-g.getFontMetrics().stringWidth(t))/2,getHeight()/2+20);
                g.dispose();
            }
        };
        chart.setPreferredSize(new Dimension(165,170));
        JPanel legend=Theme.transparent(new GridLayout(4,1,0,8));
        for(int i=0;i<4;i++){
            JPanel row=Theme.transparent(new BorderLayout(8,0));JLabel dot=Theme.label("●",14,true,colors[i]);row.add(dot,BorderLayout.WEST);
            row.add(Theme.label(names[i],12,false,Theme.MUTED),BorderLayout.CENTER);row.add(Theme.label(String.valueOf(counts[i]),14,true,Theme.INK),BorderLayout.EAST);legend.add(row);
        }
        JPanel inner=Theme.transparent(new BorderLayout(12,0));inner.add(chart,BorderLayout.CENTER);inner.add(legend,BorderLayout.EAST);p.add(inner,BorderLayout.CENTER);
        return p;
    }
}
