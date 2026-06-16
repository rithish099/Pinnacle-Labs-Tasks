package com.flightbooking.ui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.flightbooking.model.User;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainContainer;
    private User currentUser;
    private boolean isDarkMode = true;

    public MainFrame() {
        setTitle("✈️ SkyStream Flight Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null); // Center on screen
        setMinimumSize(new Dimension(800, 600));

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        // Initialize panels
        LoginPanel loginPanel = new LoginPanel(this);
        RegisterPanel registerPanel = new RegisterPanel(this);

        mainContainer.add(loginPanel, "LOGIN");
        mainContainer.add(registerPanel, "REGISTER");

        add(mainContainer);

        // Start at Login Screen
        cardLayout.show(mainContainer, "LOGIN");
    }

    public void showLogin() {
        // Clear containers or reload login
        mainContainer.add(new LoginPanel(this), "LOGIN");
        cardLayout.show(mainContainer, "LOGIN");
    }

    public void showRegister() {
        cardLayout.show(mainContainer, "REGISTER");
    }

    public void showPassengerDashboard(User user) {
        this.currentUser = user;
        PassengerDashboard dashboard = new PassengerDashboard(this, user);
        mainContainer.add(dashboard, "USER_DASHBOARD");
        cardLayout.show(mainContainer, "USER_DASHBOARD");
    }

    public void showAdminDashboard(User user) {
        this.currentUser = user;
        AdminDashboard dashboard = new AdminDashboard(this, user);
        mainContainer.add(dashboard, "ADMIN_DASHBOARD");
        cardLayout.show(mainContainer, "ADMIN_DASHBOARD");
    }

    public void toggleTheme() {
        try {
            if (isDarkMode) {
                UIManager.setLookAndFeel(new FlatLightLaf());
                isDarkMode = false;
            } else {
                UIManager.setLookAndFeel(new FlatDarkLaf());
                isDarkMode = true;
            }
            FlatLaf.updateUI();
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public boolean isDarkMode() {
        return isDarkMode;
    }

    public User getCurrentUser() {
        return currentUser;
    }
}
