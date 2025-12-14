package medicareplus.model;

import java.util.Date;

public class Patient {
    private int id;
    private String name;
    private String nic;          // Unique key
    private String contactNumber;
    private String gender;       // "Male" / "Female"
    private Date dob;            // Date of Birth
    private String medicalHistory;

    public Patient(int id, String name, String nic, String contactNumber, String gender, Date dob, String medicalHistory) {
        this.id = id;
        this.name = name;
        this.nic = nic;
        this.contactNumber = contactNumber;
        this.gender = gender;
        this.dob = dob;
        this.medicalHistory = medicalHistory;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getNic() { return nic; }
    public String getContactNumber() { return contactNumber; }
    public String getGender() { return gender; }
    public Date getDob() { return dob; }
    public String getMedicalHistory() { return medicalHistory; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setNic(String nic) { this.nic = nic; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public void setGender(String gender) { this.gender = gender; }
    public void setDob(Date dob) { this.dob = dob; }
    public void setMedicalHistory(String medicalHistory) { this.medicalHistory = medicalHistory; }

    // Calculate age dynamically from DOB
    public int getAge() {
        if (dob == null) return 0;
        long millis = System.currentTimeMillis() - dob.getTime();
        return (int) (millis / 1000 / 60 / 60 / 24 / 365L);
    }
}