# Medicine Reminder Application

A desktop application built with Java Swing that helps manage medicine schedules with timely reminders. The application now supports two modes: **Personal Mode** for individual use and **Nurse Mode** for healthcare professionals managing multiple patients.

## Features

### Personal Mode
- **Add Medicine Reminders**: Enter medicine name, time, and food timing preference
- **View Upcoming Reminders**: Display all scheduled reminders in an organized list
- **Delete Reminders**: Remove selected reminders from the list
- **Sound Notifications**: Play audio alerts when it's time to take medicine
- **Reset All**: Clear all reminders with one click
- **Real-time Monitoring**: Automatic checking every 30 seconds for due reminders

### Nurse Mode
- **Patient Management**: Add, edit, and delete patient information (name, room number, notes)
- **Patient-Specific Reminders**: Create and manage reminders for individual patients
- **Multi-Patient View**: Switch between patients to view their specific reminders
- **Patient Notifications**: Reminders include patient information for easy identification
- **Bulk Operations**: Reset all reminders for all patients

## How to Run

1. Compile the Java files:
   ```bash
   javac *.java
   ```

2. Run the application:
   ```bash
   java MedicineReminderApp
   ```

## How to Use

### Mode Selection
1. When starting the application, choose between:
   - **Personal Mode**: For individual medicine management
   - **Nurse Mode**: For managing multiple patients

### Personal Mode Usage
1. **Adding a New Reminder**:
   - Click **"Add Reminder"** button
   - Enter medicine name, time (24-hour format), and food timing
   - Click **"Add Reminder"** to save

2. **Managing Reminders**:
   - View all reminders in the main list
   - Select and delete specific reminders
   - Reset all reminders at once

### Nurse Mode Usage
1. **Patient Management**:
   - Click **"Manage Patients"** to add/edit/delete patients
   - Enter patient name, room number, and notes

2. **Adding Patient Reminders**:
   - Select a patient from the dropdown
   - Click **"Add Reminder"** to create patient-specific reminders
   - Reminders are automatically associated with the selected patient

3. **Viewing Patient Reminders**:
   - Use the patient dropdown to switch between patients
   - Each patient's reminders are displayed separately
   - Patient name is shown in brackets for each reminder at once

### Notifications
- The app checks for due reminders every 30 seconds
- When it's time for a medicine, you'll see:
  - A popup dialog with medicine details
  - An audio notification sound
- Completed reminders are marked as "Completed" in the list

## File Structure

- `MedicineReminder.java` - Data model for medicine reminders
- `MedicineReminderApp.java` - Main application window and logic
- `AddReminderDialog.java` - Dialog for adding new reminders
- `Patient.java` - Data model for patient information
- `PatientReminder.java` - Wrapper class for patient-specific reminders
- `ModeSelectionDialog.java` - Dialog for choosing Personal or Nurse mode
- `PatientManagementDialog.java` - Dialog for managing patient information

## Technical Details

- **Framework**: Java Swing (no external dependencies)
- **Data Storage**: In-memory ArrayList (data is lost when app closes)
- **Timer**: Uses Java Timer for reminder checking
- **Sound**: Generates simple beep sounds using Java Sound API

## Requirements

- Java 8 or higher
- No additional libraries required (uses only core Java)

## Notes

- Time format is 24-hour (00:00 to 23:59)
- Reminders are checked every 30 seconds
- Each reminder triggers only once
- Application uses system default look and feel.