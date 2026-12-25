import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.*;

public class ReportsForm extends JPanel {
    private final Analytics analytics;
    private final JComboBox<String> filter=new JComboBox<>();
    private final DefaultTableModel model=new DefaultTableModel(new String[]{
            "Blood group","Total donors","Available","Pending","Matched","Completed","Requested units","Allocated units","Outstanding"},0){
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JPanel metrics=Theme.transparent(new GridLayout(1,4,12,0));
    private final JLabel feedback=Theme.label("Export contains aggregate counts only.",12,false,Theme.MUTED);
    public ReportsForm(DataStore store){
        super(new BorderLayout(14,14));setBackground(Theme.BG);setBorder(BorderFactory.createEmptyBorder(21,23,23,23));
        analytics=new Analytics(store,true,Accounts.ADMIN);
        JPanel top=Theme.transparent(new BorderLayout(0,12));
        JPanel header=Theme.transparent(new BorderLayout());header.add(Theme.heading("Reports & analytics","Review allocation progress and export an aggregate report."),BorderLayout.WEST);
        JButton export=Theme.button("Export CSV",true);
        JPanel buttons=Theme.transparent(new FlowLayout(FlowLayout.RIGHT,0,4));buttons.add(export);header.add(buttons,BorderLayout.EAST);
        top.add(header,BorderLayout.NORTH);top.add(metrics,BorderLayout.CENTER);add(top,BorderLayout.NORTH);
        JPanel card=Theme.card(new BorderLayout(0,12),15);
        JPanel tools=Theme.transparent(new BorderLayout());
        tools.add(Theme.label("Blood group analysis",17,true,Theme.INK),BorderLayout.WEST);
        filter.addItem("All blood groups");for(BloodGroup g:BloodGroup.values())filter.addItem(g.toString());
        Theme.input(filter);tools.add(filter,BorderLayout.EAST);card.add(tools,BorderLayout.NORTH);
        JTable table=new JTable(model);Theme.styleTable(table);
        JScrollPane sc=Theme.scroll(table);sc.setColumnHeaderView(table.getTableHeader());card.add(sc,BorderLayout.CENTER);card.add(feedback,BorderLayout.SOUTH);
        add(card,BorderLayout.CENTER);
        JPanel bottom=Theme.card(new BorderLayout(),14);
        bottom.add(Theme.label("Requested and allocated figures exclude cancelled requests; outstanding counts only open requests.",12,false,Theme.MUTED));
        add(bottom,BorderLayout.SOUTH);
        filter.addActionListener(e->refresh());export.addActionListener(e->export());refresh();
    }
    private BloodGroup selectedGroup(){int i=filter.getSelectedIndex();return i<=0?null:BloodGroup.values()[i-1];}
    private void refresh(){
        BloodGroup selected=selectedGroup();metrics.removeAll();
        metrics.add(Theme.stat("REQUESTED UNITS",String.valueOf(analytics.requested(selected)),"Non-cancelled requests",Theme.INK));
        metrics.add(Theme.stat("ALLOCATED UNITS",String.valueOf(analytics.allocated(selected)),"Recorded donation links",Theme.BLUE));
        metrics.add(Theme.stat("OUTSTANDING",String.valueOf(analytics.outstanding(selected)),"Open requests only",Theme.AMBER));
        metrics.add(Theme.stat("ALLOCATION RATE",analytics.rate(selected)+"%","Allocated / requested",Theme.GREEN));
        metrics.revalidate();metrics.repaint();model.setRowCount(0);
        for(BloodGroup g:BloodGroup.values())if(selected==null||selected==g)model.addRow(new Object[]{g,analytics.allDonors(g),analytics.available(g),
            analytics.requests(RequestStatus.Pending,g),analytics.requests(RequestStatus.Matched,g),analytics.requests(RequestStatus.Completed,g),
            analytics.requested(g),analytics.allocated(g),analytics.outstanding(g)});
    }
    private void export(){
        JFileChooser chooser=new JFileChooser();chooser.setDialogTitle("Save aggregate report");chooser.setSelectedFile(new java.io.File("blood_donation_report.csv"));
        if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        Path path=chooser.getSelectedFile().toPath();
        if(!path.getFileName().toString().toLowerCase().endsWith(".csv"))path=path.resolveSibling(path.getFileName()+".csv");
        if(Files.exists(path)&&JOptionPane.showConfirmDialog(this,"Replace the existing file?","Confirm export",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        try{analytics.export(path,selectedGroup());feedback.setText("Report saved: "+path.getFileName());feedback.setForeground(Theme.GREEN);}
        catch(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Could not export",JOptionPane.ERROR_MESSAGE);}
    }
}
