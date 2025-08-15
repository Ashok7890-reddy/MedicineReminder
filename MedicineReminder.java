import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class MedicineReminder {
    private String medicineName;
    private LocalTime reminderTime;
    private FoodTiming foodTiming;
    private boolean isActive;
    private boolean isRecurring;
    
    public enum FoodTiming {
        BEFORE_FOOD("Before Food"),
        AFTER_FOOD("After Food");
        
        private final String displayName;
        
        FoodTiming(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    public MedicineReminder(String medicineName, LocalTime reminderTime, FoodTiming foodTiming) {
        this.medicineName = medicineName;
        this.reminderTime = reminderTime;
        this.foodTiming = foodTiming;
        this.isActive = true;
        this.isRecurring = false;
    }
    
    public MedicineReminder(String medicineName, LocalTime reminderTime, FoodTiming foodTiming, boolean isRecurring) {
        this.medicineName = medicineName;
        this.reminderTime = reminderTime;
        this.foodTiming = foodTiming;
        this.isActive = true;
        this.isRecurring = isRecurring;
    }
    
    public String getMedicineName() {
        return medicineName;
    }
    
    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }
    
    public LocalTime getReminderTime() {
        return reminderTime;
    }
    
    public void setReminderTime(LocalTime reminderTime) {
        this.reminderTime = reminderTime;
    }
    
    public FoodTiming getFoodTiming() {
        return foodTiming;
    }
    
    public void setFoodTiming(FoodTiming foodTiming) {
        this.foodTiming = foodTiming;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public boolean isRecurring() {
        return isRecurring;
    }
    
    public void setRecurring(boolean recurring) {
        isRecurring = recurring;
    }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        String recurringText = isRecurring ? " (Daily)" : "";
        return String.format("%s - %s (%s)%s", 
            medicineName, 
            reminderTime.format(formatter), 
            foodTiming.toString(),
            recurringText);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        MedicineReminder that = (MedicineReminder) obj;
        return medicineName.equals(that.medicineName) && 
               reminderTime.equals(that.reminderTime) && 
               foodTiming == that.foodTiming;
    }
    
    @Override
    public int hashCode() {
        return medicineName.hashCode() + reminderTime.hashCode() + foodTiming.hashCode();
    }
}
