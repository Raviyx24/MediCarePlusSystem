package medicareplus.ui;

import medicareplus.model.Appointment;
import medicareplus.model.Patient;
import medicareplus.model.Doctor;
import medicareplus.util.DataStore;
import medicareplus.util.Notification;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class AppointmentPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    private JTextField nicField;
    private JTextField nameField;
    private JComboBox<String> specialtyBox;
    private JCheckBox urgentCheck;
    private JSpinner dateSpinner;

    private int selectedRow = -1;

    private final String[] SPECIALTIES = {"General", "Cardiology", "Dermatology", "Neurology", "Pediatrics", "Orthopedics"};

    public AppointmentPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10,10,10,10));

        // Table setup with Status column
        model = new DefaultTableModel(new String[]{
                "NIC", "Patient Name", "Specialty", "Urgent", "Appointment Date", "Assigned Doctor", "Status"
        }, 0);
        table = new JTable(model);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Apply color-coded renderer to all columns
        StatusTableCellRenderer renderer = new StatusTableCellRenderer();
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        refreshTable();

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    nicField.setText(table.getValueAt(selectedRow,0).toString());
                    nameField.setText(table.getValueAt(selectedRow,1).toString());
                    specialtyBox.setSelectedItem(table.getValueAt(selectedRow,2).toString());
                    urgentCheck.setSelected(table.getValueAt(selectedRow,3).toString().equals("Yes"));
                    try {
                        Date d = new SimpleDateFormat("yyyy-MM-dd").parse(table.getValueAt(selectedRow,4).toString());
                        dateSpinner.setValue(d);
                    } catch (Exception ex){ ex.printStackTrace(); }
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Appointment Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nicField = new JTextField(15);
        nameField = new JTextField(15);
        nameField.setEditable(false);
        specialtyBox = new JComboBox<>(SPECIALTIES);
        urgentCheck = new JCheckBox("Urgent");
        dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner,"yyyy-MM-dd"));

        // NIC row
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("NIC:"), gbc);
        gbc.gridx = 1;
        formPanel.add(nicField, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel(" Name:"), gbc);
        gbc.gridx = 3;
        formPanel.add(nameField, gbc);

        // Specialty row
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Specialty:"), gbc);
        gbc.gridx = 1;
        formPanel.add(specialtyBox, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Urgent:"), gbc);
        gbc.gridx = 3;
        formPanel.add(urgentCheck, gbc);

        // Date row
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Appointment Date:"), gbc);
        gbc.gridx = 1;
        formPanel.add(dateSpinner, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER,10,5));
        JButton addButton = new JButton("Add Appointment");
        JButton assignDoctorButton = new JButton("Assign Doctor");
        JButton cancelButton = new JButton("Cancel Appointment");
        JButton completeButton = new JButton("Complete");
        JButton delayedButton = new JButton("Delayed");
        JButton rescheduleButton = new JButton("Rescheduled");
        JButton deleteButton = new JButton("Delete");

        buttonPanel.add(addButton);
        buttonPanel.add(assignDoctorButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(completeButton);
        buttonPanel.add(delayedButton);
        buttonPanel.add(rescheduleButton);
        buttonPanel.add(deleteButton);

        gbc.gridx=0; gbc.gridy=3; gbc.gridwidth=4;
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.SOUTH);

        // NIC auto-fill name
        nicField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent e) {
                String nic = nicField.getText().trim();
                Patient p = DataStore.patients.stream().filter(pt -> pt.getNic().equalsIgnoreCase(nic)).findFirst().orElse(null);
                if(p != null){
                    nameField.setText(p.getName());
                } else {
                    nameField.setText("");
                }
            }
        });

        // ---------------- Button Actions ----------------
        addButton.addActionListener(e -> addAppointment());
        assignDoctorButton.addActionListener(e -> assignDoctorAction());
        cancelButton.addActionListener(e -> updateStatus("Canceled"));
        completeButton.addActionListener(e -> updateStatus("Completed"));
        delayedButton.addActionListener(e -> updateStatus("Delayed"));
        rescheduleButton.addActionListener(e -> updateStatus("Rescheduled"));
        deleteButton.addActionListener(e -> deleteAppointment());
    }

    // ---------------- Appointment Actions ----------------

    private void addAppointment(){
        String nic = nicField.getText().trim();
        String name = nameField.getText().trim();
        String specialty = specialtyBox.getSelectedItem().toString();
        boolean urgent = urgentCheck.isSelected();
        Date date = (Date) dateSpinner.getValue();

        if(nic.isEmpty() || name.isEmpty()){
            JOptionPane.showMessageDialog(this, "Please enter a valid NIC of a registered patient!");
            return;
        }

        Patient p = DataStore.patients.stream().filter(pt -> pt.getNic().equalsIgnoreCase(nic)).findFirst().orElse(null);
        if(p == null){
            JOptionPane.showMessageDialog(this, "Patient with NIC " + nic + " is not registered!");
            return;
        }

        Appointment ap = new Appointment(nic, name, specialty, urgent, date);
        DataStore.appointments.add(ap);

        // Automatic doctor assignment
        String doctorId = assignDoctor(ap);
        if (doctorId != null) {
            ap.setAssignedDoctorId(doctorId);
            Notification.notifyPatient(nic,
                    "Doctor assigned: " + doctorId + " for your appointment on " + new SimpleDateFormat("yyyy-MM-dd").format(date),
                    urgent);

            Notification.notifyDoctor(doctorId,
                    "You have been assigned to patient NIC: " + nic + " on " + new SimpleDateFormat("yyyy-MM-dd").format(date),
                    urgent);
        } else {
            ap.setAssignedDoctorId(null);
        }

        Notification.notifyPatient(nic,
                "New appointment scheduled on " + new SimpleDateFormat("yyyy-MM-dd").format(date) + ".", urgent);

        refreshTable();
        clearFields();
    }

    private void assignDoctorAction(){
        if(selectedRow<0){
            JOptionPane.showMessageDialog(this,"Select an appointment to assign a doctor!");
            return;
        }
        Appointment ap = DataStore.appointments.get(selectedRow);
        String doctorId = assignDoctor(ap);
        if(doctorId != null){
            ap.setAssignedDoctorId(doctorId);
            ap.setStatus("Scheduled");

            Notification.notifyPatient(ap.getNic(),
                    "Doctor assigned: " + doctorId + " for your appointment on " + new SimpleDateFormat("yyyy-MM-dd").format(ap.getAppointmentDate()),
                    ap.isUrgent());

            Notification.notifyDoctor(doctorId,
                    "You have been assigned to patient NIC: " + ap.getNic() + " on " + new SimpleDateFormat("yyyy-MM-dd").format(ap.getAppointmentDate()),
                    ap.isUrgent());
        } else {
            JOptionPane.showMessageDialog(this,"No available doctor found for this appointment.");
        }
        refreshTable();
    }

    private void updateStatus(String status){
        if(selectedRow<0){
            JOptionPane.showMessageDialog(this,"Select an appointment to update status!");
            return;
        }
        Appointment ap = DataStore.appointments.get(selectedRow);
        ap.setStatus(status);

        Notification.notifyPatient(ap.getNic(),
                "Your appointment on " + new SimpleDateFormat("yyyy-MM-dd").format(ap.getAppointmentDate()) +
                        " is now marked as " + status + ".", ap.isUrgent());

        if(ap.getAssignedDoctorId()!=null){
            Notification.notifyDoctor(ap.getAssignedDoctorId(),
                    "Appointment for patient NIC " + ap.getNic() + " is now marked as " + status + ".", ap.isUrgent());
        }

        refreshTable();
    }

    private void deleteAppointment(){
        if(selectedRow<0) return;
        int confirm = JOptionPane.showConfirmDialog(this,"Are you sure you want to permanently delete this appointment?","Confirm Delete",JOptionPane.YES_NO_OPTION);
        if(confirm==JOptionPane.YES_OPTION){
            DataStore.appointments.remove(selectedRow);
            refreshTable();
            clearFields();
        }
    }

    private void clearFields(){
        nicField.setText("");
        nameField.setText("");
        specialtyBox.setSelectedIndex(0);
        urgentCheck.setSelected(false);
        dateSpinner.setValue(new Date());
        selectedRow=-1;
        table.clearSelection();
    }

    // ---------------- Doctor Assignment Logic ----------------

    private String assignDoctor(Appointment ap){
        String specialty = ap.getSpecialty();
        Date date = ap.getAppointmentDate();
        String dayOfWeek = new SimpleDateFormat("EEE").format(date);

        List<Doctor> availableDoctors = new ArrayList<>();
        for(Doctor d: DataStore.doctors){
            if(d.getSpecialty().equalsIgnoreCase(specialty) && d.getAvailability().contains(dayOfWeek)){
                availableDoctors.add(d);
            }
        }

        if(availableDoctors.isEmpty()) return null;

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        Doctor selected = null;

        for(Doctor d: availableDoctors){
            Appointment existing = DataStore.appointments.stream()
                    .filter(a -> d.getDoctorId().equals(a.getAssignedDoctorId())
                            && sdf.format(a.getAppointmentDate()).equals(sdf.format(date)))
                    .findFirst().orElse(null);

            if(existing == null){
                selected = d;
                break;
            } else if(ap.isUrgent() && !existing.isUrgent()){
                selected = d;
                existing.setAssignedDoctorId(null);

                Notification.notifyPatient(existing.getNic(),
                        "Your appointment on " + new SimpleDateFormat("yyyy-MM-dd").format(existing.getAppointmentDate())
                                + " has been delayed due to urgent case. Doctor reassigned.", true);

                Notification.notifyDoctor(d.getDoctorId(),
                        "Non-urgent appointment for patient NIC " + existing.getNic()
                                + " has been unassigned due to urgent appointment.", true);

                break;
            }
        }

        return selected != null ? selected.getDoctorId() : null;
    }

    private void refreshTable(){
        model.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Appointment ap: DataStore.appointments){
            String doctorDisplay = "Not Assigned";
            if(ap.getAssignedDoctorId() != null){
                Doctor doc = DataStore.doctors.stream()
                        .filter(d -> d.getDoctorId().equals(ap.getAssignedDoctorId()))
                        .findFirst()
                        .orElse(null);
                if(doc != null){
                    doctorDisplay = ap.getAssignedDoctorId() + " - Dr. " + doc.getName();
                } else {
                    doctorDisplay = ap.getAssignedDoctorId();
                }
            }

            model.addRow(new Object[]{
                    ap.getNic(),
                    ap.getPatientName(),
                    ap.getSpecialty(),
                    ap.isUrgent()?"Yes":"No",
                    sdf.format(ap.getAppointmentDate()),
                    doctorDisplay,
                    ap.getStatus()
            });
        }
    }

    // ---------------- Custom Renderer for Color-Coded Rows ----------------
    private class StatusTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            String status = table.getModel().getValueAt(row, 6).toString(); // Status column

            if (!isSelected) {
                switch (status) {
                    case "Completed":
                        c.setBackground(new Color(198, 239, 206)); // Light green
                        c.setForeground(Color.BLACK);
                        break;
                    case "Canceled":
                        c.setBackground(new Color(255, 199, 206)); // Light red
                        c.setForeground(Color.BLACK);
                        break;
                    case "Delayed":
                        c.setBackground(new Color(255, 235, 156)); // Light yellow
                        c.setForeground(Color.BLACK);
                        break;
                    case "Rescheduled":
                        c.setBackground(new Color(173, 216, 230)); // Light blue
                        c.setForeground(Color.BLACK);
                        break;
                    default:
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                }
            } else {
                c.setBackground(table.getSelectionBackground());
                c.setForeground(table.getSelectionForeground());
            }

            return c;
        }
    }
}