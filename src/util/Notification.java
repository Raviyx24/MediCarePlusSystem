package medicareplus.util;

import medicareplus.model.Doctor;
import medicareplus.model.Patient;
import medicareplus.util.DataStore;

public class Notification {

    public static void notifyPatient(String patientNic, String message, boolean urgent){
        // Find patient name by NIC
        Patient p = DataStore.patients.stream()
                .filter(pt -> pt.getNic().equalsIgnoreCase(patientNic))
                .findFirst().orElse(null);

        String name = (p != null) ? p.getName() : patientNic;
        Toast.showToast("Patient: " + name + " → " + message, urgent ? Toast.Type.URGENT : Toast.Type.INFO, 4000);
    }

    public static void notifyDoctor(String doctorId, String message, boolean urgent){
        // Find doctor name by ID
        Doctor d = DataStore.doctors.stream()
                .filter(doc -> doc.getDoctorId().equalsIgnoreCase(doctorId))
                .findFirst().orElse(null);

        String name = (d != null) ? "Dr. " + d.getName() : "Dr. " + doctorId;
        Toast.showToast(name + " → " + message, urgent ? Toast.Type.URGENT : Toast.Type.INFO, 4000);
    }
}