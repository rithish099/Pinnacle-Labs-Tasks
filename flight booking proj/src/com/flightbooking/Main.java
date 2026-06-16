package com.flightbooking;

import com.formdev.flatlaf.FlatDarkLaf;
import com.flightbooking.database.DatabaseHelper;
import com.flightbooking.ui.MainFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Initialize Look & Feel (FlatLaf Dark)
        try {
            FlatDarkLaf.setup();
        } catch (Exception e) {
            System.err.println("Could not initialize FlatLaf Look & Feel. Falling back to system default.");
        }

        // Setup local database & tables
        DatabaseHelper.initializeDatabase();

        // Launch UI
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });
    }
}
