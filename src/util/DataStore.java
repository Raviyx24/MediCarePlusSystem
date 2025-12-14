package medicareplus.util;

import medicareplus.model.Patient;
import medicareplus.model.Doctor;
import medicareplus.model.Appointment;
import java.util.ArrayList;
import java.util.List;

public class DataStore {
    public static List<Patient> patients = new ArrayList<>();
    public static List<Doctor> doctors = new ArrayList<>();
    public static List<Appointment> appointments = new ArrayList<>();
}