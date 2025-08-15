import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class PatientManagementDialog extends JDialog {
    private List<Patient> patients;
    private DefaultListModel<Patient> listModel;
    private JList<Patient> patientList;
    private JTextField nameField;
    private JTextField roomField;
    private JTextArea notesArea;
    private boolean confirmed = false;
    
    public PatientManagementDialog(Frame parent, List<Patient> patients) {
        super(parent, "Manage Patients", true);
        this.patients = patients;
        this.listModel = new DefaultListModel<>();
        initializeDialog();
        loadPatients();
    }
    
    private void initializeDialog() {
        setSize(600, 450);
        setLocationRelativeTo(getParent());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Title
        JLabel titleLabel = new JLabel("Patient Management", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(51, 102, 153));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Split panel
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(250);
        
        // Left panel - Patient list
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Patients"));
        
        patientList = new JList<>(listModel);
        patientList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        patientList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedPatient();
            }
        });
        
        JScrollPane listScrollPane = new JScrollPane(patientList);
        listScrollPane.setPreferredSize(new Dimension(240, 200));
        leftPanel.add(listScrollPane, BorderLayout.CENTER);
        
        JPanel listButtonPanel = new JPanel(new FlowLayout());
        JButton deletePatientButton = new JButton("Delete");
        deletePatientButton.setBackground(new Color(244, 67, 54));
        deletePatientButton.setForeground(Color.WHITE);
        deletePatientButton.setFocusPainted(false);
        deletePatientButton.addActionListener(e -> deleteSelectedPatient());
        listButtonPanel.add(deletePatientButton);
        
        leftPanel.add(listButtonPanel, BorderLayout.SOUTH);
        splitPane.setLeftComponent(leftPanel);
        
        // Right panel - Patient details
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Patient Details"));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Patient Name
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Patient Name:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);
        
        // Room Number
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Room Number:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        roomField = new JTextField(20);
        formPanel.add(roomField, gbc);
        
        // Notes
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Notes:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        notesArea = new JTextArea(5, 20);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        JScrollPane notesScrollPane = new JScrollPane(notesArea);
        formPanel.add(notesScrollPane, gbc);
        
        rightPanel.add(formPanel, BorderLayout.CENTER);
        
        // Form buttons
        JPanel formButtonPanel = new JPanel(new FlowLayout());
        
        JButton addButton = new JButton("Add Patient");
        addButton.setBackground(new Color(76, 175, 80));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> addPatient());
        
        JButton updateButton = new JButton("Update Patient");
        updateButton.setBackground(new Color(33, 150, 243));
        updateButton.setForeground(Color.WHITE);
        updateButton.setFocusPainted(false);
        updateButton.addActionListener(e -> updatePatient());
        
        JButton clearButton = new JButton("Clear");
        clearButton.setBackground(new Color(158, 158, 158));
        clearButton.setForeground(Color.WHITE);
        clearButton.setFocusPainted(false);
        clearButton.addActionListener(e -> clearForm());
        
        formButtonPanel.add(addButton);
        formButtonPanel.add(updateButton);
        formButtonPanel.add(clearButton);
        
        rightPanel.add(formButtonPanel, BorderLayout.SOUTH);
        splitPane.setRightComponent(rightPanel);
        
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        // Bottom buttons
        JPanel bottomButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        
        JButton closeButton = new JButton("Close");
        closeButton.setBackground(new Color(96, 125, 139));
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);
        closeButton.setPreferredSize(new Dimension(100, 35));
        closeButton.addActionListener(e -> {
            confirmed = true;
            dispose();
        });
        
        bottomButtonPanel.add(closeButton);
        mainPanel.add(bottomButtonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadPatients() {
        listModel.clear();
        for (Patient patient : patients) {
            listModel.addElement(patient);
        }
    }
    
    private void loadSelectedPatient() {
        Patient selected = patientList.getSelectedValue();
        if (selected != null) {
            nameField.setText(selected.getPatientName());
            roomField.setText(selected.getRoomNumber());
            notesArea.setText(selected.getNotes());
        }
    }
    
    private void addPatient() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a patient name.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Check for duplicate names
        for (Patient patient : patients) {
            if (patient.getPatientName().equalsIgnoreCase(name)) {
                JOptionPane.showMessageDialog(this, "A patient with this name already exists.", "Duplicate Patient", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        String patientId = "P" + String.format("%03d", patients.size() + 1);
        Patient newPatient = new Patient(patientId, name, roomField.getText().trim(), notesArea.getText().trim());
        
        patients.add(newPatient);
        listModel.addElement(newPatient);
        clearForm();
        
        JOptionPane.showMessageDialog(this, "Patient added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void updatePatient() {
        Patient selected = patientList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a patient to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a patient name.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        selected.setPatientName(name);
        selected.setRoomNumber(roomField.getText().trim());
        selected.setNotes(notesArea.getText().trim());
        
        // Refresh the list display
        int selectedIndex = patientList.getSelectedIndex();
        listModel.setElementAt(selected, selectedIndex);
        
        JOptionPane.showMessageDialog(this, "Patient updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void deleteSelectedPatient() {
        Patient selected = patientList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a patient to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete patient '" + selected.getPatientName() + "'?\nThis will also delete all their reminders.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );
        
        if (result == JOptionPane.YES_OPTION) {
            patients.remove(selected);
            listModel.removeElement(selected);
            clearForm();
            JOptionPane.showMessageDialog(this, "Patient deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void clearForm() {
        nameField.setText("");
        roomField.setText("");
        notesArea.setText("");
        patientList.clearSelection();
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
}
