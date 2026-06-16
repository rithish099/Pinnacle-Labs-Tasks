package com.flightbooking.ui;

import com.flightbooking.dao.BookingDAO;
import com.flightbooking.dao.PaymentDAO;
import com.flightbooking.model.Flight;
import com.flightbooking.model.Payment;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

public class PaymentPanel extends JPanel {
    private PassengerDashboard dashboard;
    private Flight flight;
    private String seatNumber;
    private String passengerName;
    private int passengerAge;
    private double totalAmount;

    private JTextField txtCardName;
    private JTextField txtCardNumber;
    private JTextField txtExpiry;
    private JPasswordField txtCvv;
    private JComboBox<String> cbMethod;
    private JLabel lblError;
    private JButton btnPay;
    private JProgressBar progressBar;
    private Timer paymentTimer;

    public PaymentPanel(PassengerDashboard dashboard, Flight flight, String seatNumber, String passengerName, int passengerAge) {
        this.dashboard = dashboard;
        this.flight = flight;
        this.seatNumber = seatNumber;
        this.passengerName = passengerName;
        this.passengerAge = passengerAge;

        // Calculate extra fee for Window seats (A or F)
        double extraFee = (seatNumber.endsWith("A") || seatNumber.endsWith("F")) ? 15.0 : 0.0;
        this.totalAmount = flight.getPrice() + extraFee;

        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // Top Panel: Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true),
                new EmptyBorder(10, 15, 10, 15)
        ));
        headerPanel.setBackground(UIManager.getColor("TitlePane.background"));
        JLabel lblTitle = new JLabel("💳 Safe & Secure Payment");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerPanel.add(lblTitle, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // Split Panel: Left (Payment Form), Right (Booking Summary)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerSize(5);
        splitPane.setResizeWeight(0.55);
        splitPane.setEnabled(false);
        splitPane.setBorder(null);

        // 1. Payment Form (Left Panel)
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 15, 0);

        JLabel lblPaymentDetails = new JLabel("Payment Information");
        lblPaymentDetails.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formPanel.add(lblPaymentDetails, gbc);

        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 10, 0);

        // Cardholder Name
        gbc.gridy = 1;
        formPanel.add(new JLabel("Cardholder Name"), gbc);
        gbc.gridy = 2;
        txtCardName = new JTextField(passengerName);
        txtCardName.setPreferredSize(new Dimension(300, 36));
        formPanel.add(txtCardName, gbc);

        // Card Number
        gbc.gridy = 3;
        formPanel.add(new JLabel("Card Number (16 Digits)"), gbc);
        gbc.gridy = 4;
        txtCardNumber = new JTextField();
        txtCardNumber.setPreferredSize(new Dimension(300, 36));
        txtCardNumber.putClientProperty("JTextField.placeholderText", "4111 2222 3333 4444");
        formPanel.add(txtCardNumber, gbc);

        gbc.gridwidth = 1;
        gbc.weightx = 0.5;

        // Expiry Date
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 10, 5);
        formPanel.add(new JLabel("Expiry Date"), gbc);
        gbc.gridy = 6;
        txtExpiry = new JTextField();
        txtExpiry.setPreferredSize(new Dimension(145, 36));
        txtExpiry.putClientProperty("JTextField.placeholderText", "MM/YY");
        formPanel.add(txtExpiry, gbc);

        // CVV
        gbc.gridy = 5;
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 5, 10, 0);
        formPanel.add(new JLabel("CVV"), gbc);
        gbc.gridy = 6;
        txtCvv = new JPasswordField();
        txtCvv.setPreferredSize(new Dimension(145, 36));
        txtCvv.putClientProperty("JTextField.placeholderText", "•••");
        formPanel.add(txtCvv, gbc);

        // Payment Method
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 10, 0);
        formPanel.add(new JLabel("Payment Method"), gbc);
        gbc.gridy = 8;
        cbMethod = new JComboBox<>(new String[]{"Credit Card", "Debit Card"});
        cbMethod.setPreferredSize(new Dimension(300, 36));
        formPanel.add(cbMethod, gbc);

        // Progress Bar
        gbc.gridy = 9;
        gbc.insets = new Insets(10, 0, 5, 0);
        progressBar = new JProgressBar(0, 100);
        progressBar.setVisible(false);
        progressBar.setStringPainted(true);
        formPanel.add(progressBar, gbc);

        // Error message
        gbc.gridy = 10;
        gbc.insets = new Insets(0, 0, 5, 0);
        lblError = new JLabel(" ");
        lblError.setForeground(new Color(239, 68, 68));
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        formPanel.add(lblError, gbc);

        // Buttons
        gbc.gridy = 11;
        gbc.insets = new Insets(10, 0, 10, 0);
        btnPay = new JButton(String.format("Authorize Payment ($%.2f)", totalAmount));
        btnPay.setBackground(new Color(16, 185, 129));
        btnPay.setForeground(Color.WHITE);
        btnPay.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPay.setPreferredSize(new Dimension(300, 42));
        btnPay.setFocusable(false);
        btnPay.addActionListener(e -> startPaymentProcess());
        formPanel.add(btnPay, gbc);

        gbc.gridy = 12;
        gbc.insets = new Insets(0, 0, 0, 0);
        JButton btnCancel = new JButton("Go Back");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCancel.setPreferredSize(new Dimension(300, 34));
        btnCancel.setFocusable(false);
        btnCancel.addActionListener(e -> dashboard.showSeatSelection(flight));
        formPanel.add(btnCancel, gbc);

        // 2. Summary Panel (Right Panel)
        JPanel summaryPanel = new JPanel(new GridBagLayout());
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbcSum = new GridBagConstraints();
        gbcSum.fill = GridBagConstraints.HORIZONTAL;
        gbcSum.gridx = 0;
        gbcSum.gridy = 0;
        gbcSum.weightx = 1.0;
        gbcSum.insets = new Insets(0, 0, 20, 0);

        JLabel lblSumTitle = new JLabel("Booking Summary");
        lblSumTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        summaryPanel.add(lblSumTitle, gbcSum);

        String[][] details = {
            {"Flight Number:", flight.getFlightNumber()},
            {"Airline:", flight.getAirline()},
            {"Route:", flight.getDepartureAirport() + " ➔ " + flight.getDestinationAirport()},
            {"Departure:", flight.getDepartureTime()},
            {"Passenger Name:", passengerName},
            {"Passenger Age:", String.valueOf(passengerAge)},
            {"Assigned Seat:", seatNumber},
            {"Base Fare:", String.format("$%.2f", flight.getPrice())},
            {"Seat Selection Fee:", String.format("$%.2f", extraFee)},
            {"Total Cost:", String.format("$%.2f", totalAmount)}
        };

        gbcSum.insets = new Insets(0, 0, 10, 0);
        for (int i = 0; i < details.length; i++) {
            gbcSum.gridy = i + 1;
            JPanel detailRow = new JPanel(new BorderLayout());
            detailRow.setOpaque(false);
            JLabel label = new JLabel(details[i][0]);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            label.setForeground(UIManager.getColor("Label.disabledForeground"));
            JLabel val = new JLabel(details[i][1]);
            
            // Format pricing nicely
            if (i == details.length - 1) {
                val.setFont(new Font("Segoe UI", Font.BOLD, 16));
                val.setForeground(new Color(16, 185, 129));
            } else {
                val.setFont(new Font("Segoe UI", Font.BOLD, 13));
            }
            
            detailRow.add(label, BorderLayout.WEST);
            detailRow.add(val, BorderLayout.EAST);
            summaryPanel.add(detailRow, gbcSum);
        }

        splitPane.setLeftComponent(formPanel);
        splitPane.setRightComponent(summaryPanel);

        add(splitPane, BorderLayout.CENTER);
    }

    private void startPaymentProcess() {
        String cardName = txtCardName.getText().trim();
        String cardNum = txtCardNumber.getText().replace(" ", "").trim();
        String expiry = txtExpiry.getText().trim();
        String cvv = new String(txtCvv.getPassword()).trim();

        if (cardName.isEmpty() || cardNum.isEmpty() || expiry.isEmpty() || cvv.isEmpty()) {
            lblError.setText("⚠️ Please fill in all payment details.");
            return;
        }

        if (cardNum.length() < 15 || cardNum.length() > 16) {
            lblError.setText("⚠️ Invalid card number length (must be 15 or 16 digits).");
            return;
        }

        if (cvv.length() < 3 || cvv.length() > 4) {
            lblError.setText("⚠️ Invalid CVV (must be 3 or 4 digits).");
            return;
        }

        // Hide errors, disable inputs, show progress bar
        lblError.setText(" ");
        setInputFieldsEnabled(false);
        progressBar.setVisible(true);
        progressBar.setValue(0);

        // Swing Timer to animate progress bar
        paymentTimer = new Timer(15, e -> {
            int val = progressBar.getValue();
            if (val >= 100) {
                paymentTimer.stop();
                completePayment();
            } else {
                progressBar.setValue(val + 1);
                if (val == 25) progressBar.setString("Contacting Bank...");
                else if (val == 55) progressBar.setString("Authorizing Details...");
                else if (val == 80) progressBar.setString("Generating E-Ticket...");
            }
        });
        paymentTimer.start();
    }

    private void setInputFieldsEnabled(boolean enabled) {
        txtCardName.setEnabled(enabled);
        txtCardNumber.setEnabled(enabled);
        txtExpiry.setEnabled(enabled);
        txtCvv.setEnabled(enabled);
        cbMethod.setEnabled(enabled);
        btnPay.setEnabled(enabled);
    }

    private void completePayment() {
        BookingDAO bookingDAO = new BookingDAO();
        int userId = dashboard.getCurrentUser().getId();

        // Transaction simulation in DB
        int bookingId = bookingDAO.createBooking(
                userId,
                flight.getId(),
                totalAmount,
                seatNumber,
                passengerName,
                passengerAge
        );

        if (bookingId != -1) {
            // Log Payment details
            PaymentDAO paymentDAO = new PaymentDAO();
            String txnId = "TXN-" + String.format("%08d", new Random().nextInt(100000000));
            Payment p = new Payment(0, bookingId, totalAmount, null, txnId, cbMethod.getSelectedItem().toString(), "SUCCESS");
            paymentDAO.createPayment(p);

            JOptionPane.showMessageDialog(this, "🎉 Payment Successful! Ticket confirmed.", "Payment Authorized", JOptionPane.INFORMATION_MESSAGE);
            dashboard.showTicket(bookingId);
        } else {
            progressBar.setVisible(false);
            setInputFieldsEnabled(true);
            lblError.setText("❌ Transaction failed. Seat may have been taken. Try again.");
        }
    }
}
