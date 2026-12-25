import javax.swing.*;
import java.awt.*;

public class DonorForm extends FormPanel {
    final JTextField name = new JTextField(), email = new JTextField(), phone = new JTextField();
    final JComboBox<BloodGroup> group = new JComboBox<>(BloodGroup.values());
    final JRadioButton available = new JRadioButton("Available", true);
    final JRadioButton unavailable = new JRadioButton("Unavailable");

    public DonorForm(DataStore store, boolean admin) {
        super(store, admin, admin ? "Donor management" : "Available donors",
                admin ? "Register donors and manage their availability."
                        : "Find available donors or register a new donor.",
                new String[]{"ID", "Name", "Group", "Availability", "Phone", "Email"});
        field("Full name", name);
        field("Email", email);
        field("Phone", phone);
        field("Blood group", group);
        ButtonGroup availabilityGroup = new ButtonGroup();
        availabilityGroup.add(available);
        availabilityGroup.add(unavailable);
        JPanel radio = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        radio.setOpaque(false);
        available.setOpaque(false);
        unavailable.setOpaque(false);
        radio.add(available);
        radio.add(unavailable);
        available.setEnabled(admin);
        unavailable.setEnabled(admin);
        field("Availability", radio);

        button("Add", () -> {
            store.saveDonor(values(store.nextDonorId()), admin);
            completed("Donor added.");
        }, true);
        if (admin) {
            button("Update", () -> { store.saveDonor(values(selected()), true); completed("Donor updated."); }, false);
            button("Delete", () -> { int id = selected(); if (confirmDelete()) {
                store.deleteDonor(id, true); completed("Donor deleted.");
            } }, false);
        }
        button("Clear", this::clear, false);
        refresh();
    }

    private Donor values(int id) {
        return new Donor(id, name.getText().trim(), email.getText().trim(), phone.getText().trim(),
                (BloodGroup) group.getSelectedItem(),
                admin && unavailable.isSelected() ? Availability.Unavailable : Availability.Available);
    }

    void refresh() {
        resetSelection();
        model.setRowCount(0);
        for (Donor d : store.donors) {
            if (admin || d.availability == Availability.Available)
                model.addRow(new Object[]{d.id, d.name, d.bloodGroup, d.availability, d.phone, d.email});
        }
        filter();
    }

    void selectRecord(int id) {
        Donor d = store.donor(id);
        if (d == null) return;
        name.setText(d.name); email.setText(d.email); phone.setText(d.phone);
        group.setSelectedItem(d.bloodGroup);
        available.setSelected(d.availability == Availability.Available);
        unavailable.setSelected(d.availability == Availability.Unavailable);
    }

    void clear() {
        resetSelection();
        name.setText(""); email.setText(""); phone.setText("");
        group.setSelectedIndex(0); available.setSelected(true);
    }
}
