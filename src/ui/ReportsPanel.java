package medicareplus.ui;

import medicareplus.model.Appointment;
import medicareplus.model.Doctor;
import medicareplus.model.Patient;
import medicareplus.util.DataStore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class ReportsPanel extends JPanel {

    private JTextArea reportArea;
    private JButton generateButton;

    public ReportsPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(new EmptyBorder(10,10,10,10));

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(reportArea), BorderLayout.CENTER);

        generateButton = new JButton("Generate Monthly Report");
        add(generateButton, BorderLayout.SOUTH);

        generateButton.addActionListener(e -> generateReport());
    }

    private void generateReport(){
        reportArea.setText(""); // Clear previous report

        SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM yyyy");

        // Group appointments by month
        Map<String, List<Appointment>> monthlyMap = new TreeMap<>();

        for(Appointment ap: DataStore.appointments){
            String month = monthFormat.format(ap.getAppointmentDate());
            monthlyMap.putIfAbsent(month, new ArrayList<>());
            monthlyMap.get(month).add(ap);
        }

        StringBuilder report = new StringBuilder();
        report.append("------ MEDICARE PLUS MONTHLY REPORT ------\n\n");

        for(String month : monthlyMap.keySet()){
            List<Appointment> monthlyAppointments = monthlyMap.get(month);
            report.append("Month: ").append(month).append("\n");
            report.append("Total Appointments: ").append(monthlyAppointments.size()).append("\n");

            // Doctor Performance
            Map<String, List<Appointment>> doctorMap = monthlyAppointments.stream()
                    .filter(a -> a.getAssignedDoctorId() != null)
                    .collect(Collectors.groupingBy(Appointment::getAssignedDoctorId));

            report.append("\nDoctor Performance:\n");
            for(String doctorId : doctorMap.keySet()){
                Doctor doc = DataStore.doctors.stream().filter(d -> d.getDoctorId().equals(doctorId)).findFirst().orElse(null);
                if(doc == null) continue;

                List<Appointment> docAppointments = doctorMap.get(doctorId);
                long completed = docAppointments.stream().filter(a -> a.getStatus().equalsIgnoreCase("Completed")).count();
                long canceled = docAppointments.stream().filter(a -> a.getStatus().equalsIgnoreCase("Canceled")).count();
                long delayed = docAppointments.stream().filter(a -> a.getStatus().equalsIgnoreCase("Delayed")).count();

                report.append(String.format("Dr. %s (%s): Total: %d | Completed: %d | Canceled: %d | Delayed: %d\n",
                        doc.getName(), doc.getSpecialty(), docAppointments.size(), completed, canceled, delayed));
            }

            // Patient Visits
            Map<String, List<Appointment>> patientMap = monthlyAppointments.stream()
                    .collect(Collectors.groupingBy(Appointment::getNic));

            report.append("\nPatient Visits:\n");
            for(String nic : patientMap.keySet()){
                Patient patient = DataStore.patients.stream().filter(p -> p.getNic().equals(nic)).findFirst().orElse(null);
                if(patient == null) continue;

                report.append(String.format("%s (%s): %d visits\n", patient.getName(), nic, patientMap.get(nic).size()));
            }

            report.append("\n----------------------------------------\n\n");
        }

        reportArea.setText(report.toString());
    }
}