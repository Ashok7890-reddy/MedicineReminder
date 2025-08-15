import java.util.ArrayList;
import java.util.List;

public class Patient {
    private String patientId;
    private String patientName;
    private String roomNumber;
    private String notes;
    private List<MedicineReminder> reminders;
    
    public Patient(String patientId, String patientName) {
        this.patientId = patientId;
        this.patientName = patientName;
        this.roomNumber = "";
        this.notes = "";
        this.reminders = new ArrayList<>();
    }
    
    public Patient(String patientId, String patientName, String roomNumber, String notes) {
        this.patientId = patientId;
        this.patientName = patientName;
        this.roomNumber = roomNumber;
        this.notes = notes;
        this.reminders = new ArrayList<>();
    }
    
    // Getters and Setters
    public String getPatientId() {
        return patientId;
    }
    
    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }
    
    public String getPatientName() {
        return patientName;
    }
    
    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }
    
    public String getRoomNumber() {
        return roomNumber;
    }
    
    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public List<MedicineReminder> getReminders() {
        return reminders;
    }
    
    public void setReminders(List<MedicineReminder> reminders) {
        this.reminders = reminders;
    }
    
    // Reminder management methods
    public void addReminder(MedicineReminder reminder) {
        reminders.add(reminder);
    }
    
    public void removeReminder(MedicineReminder reminder) {
        reminders.remove(reminder);
    }
    
    public void clearReminders() {
        reminders.clear();
    }
    
    @Override
    public String toString() {
        String roomInfo = roomNumber.isEmpty() ? "" : " (Room: " + roomNumber + ")";
        return patientName + roomInfo;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Patient patient = (Patient) obj;
        return patientId.equals(patient.patientId);
    }
    
    @Override
    public int hashCode() {
        return patientId.hashCode();
    }
}
