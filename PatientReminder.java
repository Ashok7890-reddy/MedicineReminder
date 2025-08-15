public class PatientReminder {
    private Patient patient;
    private MedicineReminder reminder;
    
    public PatientReminder(Patient patient, MedicineReminder reminder) {
        this.patient = patient;
        this.reminder = reminder;
    }
    
    public Patient getPatient() {
        return patient;
    }
    
    public MedicineReminder getReminder() {
        return reminder;
    }
    
    @Override
    public String toString() {
        return "[" + patient.getPatientName() + "] " + reminder.toString();
    }
}
