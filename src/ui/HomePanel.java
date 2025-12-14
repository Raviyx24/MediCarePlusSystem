package medicareplus.ui;

import javax.swing.*;
import java.awt.*;

public class HomePanel extends JPanel {

    public HomePanel(JTabbedPane tabs) {
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Welcome label
        JLabel welcomeLabel = new JLabel("<html><h1>Welcome to MediCare Plus</h1>" +
                "<p>Use the buttons below to quickly navigate to different sections.</p></html>");
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(welcomeLabel, BorderLayout.NORTH);

        // Panel for navigation buttons
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 20, 20));

        JButton patientBtn = createNavButton("Patients");
        JButton doctorBtn = createNavButton("Doctors");
        JButton appointmentBtn = createNavButton("Appointments");
        JButton reportBtn = createNavButton("Reports");
        JButton quitBtn = createNavButton("Quit");

        // Add buttons to panel
        buttonPanel.add(patientBtn);
        buttonPanel.add(doctorBtn);
        buttonPanel.add(appointmentBtn);
        buttonPanel.add(reportBtn);

        add(buttonPanel, BorderLayout.CENTER);

        // Quit button at bottom
        JPanel bottomPanel = new JPanel();
        quitBtn.setBackground(new Color(200,0,0));
        quitBtn.setForeground(Color.WHITE);
        quitBtn.setFont(new Font("Arial", Font.BOLD, 16));
        quitBtn.setPreferredSize(new Dimension(150,50));
        quitBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,"Are you sure you want to quit?","Confirm Quit",JOptionPane.YES_NO_OPTION);
            if(confirm==JOptionPane.YES_OPTION) System.exit(0);
        });
        bottomPanel.add(quitBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        // Button actions to switch tabs
        patientBtn.addActionListener(e -> tabs.setSelectedIndex(1));
        doctorBtn.addActionListener(e -> tabs.setSelectedIndex(2));
        appointmentBtn.addActionListener(e -> tabs.setSelectedIndex(3));
        reportBtn.addActionListener(e -> tabs.setSelectedIndex(4));
    }

    // Helper method to create styled buttons
    private JButton createNavButton(String text){
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 16));
        btn.setBackground(new Color(70,130,180));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(180,100));
        return btn;
    }
}