import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ModeSelectionDialog extends JDialog {
    public enum AppMode {
        PERSONAL("Personal Mode", "Manage your own medicine reminders"),
        NURSE("Nurse Mode", "Manage reminders for multiple patients");
        
        private final String title;
        private final String description;
        
        AppMode(String title, String description) {
            this.title = title;
            this.description = description;
        }
        
        public String getTitle() {
            return title;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    private AppMode selectedMode;
    private boolean confirmed = false;
    
    public ModeSelectionDialog() {
        super((Frame) null, "Medicine Reminder - Select Mode", true);
        initializeDialog();
    }
    
    private void initializeDialog() {
        setSize(450, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        mainPanel.setBackground(Color.WHITE);
        
        // Title
        JLabel titleLabel = new JLabel("Choose Application Mode", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(51, 102, 153));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Mode selection panel
        JPanel modePanel = new JPanel(new GridLayout(1, 2, 20, 0));
        modePanel.setBackground(Color.WHITE);
        
        // Personal Mode Button
        JPanel personalPanel = createModePanel(
            AppMode.PERSONAL,
            new Color(76, 175, 80),
            "👤"
        );
        
        // Nurse Mode Button
        JPanel nursePanel = createModePanel(
            AppMode.NURSE,
            new Color(33, 150, 243),
            "👩‍⚕️"
        );
        
        modePanel.add(personalPanel);
        modePanel.add(nursePanel);
        
        mainPanel.add(modePanel, BorderLayout.CENTER);
        
        // Instructions
        JLabel instructionLabel = new JLabel(
            "<html><center>Select the mode that best fits your needs.<br>" +
            "You can change this later from the application menu.</center></html>",
            SwingConstants.CENTER
        );
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        instructionLabel.setForeground(Color.GRAY);
        mainPanel.add(instructionLabel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createModePanel(AppMode mode, Color color, String icon) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            new EmptyBorder(20, 15, 20, 15)
        ));
        panel.setBackground(Color.WHITE);
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Icon
        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 36));
        panel.add(iconLabel, BorderLayout.NORTH);
        
        // Title and description
        JPanel textPanel = new JPanel(new BorderLayout(5, 5));
        textPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel(mode.getTitle(), SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(color);
        
        JLabel descLabel = new JLabel(
            "<html><center>" + mode.getDescription() + "</center></html>",
            SwingConstants.CENTER
        );
        descLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        descLabel.setForeground(Color.DARK_GRAY);
        
        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(descLabel, BorderLayout.CENTER);
        
        panel.add(textPanel, BorderLayout.CENTER);
        
        // Add click listener
        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selectMode(mode);
            }
            
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                panel.setBackground(new Color(245, 245, 245));
                textPanel.setBackground(new Color(245, 245, 245));
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                panel.setBackground(Color.WHITE);
                textPanel.setBackground(Color.WHITE);
            }
        });
        
        return panel;
    }
    
    private void selectMode(AppMode mode) {
        selectedMode = mode;
        confirmed = true;
        dispose();
    }
    
    public AppMode getSelectedMode() {
        return selectedMode;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
}
