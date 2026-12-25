import javax.swing.*;
import java.util.Date;

public class RequestForm extends FormPanel {
    final JTextField patient = new JTextField(), phone = new JTextField(), hospital = new JTextField();
    final JComboBox<BloodGroup> group = new JComboBox<>(BloodGroup.values());
    final JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
    final DatePicker date = new DatePicker();
    final JComboBox<RequestStatus> status = new JComboBox<>(RequestStatus.values());
    final String sessionEmail;

    public RequestForm(DataStore store, boolean admin, String sessionEmail) {
        super(store, admin, admin ? "Blood request management" : "My blood requests",
                admin ? "Create, review and update requests."
                        : "Submit requests and view your own matching status.",
                new String[]{"ID","Patient","Group","Status","Qty","Allocated","Hospital","Date","Phone","Matched contacts"});
        this.sessionEmail = sessionEmail;
        field("Patient name", patient);
        field("Contact phone", phone);
        field("Blood group", group);
        field("Hospital", hospital);
        field("Quantity (units)", quantity);
        field("Request date", date);
        field("Request status", status);
        status.setEnabled(admin);
        button("Add", () -> { store.saveRequest(values(store.nextRequestId(), true), admin); completed("Request submitted."); }, true);
        if (admin) {
            button("Update", () -> { store.saveRequest(values(selected(), false), true); completed("Request updated."); }, false);
            button("Delete", () -> { int id = selected(); if (confirmDelete()) {
                store.deleteRequest(id, true); completed("Request deleted.");
            } }, false);
        }
        button("Clear", this::clear, false);
        refresh();
    }

    private BloodRequest values(int id, boolean isNew) throws Exception {
        quantity.commitEdit();
        String owner = isNew ? sessionEmail : store.request(id).requesterEmail;
        return new BloodRequest(id, patient.getText().trim(), phone.getText().trim(),
                (BloodGroup) group.getSelectedItem(), hospital.getText().trim(),
                (Integer) quantity.getValue(), date.getDate(),
                !admin || isNew ? RequestStatus.Pending : (RequestStatus) status.getSelectedItem(), owner);
    }

    void refresh() {
        resetSelection();
        model.setRowCount(0);
        for (BloodRequest r : store.requests)
            if (admin || sessionEmail.equals(r.requesterEmail))
                model.addRow(new Object[]{r.id, r.patientName, r.bloodGroup, r.status, r.quantity, store.allocated(r.id),
                        r.hospital, dateText(r.requestDate), r.phone, store.matchedContacts(r.id)});
        filter();
    }

    void selectRecord(int id) {
        BloodRequest r = store.request(id);
        if (r == null) return;
        patient.setText(r.patientName); phone.setText(r.phone); hospital.setText(r.hospital);
        group.setSelectedItem(r.bloodGroup); quantity.setValue(r.quantity);
        date.setDate(r.requestDate); status.setSelectedItem(r.status);
    }

    void clear() {
        resetSelection();
        patient.setText(""); phone.setText(""); hospital.setText("");
        group.setSelectedIndex(0); quantity.setValue(1);
        date.setDate(new Date()); status.setSelectedItem(RequestStatus.Pending);
    }
}
