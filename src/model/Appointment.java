package medicareplus.model;

import java.util.Date;

public class Appointment {

    private String nic;
    private String patientName;
    private String specialty;
    private boolean urgent;
    private Date appointmentDate;
    private String assignedDoctorId; // Doctor assigned to this appointment
    private String status; // Scheduled, Completed, Canceled, Delayed, Rescheduled

    // Constructor
    public Appointment(String nic, String patientName, String specialty, boolean urgent, Date appointmentDate) {
        this.nic = nic;
        this.patientName = patientName;
        this.specialty = specialty;
        this.urgent = urgent;
        this.appointmentDate = appointmentDate;
        this.assignedDoctorId = null; // Initially no doctor assigned
        this.status = "Scheduled"; // Default status
    }

    // ---------------- Getters and Setters ----------------

    public String getNic() {
        return nic;
    }

    public void setNic(String nic) {
        this.nic = nic;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public boolean isUrgent() {
        return urgent;
    }

    public void setUrgent(boolean urgent) {
        this.urgent = urgent;
    }

    public Date getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(Date appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getAssignedDoctorId() {
        return assignedDoctorId;
    }

    public void setAssignedDoctorId(String assignedDoctorId) {
        this.assignedDoctorId = assignedDoctorId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}