package medicareplus.ui;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("MediCare Plus");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 700);
            frame.setLocationRelativeTo(null);

            JTabbedPane tabs = new JTabbedPane();

            // Home tab now receives tabs reference for navigation
            tabs.addTab("Home", new HomePanel(tabs));
            tabs.addTab("Patients", new PatientPanel());
            tabs.addTab("Doctors", new DoctorPanel());
            tabs.addTab("Appointments", new AppointmentPanel());
            tabs.addTab("Reports", new ReportsPanel());

            frame.add(tabs);
            frame.setVisible(true);
        });
    }
}