package com.flightbooking.ui;

import com.flightbooking.dao.UserDAO;
import com.flightbooking.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LoginPanel extends JPanel {
    private MainFrame parent;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblError;
    private UserDAO userDAO;

    public LoginPanel(MainFrame parent) {
        this.parent = parent;
        this.userDAO = new UserDAO();
        setLayout(new BorderLayout());

        // Split Pane (Left Brand, Right Form)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerSize(0);
        splitPane.setResizeWeight(0.45);
        splitPane.setEnabled(false);

        // 1. Left Brand Panel (Gradient & App Branding)
        JPanel brandPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Deep modern blue-violet gradient
                GradientPaint gp = new GradientPaint(0, 0, new Color(30, 60, 114), getWidth(), getHeight(), new Color(42, 82, 152));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Draw a few abstract flight path curves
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
        JLabel lblSub = new JLabel("Elevate your flight booking experience");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(new Color(220, 225, 240));
        brandPanel.add(lblSub, gbcBrand);

        // 2. Right Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(40, 50, 40, 50));

        // Form Title
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 30, 0);

        JLabel lblTitle = new JLabel("Sign In");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        formPanel.add(lblTitle, gbc);

        // Theme Toggle Button in top right of the form panel (using insets)
        JButton btnTheme = new JButton(parent.isDarkMode() ? "☀️ Light Mode" : "🌙 Dark Mode");
        btnTheme.setFocusable(false);
        btnTheme.addActionListener(e -> {
            parent.toggleTheme();
            btnTheme.setText(parent.isDarkMode() ? "☀️ Light Mode" : "🌙 Dark Mode");
        });
        
        GridBagConstraints gbcTheme = new GridBagConstraints();
        gbcTheme.gridx = 1;
        gbcTheme.gridy = 0;
        gbcTheme.anchor = GridBagConstraints.EAST;
        gbcTheme.insets = new Insets(0, 0, 30, 0);
        formPanel.add(btnTheme, gbcTheme);

        // Reset gridwidth
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 15, 0);

        // Username
        gbc.gridy = 1;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(lblUser, gbc);

        gbc.gridy = 2;
        txtUsername = new JTextField();
        txtUsername.setPreferredSize(new Dimension(300, 38));
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(txtUsername, gbc);

        // Password
        gbc.gridy = 3;
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(lblPass, gbc);

        gbc.gridy = 4;
        txtPassword = new JPasswordField();
        txtPassword.setPreferredSize(new Dimension(300, 38));
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(txtPassword, gbc);

        // Error message label
        gbc.gridy = 5;
        lblError = new JLabel(" ");
        lblError.setForeground(new Color(239, 68, 68)); // Tailwind red-500
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        formPanel.add(lblError, gbc);

        // Log In Button
        gbc.gridy = 6;
        gbc.insets = new Insets(10, 0, 15, 0);
        JButton btnLogin = new JButton("Login");
        btnLogin.setPreferredSize(new Dimension(300, 42));
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(new Color(59, 130, 246)); // Electric Blue
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.addActionListener(e -> performLogin());
        formPanel.add(btnLogin, gbc);

        // Register link
        gbc.gridy = 7;
        gbc.insets = new Insets(5, 0, 0, 0);
        JLabel lblRegister = new JLabel("Don't have an account? Sign up here");
        lblRegister.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblRegister.setForeground(new Color(59, 130, 246));
        lblRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblRegister.setHorizontalAlignment(SwingConstants.CENTER);
        lblRegister.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                parent.showRegister();
            }
        });
        formPanel.add(lblRegister, gbc);

        splitPane.setLeftComponent(brandPanel);
        splitPane.setRightComponent(formPanel);

        add(splitPane, BorderLayout.CENTER);
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("⚠️ Please fill in all fields.");
            return;
        }

        lblError.setText(" ");
        User user = userDAO.authenticateUser(username, password);
        if (user != null) {
            if (user.isAdmin()) {
                parent.showAdminDashboard(user);
            } else {
                parent.showPassengerDashboard(user);
            }
        } else {
            lblError.setText("❌ Invalid username or password.");
        }
    }
}
