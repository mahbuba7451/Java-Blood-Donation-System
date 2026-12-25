import javax.swing.*;
import java.util.*;
import java.awt.*;

public class DonationForm extends FormPanel {
    final JComboBox<Donor> donors = new JComboBox<>();
    final JComboBox<BloodRequest> requests = new JComboBox<>();
    final DatePicker date = new DatePicker();
    final JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
    final JTextField notes = new JTextField();
    final JTextArea matchInfo = new JTextArea(3,18);
    private Donation editing;
    private boolean filling;

    public DonationForm(DataStore store) {
        super(store,true,"Matching center","Select a request to instantly see matching available donors.",
                new String[]{"ID","Donor","Patient","Group","Qty","Date","Notes"});
        field("Blood request (oldest first)",requests);
        field("Suggested donors (same blood group)",donors);
        matchInfo.setEditable(false);matchInfo.setLineWrap(true);matchInfo.setWrapStyleWord(true);
        matchInfo.setFont(Theme.font(12,false));matchInfo.setForeground(Theme.BLUE);matchInfo.setBackground(Theme.BLUE_BG);
        matchInfo.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        field("Allocation summary",matchInfo);
        field("Donation date",date);
        field("Quantity (units)",quantity);field("Notes",notes);
        requests.addActionListener(e->{if(!filling)updateSuggestions();});
        button("Add match",()->{store.saveDonation(values(store.nextDonationId()),true);completed("Donation link created.");},true);
        button("Update",()->{store.saveDonation(values(selected()),true);completed("Donation updated.");},false);
        button("Delete",()->{int id=selected();if(confirmDelete()){store.deleteDonation(id,true);completed("Donation deleted.");}},false);
        button("Clear",this::clear,false);
        refresh();
    }
    private void choices(Donation match){
        filling=true;editing=match;requests.removeAllItems();
        ArrayList<BloodRequest> ordered=new ArrayList<>(store.requests);
        ordered.sort(Comparator.comparing(r->r.requestDate));
        for(BloodRequest r:ordered)
            if(((r.status==RequestStatus.Pending||r.status==RequestStatus.Matched)&&store.remaining(r)>0)||
                    (match!=null&&r.id==match.requestId))requests.addItem(r);
        if(match!=null)requests.setSelectedItem(store.request(match.requestId));
        filling=false;updateSuggestions();
    }
    private void updateSuggestions(){
        BloodRequest r=(BloodRequest)requests.getSelectedItem();
        donors.removeAllItems();
        if(r==null){matchInfo.setText("No open request needs allocation.");return;}
        ArrayList<Donor> suggested=store.suggestions(r,editing);
        for(Donor d:suggested)donors.addItem(d);
        int allocated=store.allocated(r.id);
        matchInfo.setText(r.bloodGroup+"  |  "+suggested.size()+" candidate(s)\n"+
                allocated+" / "+r.quantity+" units allocated; "+store.remaining(r)+" remaining.");
    }
    private Donation values(int id)throws Exception{
        quantity.commitEdit();
        Donor d=(Donor)donors.getSelectedItem();BloodRequest r=(BloodRequest)requests.getSelectedItem();
        if(d==null||r==null)throw new IllegalArgumentException("Select an available matching donor and open request.");
        return new Donation(id,d.id,r.id,date.getDate(),(Integer)quantity.getValue(),notes.getText().trim());
    }
    void refresh(){
        resetSelection();choices(null);model.setRowCount(0);
        for(Donation m:store.donations){
            Donor d=store.donor(m.donorId);BloodRequest r=store.request(m.requestId);
            model.addRow(new Object[]{m.id,d.name,r.patientName,d.bloodGroup,m.quantity,dateText(m.donationDate),m.notes});
        }
        filter();
    }
    void selectRecord(int id){
        Donation m=store.donation(id);if(m==null)return;choices(m);
        donors.setSelectedItem(store.donor(m.donorId));date.setDate(m.donationDate);quantity.setValue(m.quantity);notes.setText(m.notes);
    }
    void clear(){resetSelection();choices(null);date.setDate(new Date());quantity.setValue(1);notes.setText("");}
}
