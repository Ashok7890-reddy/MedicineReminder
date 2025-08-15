import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalTime;
import javax.swing.*;
import javax.swing.border.EmptyBorder;


public class AddReminderDialog extends JDialog {
    private JTextField medicineNameField;
    private JSpinner hourSpinner;
    private JSpinner minuteSpinner;
    private JComboBox<MedicineReminder.FoodTiming> foodTimingCombo;
    private JCheckBox recurringCheckBox;
    private boolean confirmed = false;
    private MedicineReminder reminder;
    private Patient selectedPatient;
    private ModeSelectionDialog.AppMode currentMode;
    
    public AddReminderDialog(Frame parent) {
        super(parent, "Add Medicine Reminder", true);
        this.selectedPatient = null;
        this.currentMode = ModeSelectionDialog.AppMode.PERSONAL;
        initializeDialog();
    }
    
    public AddReminderDialog(Frame parent, Patient patient, ModeSelectionDialog.AppMode mode) {
        super(parent, "Add Medicine Reminder", true);
        this.selectedPatient = patient;
        this.currentMode = mode;
        initializeDialog();
    }
    
    private void initializeDialog() {
        setSize(400, 300);
        setLocationRelativeTo(getParent());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        String titleText = currentMode == ModeSelectionDialog.AppMode.NURSE && selectedPatient != null ?
            "Add Reminder for " + selectedPatient.getPatientName() :
            "Add New Medicine Reminder";
        JLabel titleLabel = new JLabel(titleText, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(51, 102, 153));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Medicine Name:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        medicineNameField = new JTextField(20);
        medicineNameField.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(medicineNameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Reminder Time:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        JPanel timePanel = createTimePanel();
        formPanel.add(timePanel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Food Timing:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        foodTimingCombo = new JComboBox<>(MedicineReminder.FoodTiming.values());
        foodTimingCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(foodTimingCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        recurringCheckBox = new JCheckBox("Repeat Daily");
        recurringCheckBox.setFont(new Font("Arial", Font.PLAIN, 12));
        recurringCheckBox.setToolTipText("Check this to make the reminder repeat every day at the same time");
        formPanel.add(recurringCheckBox, gbc);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        
        JButton addButton = new JButton("Add Reminder");
        addButton.setBackground(new Color(76, 175, 80));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setPreferredSize(new Dimension(120, 35));
        addButton.addActionListener(new AddButtonListener());
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(new Color(158, 158, 158));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
        cancelButton.setPreferredSize(new Dimension(120, 35));
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        SwingUtilities.invokeLater(() -> medicineNameField.requestFocus());
    }
    
    private JPanel createTimePanel() {
        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        
        hourSpinner = new JSpinner(new SpinnerNumberModel(12, 0, 23, 1));
        hourSpinner.setPreferredSize(new Dimension(60, 25));
        JSpinner.NumberEditor hourEditor = new JSpinner.NumberEditor(hourSpinner, "00");
        hourSpinner.setEditor(hourEditor);
        
        minuteSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
        minuteSpinner.setPreferredSize(new Dimension(60, 25));
        JSpinner.NumberEditor minuteEditor = new JSpinner.NumberEditor(minuteSpinner, "00");
        minuteSpinner.setEditor(minuteEditor);
        
        timePanel.add(hourSpinner);
        timePanel.add(new JLabel(":"));
        timePanel.add(minuteSpinner);
        timePanel.add(new JLabel("(24-hour format)"));
        
        return timePanel;
    }
    
    private class AddButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (validateInput()) {
                createReminder();
                confirmed = true;
                dispose();
            }
        }
    }
    
    private boolean validateInput() {
        String medicineName = medicineNameField.getText().trim();
        if (medicineName.isEmpty()) {
            showError("Please enter a medicine name.");
            medicineNameField.requestFocus();
            return false;
        }
        
        int hour = (Integer) hourSpinner.getValue();
        int minute = (Integer) minuteSpinner.getValue();
        
        if (hour < 0 || hour > 23) {
            showError("Hour must be between 0 and 23.");
            hourSpinner.requestFocus();
            return false;
        }
        
        if (minute < 0 || minute > 59) {
            showError("Minute must be between 0 and 59.");
            minuteSpinner.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void createReminder() {
        String medicineName = medicineNameField.getText().trim();
        int hour = (Integer) hourSpinner.getValue();
        int minute = (Integer) minuteSpinner.getValue();
        LocalTime reminderTime = LocalTime.of(hour, minute);
        MedicineReminder.FoodTiming foodTiming = (MedicineReminder.FoodTiming) foodTimingCombo.getSelectedItem();
        boolean isRecurring = recurringCheckBox.isSelected();
        
        reminder = new MedicineReminder(medicineName, reminderTime, foodTiming, isRecurring);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "Input Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public MedicineReminder getReminder() {
        return reminder;
    }
}
