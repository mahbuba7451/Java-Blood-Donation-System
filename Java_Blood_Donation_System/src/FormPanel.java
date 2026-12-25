import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

abstract class FormPanel extends JPanel {
    protected final DataStore store;
    protected final boolean admin;
    protected final JPanel fields = new JPanel(new GridBagLayout());
    protected final JPanel actions = new JPanel(new GridLayout(0,2,8,8));
    protected final JTextField search = new JTextField(13);
    protected final DefaultTableModel model;
    protected final JTable table;
    protected final JComboBox<String> groupFilter = new JComboBox<>();
    protected final JComboBox<String> statusFilter = new JComboBox<>();
    protected final JLabel count = Theme.label("0 records",12,true,Theme.MUTED);
    protected final JLabel feedback = Theme.label("Select a row to view details.",11,false,Theme.MUTED);
    private final JLabel editorTitle = Theme.label("Record details",17,true,Theme.INK);
    private final int groupColumn, statusColumn;
    protected int selectedId;
    private int fieldRow;
    static final Color RED=Theme.RED,INK=Theme.INK,PAPER=Theme.BG;

    FormPanel(DataStore store, boolean admin, String title, String hint, String[] columns) {
        super(new BorderLayout(16,16));
        this.store=store;this.admin=admin;setBackground(PAPER);
        setBorder(BorderFactory.createEmptyBorder(21,23,23,23));
        add(Theme.heading(title,hint),BorderLayout.NORTH);
        JPanel editor=Theme.card(new BorderLayout(0,9),15);
        editor.setPreferredSize(new Dimension(310,510));
        editor.add(editorTitle,BorderLayout.NORTH);
        fields.setOpaque(false);
        JPanel top=Theme.transparent(new BorderLayout());top.add(fields,BorderLayout.NORTH);
        JScrollPane editorScroll=Theme.scroll(top);editorScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        editor.add(editorScroll,BorderLayout.CENTER);
        actions.setOpaque(false);editor.add(actions,BorderLayout.SOUTH);
        model=new DefaultTableModel(columns,0){
            public boolean isCellEditable(int r,int c){return false;}
            public Class<?> getColumnClass(int column){
                for(int i=0;i<getRowCount();i++)if(getValueAt(i,column)!=null)return getValueAt(i,column).getClass();
                return Object.class;
            }
        };
        table=new JTable(model);table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);Theme.styleTable(table);
        int gi=-1,si=-1;
        for(int i=0;i<columns.length;i++){
            String col=columns[i]; int w=104;
            if(col.equals("ID"))w=54;else if(col.equals("Group")){w=68;gi=i;}
            else if(col.equals("Qty"))w=57;
            else if(col.equals("Allocated"))w=92;
            else if(col.equals("Status")||col.equals("Availability")){w=120;si=i;}
            else if(col.contains("Email")||col.contains("Contacts")||col.equals("Notes"))w=205;
            else if(col.contains("Name")||col.equals("Patient")||col.equals("Donor"))w=142;
            else if(col.equals("Hospital"))w=140;
            table.getColumnModel().getColumn(i).setPreferredWidth(w);
        }
        groupColumn=gi;statusColumn=si;
        groupFilter.addItem("All groups");for(BloodGroup g:BloodGroup.values())groupFilter.addItem(g.toString());
        statusFilter.addItem("All statuses");
        if(si>=0){
            if(columns[si].equals("Availability"))for(Availability s:Availability.values())statusFilter.addItem(s.toString());
            else for(RequestStatus s:RequestStatus.values())statusFilter.addItem(s.toString());
        }
        JPanel list=Theme.card(new BorderLayout(0,12),15);
        JPanel toolbar=Theme.transparent(new BorderLayout(0,8));
        JPanel head=Theme.transparent(new BorderLayout());head.add(Theme.label("Records",17,true,INK),BorderLayout.WEST);head.add(count,BorderLayout.EAST);toolbar.add(head,BorderLayout.NORTH);
        JPanel filters=Theme.transparent(new GridBagLayout());
        GridBagConstraints f=new GridBagConstraints();f.gridy=0;f.gridx=0;f.insets=new Insets(0,0,0,6);
        filters.add(Theme.label("Search",11,true,Theme.MUTED),f);
        search.setToolTipText("Search all visible record fields");Theme.input(search);search.setMinimumSize(new Dimension(50,32));
        f.gridx++;f.weightx=1;f.fill=GridBagConstraints.HORIZONTAL;filters.add(search,f);f.weightx=0;f.fill=GridBagConstraints.NONE;
        if(gi>=0){Theme.input(groupFilter);f.gridx++;filters.add(groupFilter,f);}
        if(si>=0){Theme.input(statusFilter);f.gridx++;filters.add(statusFilter,f);}
        JButton reset=Theme.button("Reset",false);reset.addActionListener(e->{search.setText("");groupFilter.setSelectedIndex(0);statusFilter.setSelectedIndex(0);clear();refresh();filter();});
        f.gridx++;f.insets=new Insets(0,0,0,0);filters.add(reset,f);
        toolbar.add(filters,BorderLayout.SOUTH);list.add(toolbar,BorderLayout.NORTH);
        JScrollPane scroll=Theme.scroll(table);scroll.setColumnHeaderView(table.getTableHeader());
        list.add(scroll,BorderLayout.CENTER);list.add(feedback,BorderLayout.SOUTH);
        add(editor,BorderLayout.WEST);add(list,BorderLayout.CENTER);
        search.getDocument().addDocumentListener(new DocumentListener(){
            public void insertUpdate(DocumentEvent e){filter();}public void removeUpdate(DocumentEvent e){filter();}public void changedUpdate(DocumentEvent e){filter();}
        });
        groupFilter.addActionListener(e->filter());statusFilter.addActionListener(e->filter());
        table.getRowSorter().addRowSorterListener(e->updateCount());
        model.addTableModelListener(e->SwingUtilities.invokeLater(this::updateCount));
        table.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0){
                int row=table.convertRowIndexToModel(table.getSelectedRow());selectedId=(Integer)model.getValueAt(row,0);
                editorTitle.setText("Editing record #"+selectedId);selectRecord(selectedId);
            } else if(!e.getValueIsAdjusting()&&table.getSelectedRow()<0){selectedId=0;editorTitle.setText("Record details");}
        });
    }
    @SuppressWarnings("unchecked") protected void filter(){
        TableRowSorter<DefaultTableModel> sorter=(TableRowSorter<DefaultTableModel>)table.getRowSorter();
        String query=search.getText().trim().toLowerCase(Locale.ROOT);
        String group=Objects.toString(groupFilter.getSelectedItem(),"All groups"),status=Objects.toString(statusFilter.getSelectedItem(),"All statuses");
        sorter.setRowFilter(new RowFilter<DefaultTableModel,Integer>(){
            public boolean include(Entry<? extends DefaultTableModel,? extends Integer> entry){
                if(groupColumn>=0&&!group.equals("All groups")&&!group.equals(entry.getStringValue(groupColumn)))return false;
                if(statusColumn>=0&&!status.equals("All statuses")&&!status.equals(entry.getStringValue(statusColumn)))return false;
                for(int i=0;i<entry.getValueCount();i++)if(entry.getStringValue(i).toLowerCase(Locale.ROOT).contains(query))return true;
                return false;
            }
        }); updateCount();
    }
    private void updateCount(){count.setText(table.getRowCount()+" of "+model.getRowCount()+" records");}
    protected void field(String label,JComponent input){
        GridBagConstraints c=new GridBagConstraints();c.gridx=0;c.gridy=fieldRow++;c.anchor=GridBagConstraints.WEST;c.insets=new Insets(1,0,2,0);
        fields.add(Theme.label(label,11,true,Theme.MUTED),c);c.gridy=fieldRow++;c.fill=GridBagConstraints.HORIZONTAL;c.weightx=1;
        c.insets=new Insets(0,0,3,0);if(input instanceof JTextField||input instanceof JComboBox)Theme.input(input);
        fields.add(input,c);
    }
    protected interface Action{void run()throws Exception;}
    protected void button(String title,Action action,boolean primary){
        JButton b=Theme.button(title,primary);b.addActionListener(e->{try{action.run();}catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Could not save",JOptionPane.ERROR_MESSAGE);
        }});actions.add(b);
    }
    protected int selected(){if(selectedId==0)throw new IllegalArgumentException("Select a record from the table.");return selectedId;}
    protected boolean confirmDelete(){return JOptionPane.showConfirmDialog(this,"Delete the selected record?","Confirm deletion",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;}
    protected void completed(String message){refresh();clear();filter();feedback.setForeground(Theme.GREEN);feedback.setText(message);}
    protected static String dateText(Date date){return new SimpleDateFormat("yyyy-MM-dd").format(date);}
    protected void resetSelection(){table.clearSelection();selectedId=0;editorTitle.setText("Record details");}
    abstract void refresh();abstract void selectRecord(int id);abstract void clear();
}
