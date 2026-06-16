package com.flightbooking.ui;

import com.flightbooking.dao.UserDAO;
import com.flightbooking.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class RegisterPanel extends JPanel {
    private MainFrame parent;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtFullName;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JLabel lblError;
    private UserDAO userDAO;

    public RegisterPanel(MainFrame parent) {
        this.parent = parent;
        this.userDAO = new UserDAO();
        setLayout(new BorderLayout());

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerSize(0);
        splitPane.setResizeWeight(0.45);
        splitPane.setEnabled(false);

        // 1. Left Brand Panel (Reused branding style)
        JPanel brandPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gp = new GradientPaint(0, 0, new Color(30, 60, 114), getWidth(), getHeight(), new Color(42, 82, 152));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(255, 255, 255, 30));
                g2.setStroke(new BasicStroke(2.0f));
                g2.drawArc(-100, getHeight() / 3, getWidth() + 150, getHeight() / 2, 45, 180);
                g2.drawArc(-50, getHeight() / 4, getWidth() + 100, getHeight() / 2, 60, 150);

                g2.dispose();
            }
        };
        brandPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbcBrand = new GridBagConstraints();
        gbcBrand.gridx = 0;
        gbcBrand.gridy = 0;
        gbcBrand.anchor = GridBagConstraints.CENTER;

        JLabel lblLogo = new JLabel("✈️ SkyStream");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblLogo.setForeground(Color.WHITE);
        brandPanel.add(lblLogo, gbcBrand);

        gbcBrand.gridy = 1;
        gbcBrand.insets = new Insets(10, 0, 0, 0);
        JLabel lblSub = new JLabel("Join us to start booking flights");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(new Color(220, 225, 240));
        brandPanel.add(lblSub, gbcBrand);

        // 2. Right Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(30, 50, 30, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 20, 0);

        JLabel lblTitle = new JLabel("Create Account");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        formPanel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.weightx = 0.5;
        gbc.insets = new Insets(0, 0, 10, 5);

        // First Row: Full Name & Username
        gbc.gridy = 1;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Full Name"), gbc);
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 5, 10, 0);
        formPanel.add(new JLabel("Username"), gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 12, 5);
        txtFullName = new JTextField();
        txtFullName.setPreferredSize(new Dimension(145, 36));
        formPanel.add(txtFullName, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 5, 12, 0);
        txtUsername = new JTextField();
        txtUsername.setPreferredSize(new Dimension(145, 36));
        formPanel.add(txtUsername, gbc);

        // Second Row: Email & Phone
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 10, 5);
        formPanel.add(new JLabel("Email Address"), gbc);
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 5, 10, 0);
        formPanel.add(new JLabel("Phone Number"), gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 12, 5);
        txtEmail = new JTextField();
        txtEmail.setPreferredSize(new Dimension(145, 36));
        formPanel.add(txtEmail, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 5, 12, 0);
        txtPhone = new JTextField();
        txtPhone.setPreferredSize(new Dimension(145, 36));
        formPanel.add(txtPhone, gbc);

        // Third Row: Password
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 10, 0);
        formPanel.add(new JLabel("Password (min 6 characters)"), gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 12, 0);
        txtPassword = new JPasswordField();
        txtPassword.setPreferredSize(new Dimension(300, 36));
        formPanel.add(txtPassword, gbc);

        // Error message label
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 10, 0);
        lblError = new JLabel(" ");
        lblError.setForeground(new Color(239, 68, 68));
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        formPanel.add(lblError, gbc);

        // Sign Up Button
        gbc.gridy = 8;
        gbc.insets = new Insets(5, 0, 15, 0);
        JButton btnRegister = new JButton("Register");
        btnRegister.setPreferredSize(new Dimension(300, 40));
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRegister.setBackground(new Color(16, 185, 129)); // Emerald Green
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFocusPainted(false);
        btnRegister.addActionListener(e -> performRegistration());
        formPanel.add(btnRegister, gbc);

        // Back to Login link
        gbc.gridy = 9;
        gbc.insets = new Insets(5, 0, 0, 0);
        JLabel lblBack = new JLabel("Already have an account? Sign in here");
        lblBack.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblBack.setForeground(new Color(59, 130, 246));
        lblBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblBack.setHorizontalAlignment(SwingConstants.CENTER);
        lblBack.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                parent.showLogin();
            }
        });
        formPanel.add(lblBack, gbc);

        splitPane.setLeftComponent(brandPanel);
        splitPane.setRightComponent(formPanel);

        add(splitPane, BorderLayout.CENTER);
    }

    private void performRegistration() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            lblError.setText("⚠️ Please fill in all fields.");
            return;
        }

        if (password.length() < 6) {
            lblError.setText("⚠️ Password must be at least 6 characters.");
            return;
        }

        lblError.setText(" ");

        if (userDAO.isUsernameTaken(username)) {
            lblError.setText("❌ Username is already taken.");
            return;
        }

        User newUser = new User(0, username, password, "USER", fullName, email, phone);
        if (userDAO.registerUser(newUser)) {
            JOptionPane.showMessageDialog(this, "🎉 Account successfully created! Please log in.", "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
            parent.showLogin();
        } else {
            lblError.setText("❌ Registration failed. Try again.");
        }
    }
}
