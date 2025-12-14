package medicareplus.ui;

import medicareplus.model.Doctor;
import medicareplus.util.DataStore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;

    private JTextField idField;
    private JTextField nameField;
    private JComboBox<String> specialtyBox;
    private JTextField contactField;
    private JTextField emailField;
    private JCheckBox[] availabilityChecks;

    private int selectedRow = -1;

    private final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    private final String[] SPECIALTIES = {"General", "Cardiology", "Dermatology", "Neurology", "Pediatrics", "Orthopedics"};

    public DoctorPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Table setup
        model = new DefaultTableModel(new String[]{"Doctor ID", "Name", "Specialty", "Contact", "Email", "Availability"}, 0);
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        refreshTable();

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    idField.setText(table.getValueAt(selectedRow, 0).toString());
                    nameField.setText(table.getValueAt(selectedRow, 1).toString());
                    specialtyBox.setSelectedItem(table.getValueAt(selectedRow, 2).toString());
                    contactField.setText(table.getValueAt(selectedRow, 3).toString());
                    emailField.setText(table.getValueAt(selectedRow, 4).toString());
                    String availability = table.getValueAt(selectedRow, 5).toString();
                    for (JCheckBox cb : availabilityChecks) {
                        cb.setSelected(availability.contains(cb.getText()));
                    }
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Doctor Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        idField = new JTextField(10);
        nameField = new JTextField(15);
        specialtyBox = new JComboBox<>(SPECIALTIES);
        contactField = new JTextField(12);
        emailField = new JTextField(15);

        // Availability checkboxes
        JPanel availabilityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        availabilityChecks = new JCheckBox[DAYS.length];
        for (int i = 0; i < DAYS.length; i++) {
            availabilityChecks[i] = new JCheckBox(DAYS[i]);
            availabilityPanel.add(availabilityChecks[i]);
        }

        // Row 0
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Doctor ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 3;
        formPanel.add(nameField, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Specialty:"), gbc);
        gbc.gridx = 1;
        formPanel.add(specialtyBox, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Contact:"), gbc);
        gbc.gridx = 3;
        formPanel.add(contactField, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Availability:"), gbc);
        gbc.gridx = 3;
        formPanel.add(availabilityPanel, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton newButton = new JButton("New");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(newButton);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.SOUTH);

        // Button actions
        addButton.addActionListener(e -> addDoctor());
        updateButton.addActionListener(e -> updateDoctor());
        deleteButton.addActionListener(e -> deleteDoctor());
        newButton.addActionListener(e -> clearFields());
    }

    private void addDoctor() {
        if (!validateFields()) return;

        // Unique Doctor ID check
        for (Doctor d : DataStore.doctors) {
            if (d.getDoctorId().equalsIgnoreCase(idField.getText())) {
                JOptionPane.showMessageDialog(this, "Doctor ID must be unique!");
                return;
            }
        }

        Doctor d = new Doctor(
                idField.getText(),
                nameField.getText(),
                specialtyBox.getSelectedItem().toString(),
                contactField.getText(),
                emailField.getText(),
                getSelectedDays()
        );
        DataStore.doctors.add(d);
        refreshTable();
        clearFields();
    }

    private void updateDoctor() {
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a doctor to update.");
            return;
        }
        if (!validateFields()) return;

        // Unique ID check
        String newId = idField.getText();
        for (int i = 0; i < DataStore.doctors.size(); i++) {
            if (i != selectedRow && DataStore.doctors.get(i).getDoctorId().equalsIgnoreCase(newId)) {
                JOptionPane.showMessageDialog(this, "Doctor ID must be unique!");
                return;
            }
        }

        Doctor d = DataStore.doctors.get(selectedRow);
        d.setDoctorId(newId);
        d.setName(nameField.getText());
        d.setSpecialty(specialtyBox.getSelectedItem().toString());
        d.setContactNumber(contactField.getText());
        d.setEmail(emailField.getText());
        d.setAvailability(getSelectedDays());

        refreshTable();
        clearFields();
    }

    private void deleteDoctor() {
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a doctor to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this doctor?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            DataStore.doctors.remove(selectedRow);
            refreshTable();
            clearFields();
        }
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        specialtyBox.setSelectedIndex(0);
        contactField.setText("");
        emailField.setText("");
        for (JCheckBox cb : availabilityChecks) cb.setSelected(false);
        selectedRow = -1;
        table.clearSelection();
    }

    private boolean validateFields() {
        if (idField.getText().isEmpty() || nameField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Doctor ID and Name are required!");
            return false;
        }
        return true;
    }

    private List<String> getSelectedDays() {
        List<String> days = new ArrayList<>();
        for (JCheckBox cb : availabilityChecks) {
            if (cb.isSelected()) days.add(cb.getText());
        }
        return days;
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (Doctor d : DataStore.doctors) {
            model.addRow(new Object[]{
                    d.getDoctorId(),
                    d.getName(),
                    d.getSpecialty(),
                    d.getContactNumber(),
                    d.getEmail(),
                    String.join(", ", d.getAvailability())
            });
        }
    }
}