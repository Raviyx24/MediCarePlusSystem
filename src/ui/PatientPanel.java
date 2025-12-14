package medicareplus.ui;

import medicareplus.model.Patient;
import medicareplus.util.DataStore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PatientPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;

    private JTextField nameField;
    private JTextField nicField;
    private JTextField contactField;
    private JRadioButton maleRadio;
    private JRadioButton femaleRadio;
    private JSpinner dobSpinner;
    private JTextField historyField;

    private int selectedRow = -1;

    public PatientPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Table setup
        model = new DefaultTableModel(new String[]{"ID", "Name", "NIC", "Contact", "Gender", "DOB", "Age", "Medical History"}, 0);
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        refreshTable();

        // Table click listener
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    nameField.setText(table.getValueAt(selectedRow, 1).toString());
                    nicField.setText(table.getValueAt(selectedRow, 2).toString());
                    contactField.setText(table.getValueAt(selectedRow, 3).toString());
                    String gender = table.getValueAt(selectedRow, 4).toString();
                    if (gender.equalsIgnoreCase("Male")) maleRadio.setSelected(true);
                    else femaleRadio.setSelected(true);
                    try {
                        Date dob = new SimpleDateFormat("yyyy-MM-dd").parse(table.getValueAt(selectedRow, 5).toString());
                        dobSpinner.setValue(dob);
                    } catch (Exception ex) { ex.printStackTrace(); }
                    historyField.setText(table.getValueAt(selectedRow, 7).toString());
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Patient Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField(15);
        nicField = new JTextField(15);
        contactField = new JTextField(15);

        maleRadio = new JRadioButton("Male");
        femaleRadio = new JRadioButton("Female");
        ButtonGroup genderGroup = new ButtonGroup();
        genderGroup.add(maleRadio);
        genderGroup.add(femaleRadio);

        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        genderPanel.add(maleRadio);
        genderPanel.add(femaleRadio);

        // DOB Spinner
        dobSpinner = new JSpinner(new SpinnerDateModel());
        dobSpinner.setEditor(new JSpinner.DateEditor(dobSpinner, "yyyy-MM-dd"));

        historyField = new JTextField(20);

        // Row 0
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("NIC:"), gbc);
        gbc.gridx = 3;
        formPanel.add(nicField, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Contact:"), gbc);
        gbc.gridx = 1;
        formPanel.add(contactField, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Gender:"), gbc);
        gbc.gridx = 3;
        formPanel.add(genderPanel, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Date of Birth:"), gbc);
        gbc.gridx = 1;
        formPanel.add(dobSpinner, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Medical History:"), gbc);
        gbc.gridx = 3;
        formPanel.add(historyField, gbc);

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

        // Button Actions
        addButton.addActionListener(e -> addPatient());
        updateButton.addActionListener(e -> updatePatient());
        deleteButton.addActionListener(e -> deletePatient());
        newButton.addActionListener(e -> clearFields());
    }

    // Add Patient
    private void addPatient() {
        if (!validateFields()) return;

        // NIC uniqueness check
        for (Patient p : DataStore.patients) {
            if (p.getNic().equalsIgnoreCase(nicField.getText())) {
                JOptionPane.showMessageDialog(this, "A patient with this NIC already exists!");
                return;
            }
        }

        Patient p = new Patient(
                DataStore.patients.size() + 1,
                nameField.getText(),
                nicField.getText(),
                contactField.getText(),
                maleRadio.isSelected() ? "Male" : "Female",
                (Date) dobSpinner.getValue(),
                historyField.getText()
        );

        DataStore.patients.add(p);
        refreshTable();
        clearFields();
    }

    // Update Patient
    private void updatePatient() {
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a patient to update.");
            return;
        }
        if (!validateFields()) return;

        // NIC uniqueness check
        String newNIC = nicField.getText();
        for (int i = 0; i < DataStore.patients.size(); i++) {
            if (i != selectedRow && DataStore.patients.get(i).getNic().equalsIgnoreCase(newNIC)) {
                JOptionPane.showMessageDialog(this, "Another patient with this NIC already exists!");
                return;
            }
        }

        Patient p = DataStore.patients.get(selectedRow);
        p.setName(nameField.getText());
        p.setNic(newNIC);
        p.setContactNumber(contactField.getText());
        p.setGender(maleRadio.isSelected() ? "Male" : "Female");
        p.setDob((Date) dobSpinner.getValue());
        p.setMedicalHistory(historyField.getText());

        refreshTable();
        clearFields();
    }

    private void deletePatient() {
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a patient to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this patient?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            DataStore.patients.remove(selectedRow);
            refreshTable();
            clearFields();
        }
    }

    private void clearFields() {
        nameField.setText("");
        nicField.setText("");
        contactField.setText("");
        maleRadio.setSelected(true);
        dobSpinner.setValue(new Date());
        historyField.setText("");
        selectedRow = -1;
        table.clearSelection();
    }

    private boolean validateFields() {
        if (nameField.getText().isEmpty() || nicField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and NIC are required!");
            return false;
        }
        return true;
    }

    private void refreshTable() {
        model.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Patient p : DataStore.patients) {
            model.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getNic(),
                    p.getContactNumber(),
                    p.getGender(),
                    sdf.format(p.getDob()),
                    p.getAge(),
                    p.getMedicalHistory()
            });
        }
    }
}