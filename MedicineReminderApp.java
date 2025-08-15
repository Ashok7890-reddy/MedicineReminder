import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;

public class MedicineReminderApp extends JFrame {
    private ModeSelectionDialog.AppMode currentMode;
    private List<MedicineReminder> personalReminders;
    private List<Patient> patients;
    private DefaultListModel<Object> listModel; // Changed to Object to support both reminders and patient reminders
    private JList<Object> reminderList;
    private Timer reminderTimer;
    private JComboBox<Patient> patientComboBox;
    private JLabel modeLabel;
    private JButton patientManagementButton;
    
    public MedicineReminderApp() {
        // Show mode selection dialog first
        ModeSelectionDialog modeDialog = new ModeSelectionDialog();
        modeDialog.setVisible(true);
        
        if (!modeDialog.isConfirmed()) {
            System.exit(0);
        }
        
        currentMode = modeDialog.getSelectedMode();
        personalReminders = new ArrayList<>();
        patients = new ArrayList<>();
        listModel = new DefaultListModel<>();
        reminderTimer = new Timer(true); // Daemon timer
        
        // Add some default patients for nurse mode
        if (currentMode == ModeSelectionDialog.AppMode.NURSE) {
            patients.add(new Patient("P001", "John Smith", "101", "Regular patient"));
            patients.add(new Patient("P002", "Mary Johnson", "102", "Needs special attention"));
        }
        
        initializeGUI();
        startReminderChecker();
    }
    
    private void initializeGUI() {
        String title = currentMode == ModeSelectionDialog.AppMode.NURSE ? 
            "Medicine Reminder - Nurse Mode" : "Medicine Reminder - Personal Mode";
        setTitle(title);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(currentMode == ModeSelectionDialog.AppMode.NURSE ? 600 : 500, 450);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Header panel with mode indicator and patient selection
        JPanel headerPanel = new JPanel(new BorderLayout(10, 5));
        
        String titleText = currentMode == ModeSelectionDialog.AppMode.NURSE ? 
            "Medicine Reminders - Nurse Mode" : "Medicine Reminders - Personal Mode";
        JLabel titleLabel = new JLabel(titleText, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(51, 102, 153));
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Patient selection for nurse mode
        if (currentMode == ModeSelectionDialog.AppMode.NURSE) {
            JPanel patientPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            patientPanel.add(new JLabel("Patient:"));
            
            patientComboBox = new JComboBox<>();
            patientComboBox.setPreferredSize(new Dimension(200, 25));
            patientComboBox.addActionListener(e -> refreshReminderList());
            updatePatientComboBox();
            patientPanel.add(patientComboBox);
            
            patientManagementButton = new JButton("Manage Patients");
            patientManagementButton.setBackground(new Color(156, 39, 176));
            patientManagementButton.setForeground(Color.WHITE);
            patientManagementButton.setFocusPainted(false);
            patientManagementButton.addActionListener(e -> showPatientManagement());
            patientPanel.add(patientManagementButton);
            
            headerPanel.add(patientPanel, BorderLayout.CENTER);
        }
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        reminderList = new JList<>(listModel);
        reminderList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reminderList.setFont(new Font("Arial", Font.PLAIN, 12));
        reminderList.setCellRenderer(new ReminderListCellRenderer());
        
        JScrollPane scrollPane = new JScrollPane(reminderList);
        scrollPane.setPreferredSize(new Dimension(currentMode == ModeSelectionDialog.AppMode.NURSE ? 550 : 450, 250));
        String borderTitle = currentMode == ModeSelectionDialog.AppMode.NURSE ? 
            "Patient Reminders" : "Upcoming Reminders";
        scrollPane.setBorder(BorderFactory.createTitledBorder(borderTitle));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        
        JButton addButton = new JButton("Add Reminder");
        addButton.setBackground(new Color(76, 175, 80));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> showAddReminderDialog());
        
        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.setBackground(new Color(244, 67, 54));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);
        deleteButton.addActionListener(e -> deleteSelectedReminder());
        
        JButton restartButton = new JButton("Reset All");
        restartButton.setBackground(new Color(255, 152, 0));
        restartButton.setForeground(Color.WHITE);
        restartButton.setFocusPainted(false);
        restartButton.addActionListener(e -> resetAllReminders());
        
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(restartButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void showAddReminderDialog() {
        if (currentMode == ModeSelectionDialog.AppMode.NURSE) {
            Patient selectedPatient = (Patient) patientComboBox.getSelectedItem();
            if (selectedPatient == null) {
                JOptionPane.showMessageDialog(this, "Please select a patient first.", "No Patient Selected", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            AddReminderDialog dialog = new AddReminderDialog(this, selectedPatient, currentMode);
            dialog.setVisible(true);
            
            if (dialog.isConfirmed()) {
                MedicineReminder reminder = dialog.getReminder();
                if (reminder != null) {
                    selectedPatient.addReminder(reminder);
                    refreshReminderList();
                }
            }
        } else {
            AddReminderDialog dialog = new AddReminderDialog(this, null, currentMode);
            dialog.setVisible(true);
            
            if (dialog.isConfirmed()) {
                MedicineReminder reminder = dialog.getReminder();
                if (reminder != null) {
                    addReminder(reminder);
                }
            }
        }
    }
    
    private void addReminder(MedicineReminder reminder) {
        personalReminders.add(reminder);
        personalReminders.sort((r1, r2) -> r1.getReminderTime().compareTo(r2.getReminderTime()));
        refreshReminderList();
    }
    
    private void deleteSelectedReminder() {
        int selectedIndex = reminderList.getSelectedIndex();
        if (selectedIndex != -1) {
            int result = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this reminder?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
            );
            
            if (result == JOptionPane.YES_OPTION) {
                Object selectedItem = listModel.getElementAt(selectedIndex);
                
                if (currentMode == ModeSelectionDialog.AppMode.NURSE) {
                    if (selectedItem instanceof PatientReminder) {
                        PatientReminder patientReminder = (PatientReminder) selectedItem;
                        patientReminder.getPatient().removeReminder(patientReminder.getReminder());
                    }
                } else {
                    if (selectedItem instanceof MedicineReminder) {
                        personalReminders.remove(selectedItem);
                    }
                }
                
                refreshReminderList();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a reminder to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void resetAllReminders() {
        String message = currentMode == ModeSelectionDialog.AppMode.NURSE ?
            "Are you sure you want to reset all reminders for all patients? This will delete all current reminders." :
            "Are you sure you want to reset all reminders? This will delete all current reminders.";
            
        int result = JOptionPane.showConfirmDialog(
            this,
            message,
            "Confirm Reset",
            JOptionPane.YES_NO_OPTION
        );
        
        if (result == JOptionPane.YES_OPTION) {
            if (currentMode == ModeSelectionDialog.AppMode.NURSE) {
                for (Patient patient : patients) {
                    patient.clearReminders();
                }
            } else {
                personalReminders.clear();
            }
            
            refreshReminderList();
            JOptionPane.showMessageDialog(this, "All reminders have been reset.", "Reset Complete", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void refreshReminderList() {
        listModel.clear();
        
        if (currentMode == ModeSelectionDialog.AppMode.NURSE) {
            Patient selectedPatient = (Patient) patientComboBox.getSelectedItem();
            if (selectedPatient != null) {
                for (MedicineReminder reminder : selectedPatient.getReminders()) {
                    listModel.addElement(new PatientReminder(selectedPatient, reminder));
                }
            }
        } else {
            for (MedicineReminder reminder : personalReminders) {
                listModel.addElement(reminder);
            }
        }
    }
    
    private void startReminderChecker() {
        reminderTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                checkForReminders();
            }
        }, 0, 30000); // Check every 30 seconds
    }
    
    private void checkForReminders() {
        LocalTime currentTime = LocalTime.now();
        
        if (currentMode == ModeSelectionDialog.AppMode.NURSE) {
            for (Patient patient : patients) {
                for (MedicineReminder reminder : new ArrayList<>(patient.getReminders())) {
                    if (reminder.isActive()) {
                        LocalTime reminderTime = reminder.getReminderTime();
                        
                        if (Math.abs(currentTime.toSecondOfDay() - reminderTime.toSecondOfDay()) <= 60) {
                            SwingUtilities.invokeLater(() -> {
                                showReminderNotification(reminder, patient);
                                playNotificationSound();
                            });
                            
                            if (!reminder.isRecurring()) {
                                reminder.setActive(false);
                            } else {
                                reminder.setActive(false);
                                
                                Timer reactivationTimer = new Timer();
                                reactivationTimer.schedule(new TimerTask() {
                                    @Override
                                    public void run() {
                                        reminder.setActive(true);
                                        SwingUtilities.invokeLater(() -> refreshReminderList());
                                        reactivationTimer.cancel();
                                    }
                                }, 24 * 60 * 60 * 1000);
                            }
                            
                            SwingUtilities.invokeLater(() -> refreshReminderList());
                        }
                    }
                }
            }
        } else {
            for (MedicineReminder reminder : new ArrayList<>(personalReminders)) {
                if (reminder.isActive()) {
                    LocalTime reminderTime = reminder.getReminderTime();
                    
                    if (Math.abs(currentTime.toSecondOfDay() - reminderTime.toSecondOfDay()) <= 60) {
                        SwingUtilities.invokeLater(() -> {
                            showReminderNotification(reminder, null);
                            playNotificationSound();
                        });
                        
                        if (!reminder.isRecurring()) {
                            reminder.setActive(false);
                        } else {
                            reminder.setActive(false);
                            
                            Timer reactivationTimer = new Timer();
                            reactivationTimer.schedule(new TimerTask() {
                                @Override
                                public void run() {
                                    reminder.setActive(true);
                                    SwingUtilities.invokeLater(() -> refreshReminderList());
                                    reactivationTimer.cancel();
                                }
                            }, 24 * 60 * 60 * 1000);
                        }
                        
                        SwingUtilities.invokeLater(() -> refreshReminderList());
                    }
                }
            }
        }
    }
    
    private void showReminderNotification(MedicineReminder reminder, Patient patient) {
        String recurringText = reminder.isRecurring() ? " (Daily Reminder)" : "";
        String patientInfo = patient != null ? "\nPatient: " + patient.getPatientName() : "";
        String message = String.format(
            "Time to take medicine!%s%s\n\nMedicine: %s\nTime: %s\nTiming: %s",
            recurringText,
            patientInfo,
            reminder.getMedicineName(),
            reminder.getReminderTime().format(DateTimeFormatter.ofPattern("HH:mm")),
            reminder.getFoodTiming().toString()
        );
        
        JOptionPane.showMessageDialog(
            this,
            message,
            "Medicine Reminder",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    private void updatePatientComboBox() {
        if (patientComboBox != null) {
            patientComboBox.removeAllItems();
            for (Patient patient : patients) {
                patientComboBox.addItem(patient);
            }
            if (!patients.isEmpty()) {
                patientComboBox.setSelectedIndex(0);
            }
        }
    }
    
    private void showPatientManagement() {
        PatientManagementDialog dialog = new PatientManagementDialog(this, patients);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            updatePatientComboBox();
            refreshReminderList();
        }
    }
    
    private void playNotificationSound() {
        try {
            byte[] buffer = new byte[8000];
            for (int i = 0; i < buffer.length; i++) {
                buffer[i] = (byte) (Math.sin(i * 2.0 * Math.PI * 800 / 8000) * 127);
            }
            
            AudioFormat format = new AudioFormat(8000, 8, 1, true, false);
            DataLine.Info info = new DataLine.Info(Clip.class, format);
            Clip clip = (Clip) AudioSystem.getLine(info);
            clip.open(format, buffer, 0, buffer.length);
            clip.start();
            
            Timer soundTimer = new Timer();
            soundTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    clip.close();
                    soundTimer.cancel();
                }
            }, 1000);
            
        } catch (Exception e) {
            Toolkit.getDefaultToolkit().beep();
        }
    }
    
    private class ReminderListCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof MedicineReminder) {
                MedicineReminder reminder = (MedicineReminder) value;
                
                if (!reminder.isActive()) {
                    setForeground(isSelected ? Color.WHITE : Color.GRAY);
                    setText(getText() + " (Completed)");
                }
                
                setBorder(new EmptyBorder(5, 10, 5, 10));
            } else if (value instanceof PatientReminder) {
                PatientReminder patientReminder = (PatientReminder) value;
                MedicineReminder reminder = patientReminder.getReminder();
                
                if (!reminder.isActive()) {
                    setForeground(isSelected ? Color.WHITE : Color.GRAY);
                    setText(getText() + " (Completed)");
                }
                
                setBorder(new EmptyBorder(5, 10, 5, 10));
            }
            
            return this;
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MedicineReminderApp().setVisible(true);
        });
    }
}
