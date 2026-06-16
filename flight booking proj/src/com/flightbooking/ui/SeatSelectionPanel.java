package com.flightbooking.ui;

import com.flightbooking.dao.SeatDAO;
import com.flightbooking.model.Flight;
import com.flightbooking.model.Seat;
import com.flightbooking.ui.components.SeatButton;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SeatSelectionPanel extends JPanel {
    private PassengerDashboard dashboard;
    private Flight flight;
    private SeatDAO seatDAO;

    private SeatButton selectedSeatButton = null;
    private JLabel lblSelectedSeat;
    private JLabel lblSeatPrice;
    private JLabel lblTotalPrice;
    private JTextField txtPassengerName;
    private JTextField txtPassengerAge;
    private JLabel lblError;

    public SeatSelectionPanel(PassengerDashboard dashboard, Flight flight) {
        this.dashboard = dashboard;
        this.flight = flight;
        this.seatDAO = new SeatDAO();

        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // 1. Top Panel: Flight Summary
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true),
                new EmptyBorder(10, 15, 10, 15)
        ));
        headerPanel.setBackground(UIManager.getColor("TitlePane.background"));

        JLabel lblFlightInfo = new JLabel("✈️ Select Seat for Flight " + flight.getFlightNumber() + " (" + flight.getAirline() + ")");
        lblFlightInfo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JLabel lblRoute = new JLabel(flight.getDepartureAirport() + " ➔ " + flight.getDestinationAirport() + " | " + flight.getDepartureTime());
        lblRoute.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblRoute.setForeground(UIManager.getColor("Label.disabledForeground"));

        headerPanel.add(lblFlightInfo, BorderLayout.WEST);
        headerPanel.add(lblRoute, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Split Layout: Left - Cabin Map (Scrollable), Right - Form Checkout
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerSize(5);
        splitPane.setResizeWeight(0.6);
        splitPane.setEnabled(false);
        splitPane.setBorder(null);

        // 2. Cabin Layout (Left Panel)
        JPanel cabinScrollContainer = new JPanel(new BorderLayout());
        cabinScrollContainer.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor")), "Aircraft Cabin (Aisle in Middle)"
        ));

        JPanel cabinGrid = new JPanel(new GridBagLayout());
        cabinGrid.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Load seats from Database
        List<Seat> seats = seatDAO.getSeatsByFlightId(flight.getId());
        Map<String, Seat> seatMap = new HashMap<>();
        for (Seat s : seats) {
            seatMap.put(s.getSeatNumber(), s);
        }

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);

        // Draw Row Numbers & Seat buttons (10 rows, columns: A, B, C, (Aisle), D, E, F)
        for (int row = 1; row <= 10; row++) {
            gbc.gridy = row;

            // Seat A
            addSeatToGrid(cabinGrid, gbc, 0, row, "A", seatMap);
            // Seat B
            addSeatToGrid(cabinGrid, gbc, 1, row, "B", seatMap);
            // Seat C
            addSeatToGrid(cabinGrid, gbc, 2, row, "C", seatMap);

            // Aisle spacer (Column 3)
            gbc.gridx = 3;
            JLabel lblRowNo = new JLabel(String.valueOf(row), SwingConstants.CENTER);
            lblRowNo.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblRowNo.setPreferredSize(new Dimension(30, 38));
            cabinGrid.add(lblRowNo, gbc);

            // Seat D
            addSeatToGrid(cabinGrid, gbc, 4, row, "D", seatMap);
            // Seat E
            addSeatToGrid(cabinGrid, gbc, 5, row, "E", seatMap);
            // Seat F
            addSeatToGrid(cabinGrid, gbc, 6, row, "F", seatMap);
        }

        // Add legend at the bottom of the cabin
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        legendPanel.add(new LegendItem("Available", SeatButton.class)); // Draws default look
        legendPanel.add(new LegendItem("Selected", Color.ORANGE));
        legendPanel.add(new LegendItem("Occupied", Color.GRAY));

        cabinScrollContainer.add(new JScrollPane(cabinGrid), BorderLayout.CENTER);
        cabinScrollContainer.add(legendPanel, BorderLayout.SOUTH);

        // 3. Checkout Form Panel (Right Panel)
        JPanel checkoutPanel = new JPanel(new GridBagLayout());
        checkoutPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbcForm = new GridBagConstraints();
        gbcForm.fill = GridBagConstraints.HORIZONTAL;
        gbcForm.gridx = 0;
        gbcForm.gridy = 0;
        gbcForm.insets = new Insets(0, 0, 20, 0);

        JLabel lblFormTitle = new JLabel("Booking Details");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        checkoutPanel.add(lblFormTitle, gbcForm);

        // Inputs
        gbcForm.insets = new Insets(0, 0, 12, 0);
        
        gbcForm.gridy = 1;
        checkoutPanel.add(new JLabel("Passenger Full Name"), gbcForm);
        gbcForm.gridy = 2;
        txtPassengerName = new JTextField(dashboard.getCurrentUser().getFullName());
        txtPassengerName.setPreferredSize(new Dimension(220, 36));
        checkoutPanel.add(txtPassengerName, gbcForm);

        gbcForm.gridy = 3;
        checkoutPanel.add(new JLabel("Passenger Age"), gbcForm);
        gbcForm.gridy = 4;
        txtPassengerAge = new JTextField();
        txtPassengerAge.setPreferredSize(new Dimension(220, 36));
        checkoutPanel.add(txtPassengerAge, gbcForm);

        // Selection Details
        gbcForm.gridy = 5;
        gbcForm.insets = new Insets(10, 0, 5, 0);
        lblSelectedSeat = new JLabel("Selected Seat: None");
        lblSelectedSeat.setFont(new Font("Segoe UI", Font.BOLD, 13));
        checkoutPanel.add(lblSelectedSeat, gbcForm);

        gbcForm.gridy = 6;
        lblSeatPrice = new JLabel(String.format("Base Price: $%.2f", flight.getPrice()));
        lblSeatPrice.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        checkoutPanel.add(lblSeatPrice, gbcForm);

        gbcForm.gridy = 7;
        lblTotalPrice = new JLabel(String.format("Total Amount: $%.2f", flight.getPrice()));
        lblTotalPrice.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalPrice.setForeground(new Color(16, 185, 129));
        checkoutPanel.add(lblTotalPrice, gbcForm);

        // Error message
        gbcForm.gridy = 8;
        lblError = new JLabel(" ");
        lblError.setForeground(new Color(239, 68, 68));
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        checkoutPanel.add(lblError, gbcForm);

        // Action Buttons
        gbcForm.gridy = 9;
        gbcForm.insets = new Insets(15, 0, 10, 0);
        JButton btnPay = new JButton("Proceed to Payment");
        btnPay.setBackground(new Color(16, 185, 129));
        btnPay.setForeground(Color.WHITE);
        btnPay.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnPay.setPreferredSize(new Dimension(220, 40));
        btnPay.setFocusable(false);
        btnPay.addActionListener(e -> proceedToCheckout());
        checkoutPanel.add(btnPay, gbcForm);

        gbcForm.gridy = 10;
        gbcForm.insets = new Insets(0, 0, 0, 0);
        JButton btnBack = new JButton("Cancel & Go Back");
        btnBack.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnBack.setPreferredSize(new Dimension(220, 36));
        btnBack.setFocusable(false);
        btnBack.addActionListener(e -> dashboard.showPage("SEARCH"));
        checkoutPanel.add(btnBack, gbcForm);

        splitPane.setLeftComponent(cabinScrollContainer);
        splitPane.setRightComponent(checkoutPanel);

        add(splitPane, BorderLayout.CENTER);
    }

    private void addSeatToGrid(JPanel panel, GridBagConstraints gbc, int col, int row, String letter, Map<String, Seat> seatMap) {
        gbc.gridx = col;
        String seatNo = row + letter;
        Seat seatObj = seatMap.get(seatNo);

        if (seatObj == null) {
            // Seat doesn't exist in DB - create mock one
            seatObj = new Seat(0, flight.getId(), seatNo, "AVAILABLE", null, 0, null);
        }

        SeatButton seatButton = new SeatButton(seatObj);
        seatButton.addActionListener(e -> {
            if (selectedSeatButton != null) {
                selectedSeatButton.setSelectedSeat(false);
            }
            selectedSeatButton = seatButton;
            selectedSeatButton.setSelectedSeat(true);

            // Calculate extra fees (realistic feature: window seats A/F have a $15 extra fee)
            double fee = (letter.equals("A") || letter.equals("F")) ? 15.0 : 0.0;
            double total = flight.getPrice() + fee;

            lblSelectedSeat.setText("Selected Seat: " + seatNo + (fee > 0 ? " (Window +$15)" : ""));
            lblTotalPrice.setText(String.format("Total Amount: $%.2f", total));
            lblError.setText(" ");
        });

        panel.add(seatButton, gbc);
    }

    private void proceedToCheckout() {
        String passName = txtPassengerName.getText().trim();
        String ageStr = txtPassengerAge.getText().trim();

        if (selectedSeatButton == null) {
            lblError.setText("⚠️ Please select a seat on the cabin map.");
            return;
        }

        if (passName.isEmpty() || ageStr.isEmpty()) {
            lblError.setText("⚠️ Please enter passenger details.");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age <= 0 || age > 120) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            lblError.setText("⚠️ Please enter a valid passenger age.");
            return;
        }

        lblError.setText(" ");
        String seatNo = selectedSeatButton.getSeat().getSeatNumber();
        dashboard.showPayment(flight, seatNo, passName, age);
    }

    // Dynamic legend items
    private static class LegendItem extends JPanel {
        public LegendItem(String label, Color color) {
            setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
            setOpaque(false);
            JPanel indicator = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(color);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                    g2.dispose();
                }
            };
            indicator.setPreferredSize(new Dimension(15, 15));
            add(indicator);
            JLabel lbl = new JLabel(label);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            add(lbl);
        }

        public LegendItem(String label, Class<?> type) {
            setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
            setOpaque(false);
            JPanel indicator = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(59, 130, 246, 25));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                    g2.setColor(new Color(59, 130, 246));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 4, 4);
                    g2.dispose();
                }
            };
            indicator.setPreferredSize(new Dimension(15, 15));
            add(indicator);
            JLabel lbl = new JLabel(label);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            add(lbl);
        }
    }
}
