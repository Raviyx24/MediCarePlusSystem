package medicareplus.model;

import java.util.List;

public class Doctor {
    private String doctorId;   // Unique
    private String name;
    private String specialty;
    private String contactNumber;
    private String email;
    private List<String> availability;

    public Doctor(String doctorId, String name, String specialty, String contactNumber, String email, List<String> availability) {
        this.doctorId = doctorId;
        this.name = name;
        this.specialty = specialty;
        this.contactNumber = contactNumber;
        this.email = email;
        this.availability = availability;
    }

    // Getters
    public String getDoctorId() { return doctorId; }
    public String getName() { return name; }
    public String getSpecialty() { return specialty; }
    public String getContactNumber() { return contactNumber; }
    public String getEmail() { return email; }
    public List<String> getAvailability() { return availability; }

    // Setters
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }
    public void setName(String name) { this.name = name; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public void setEmail(String email) { this.email = email; }
    public void setAvailability(List<String> availability) { this.availability = availability; }
}