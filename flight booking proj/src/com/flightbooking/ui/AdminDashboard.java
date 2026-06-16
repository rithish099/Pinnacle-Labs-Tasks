package com.flightbooking.ui;

import com.flightbooking.dao.BookingDAO;
import com.flightbooking.dao.FlightDAO;
import com.flightbooking.model.Booking;
import com.flightbooking.model.Flight;
import com.flightbooking.model.User;
import com.flightbooking.ui.components.CustomCharts;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class AdminDashboard extends JPanel {
    private MainFrame parent;
    private User currentUser;
    private FlightDAO flightDAO;
    private BookingDAO bookingDAO;

    private CardLayout contentCardLayout;
    private JPanel contentPanel;

    // Table Models
    private DefaultTableModel flightTableModel;
    private DefaultTableModel bookingTableModel;

    // Charts references
    private CustomCharts.RevenueAreaChart revenueChart;
    private CustomCharts.OccupancyBarChart occupancyChart;

    // Metric Labels
    private JLabel lblTotalRevenue;
    private JLabel lblTotalBookings;
    private JLabel lblActiveFlights;

    public AdminDashboard(MainFrame parent, User currentUser) {
        this.parent = parent;
        this.currentUser = currentUser;
        this.flightDAO = new FlightDAO();
        this.bookingDAO = new BookingDAO();

        setLayout(new BorderLayout());

        // 1. Sidebar Navigation (matches passenger styling)
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(17, 24, 39), getWidth(), getHeight(), new Color(31, 41, 55));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setPreferredSize(new Dimension(220, getHeight()));
        sidebar.setLayout(new GridBagLayout());
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 30, 0);

        JLabel lblAppName = new JLabel("✈️ SkyStream Admin");
        lblAppName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblAppName.setForeground(Color.WHITE);
        lblAppName.setHorizontalAlignment(SwingConstants.CENTER);
        sidebar.add(lblAppName, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 40, 0);
        JLabel lblWelcome = new JLabel("<html>Welcome,<br><b>" + currentUser.getFullName() + "</b></html>");
        lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblWelcome.setForeground(new Color(209, 213, 219));
        lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);
        sidebar.add(lblWelcome, gbc);

        // Sidebar Actions
        gbc.insets = new Insets(0, 0, 12, 0);

        gbc.gridy = 2;
        JButton btnAnalytics = createSidebarButton("📊  Dashboard Stats");
        sidebar.add(btnAnalytics, gbc);

        gbc.gridy = 3;
        JButton btnFlights = createSidebarButton("📅  Manage Flights");
        sidebar.add(btnFlights, gbc);

        gbc.gridy = 4;
        JButton btnBookings = createSidebarButton("🎟️  Manage Bookings");
        sidebar.add(btnBookings, gbc);

        // Spacer
        gbc.gridy = 5;
        gbc.weighty = 1.0;
        sidebar.add(Box.createGlue(), gbc);

        // Footer Actions
        gbc.weighty = 0.0;
        gbc.insets = new Insets(10, 0, 0, 0);

        gbc.gridy = 6;
        JButton btnTheme = createSidebarButton(parent.isDarkMode() ? "☀️ Light Theme" : "🌙 Dark Theme");
        btnTheme.addActionListener(e -> {
            parent.toggleTheme();
            btnTheme.setText(parent.isDarkMode() ? "☀️ Light Theme" : "🌙 Dark Theme");
        });
        sidebar.add(btnTheme, gbc);

        gbc.gridy = 7;
        JButton btnLogout = createSidebarButton("🚪  Logout");
        btnLogout.addActionListener(e -> parent.showLogin());
        sidebar.add(btnLogout, gbc);

        // 2. Right Content Panel (CardLayout)
        contentCardLayout = new CardLayout();
        contentPanel = new JPanel(contentCardLayout);
        contentPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Create Sub Panels
        createAnalyticsPanel();
        createFlightSchedulePanel();
        createBookingsRegistryPanel();

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Add Listeners
        btnAnalytics.addActionListener(e -> {
            refreshMetricsAndCharts();
            contentCardLayout.show(contentPanel, "ANALYTICS");
        });
        btnFlights.addActionListener(e -> {
            refreshFlightsTable();
            contentCardLayout.show(contentPanel, "FLIGHTS");
        });
        btnBookings.addActionListener(e -> {
            refreshBookingsTable();
            contentCardLayout.show(contentPanel, "BOOKINGS");
        });

        // Show Analytics by default
        refreshMetricsAndCharts();
        contentCardLayout.show(contentPanel, "ANALYTICS");
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(190, 40));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(255, 255, 255, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(0, 15, 0, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(255, 255, 255, 25));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(255, 255, 255, 12));
            }
        });
        return btn;
    }

    // ----------------------------------------------------
    // Sub Panel 1: Analytics Dashboard
    // ----------------------------------------------------
    private void createAnalyticsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));

        // KPI Summary Cards
        JPanel metricsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        metricsPanel.setOpaque(false);

        lblTotalRevenue = createMetricCard(metricsPanel, "💰 TOTAL EARNINGS", "$0.00", new Color(16, 185, 129));
        lblTotalBookings = createMetricCard(metricsPanel, "🎟️ TICKETS CONFIRMED", "0", new Color(59, 130, 246));
        lblActiveFlights = createMetricCard(metricsPanel, "📅 FLIGHT ROUTES", "0", new Color(245, 158, 11));

        panel.add(metricsPanel, BorderLayout.NORTH);

        // Chart panels Container
        JPanel chartsContainer = new JPanel(new GridLayout(1, 2, 15, 0));
        chartsContainer.setOpaque(false);

        // Revenue Chart Wrapper
        JPanel revChartWrapper = new JPanel(new BorderLayout(5, 5));
        revChartWrapper.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor")), "Flight Revenues ($)"));
        revenueChart = new CustomCharts.RevenueAreaChart(new HashMap<>());
        revChartWrapper.add(revenueChart, BorderLayout.CENTER);
        chartsContainer.add(revChartWrapper);

        // Occupancy Chart Wrapper
        JPanel occChartWrapper = new JPanel(new BorderLayout(5, 5));
        occChartWrapper.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor")), "Seat Occupancy Rates (%)"));
        occupancyChart = new CustomCharts.OccupancyBarChart(new HashMap<>());
        occChartWrapper.add(occupancyChart, BorderLayout.CENTER);
        chartsContainer.add(occChartWrapper);

        panel.add(chartsContainer, BorderLayout.CENTER);

        contentPanel.add(panel, "ANALYTICS");
    }

    private JLabel createMetricCard(JPanel container, String title, String val, Color accent) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));
        card.setBackground(UIManager.getColor("TitlePane.background"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTitle.setForeground(accent);
        card.add(lblTitle, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(5, 0, 0, 0);
        JLabel lblValue = new JLabel(val);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 22));
        card.add(lblValue, gbc);

        container.add(card);
        return lblValue;
    }

    private void refreshMetricsAndCharts() {
        List<Flight> flights = flightDAO.getAllFlights();
        List<Booking> bookings = bookingDAO.getAllBookings();

        // 1. Calculate general metrics
        double totalRev = 0;
        int activeBookings = 0;
        for (Booking b : bookings) {
            if ("CONFIRMED".equalsIgnoreCase(b.getStatus())) {
                totalRev += b.getTotalAmount();
                activeBookings++;
            }
        }

        lblTotalRevenue.setText(String.format("$%.2f", totalRev));
        lblTotalBookings.setText(String.valueOf(activeBookings));
        lblActiveFlights.setText(String.valueOf(flights.size()));

        // 2. Fetch data for Revenue Chart (Sum total amount for each flight number)
        Map<String, Double> revenueMap = new LinkedHashMap<>();
        for (Flight f : flights) {
            revenueMap.put(f.getFlightNumber(), 0.0);
        }
        for (Booking b : bookings) {
            if ("CONFIRMED".equalsIgnoreCase(b.getStatus())) {
                String flightNo = b.getFlightNumber();
                revenueMap.put(flightNo, revenueMap.getOrDefault(flightNo, 0.0) + b.getTotalAmount());
            }
        }
        revenueChart.setData(revenueMap);

        // 3. Fetch data for Occupancy Chart (Booked seats / Total seats * 100)
        Map<String, Double> occupancyMap = new LinkedHashMap<>();
        for (Flight f : flights) {
            int booked = f.getTotalSeats() - f.getAvailableSeats();
            double rate = f.getTotalSeats() > 0 ? (booked / (double) f.getTotalSeats() * 100.0) : 0.0;
            occupancyMap.put(f.getFlightNumber(), rate);
        }
        occupancyChart.setData(occupancyMap);
    }

    // ----------------------------------------------------
    // Sub Panel 2: Manage Flights
    // ----------------------------------------------------
    private void createFlightSchedulePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));

        // Header controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setBorder(new EmptyBorder(0, 0, 10, 0));

        JButton btnAddFlight = new JButton("➕ Schedule Flight");
        btnAddFlight.setBackground(new Color(59, 130, 246));
        btnAddFlight.setForeground(Color.WHITE);
        btnAddFlight.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAddFlight.addActionListener(e -> showAddFlightDialog());
        controls.add(btnAddFlight);

        JButton btnDeleteFlight = new JButton("❌ Cancel Route");
        btnDeleteFlight.addActionListener(e -> deleteSelectedFlight());
        controls.add(btnDeleteFlight);

        panel.add(controls, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Flight No", "Airline", "Departure", "Destination", "Departure Time", "Arrival Time", "Price ($)", "Seats Left"};
        flightTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable table = new JTable(flightTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);

        contentPanel.add(panel, "FLIGHTS");
    }

    private void refreshFlightsTable() {
        flightTableModel.setRowCount(0);
        List<Flight> flights = flightDAO.getAllFlights();
        for (Flight f : flights) {
            flightTableModel.addRow(new Object[]{
                    f.getId(),
                    f.getFlightNumber(),
                    f.getAirline(),
                    f.getDepartureAirport(),
                    f.getDestinationAirport(),
                    f.getDepartureTime(),
                    f.getArrivalTime(),
                    String.format("%.2f", f.getPrice()),
                    f.getAvailableSeats() + " / " + f.getTotalSeats()
            });
        }
    }

    private void showAddFlightDialog() {
        JDialog dialog = new JDialog(parent, "Schedule New Flight", true);
        dialog.setSize(400, 460);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.weightx = 1.0;

        JTextField txtNum = new JTextField();
        JTextField txtAir = new JTextField();
        JTextField txtDep = new JTextField();
        JTextField txtDest = new JTextField();
        JTextField txtDepTime = new JTextField(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
        JTextField txtArrTime = new JTextField(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date(System.currentTimeMillis() + 8 * 3600000)));
        JTextField txtPrice = new JTextField("250.00");
        JTextField txtCap = new JTextField("60");

        JTextField[] fields = {txtNum, txtAir, txtDep, txtDest, txtDepTime, txtArrTime, txtPrice, txtCap};
        String[] labels = {"Flight Number:", "Airline Name:", "Departure Airport:", "Destination Airport:", "Departure (YYYY-MM-DD HH:MM):", "Arrival (YYYY-MM-DD HH:MM):", "Base Fare ($):", "Total Seating Capacity:"};

        for (int i = 0; i < fields.length; i++) {
            gbc.gridy = i * 2;
            dialog.add(new JLabel(labels[i]), gbc);
            gbc.gridy = i * 2 + 1;
            fields[i].setPreferredSize(new Dimension(300, 30));
            dialog.add(fields[i], gbc);
        }

        gbc.gridy = fields.length * 2;
        gbc.insets = new Insets(20, 15, 15, 15);
        JButton btnSubmit = new JButton("Create Flight Schedule");
        btnSubmit.setBackground(new Color(16, 185, 129));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSubmit.addActionListener(e -> {
            try {
                String num = txtNum.getText().trim();
                String air = txtAir.getText().trim();
                String dep = txtDep.getText().trim();
                String dest = txtDest.getText().trim();
                String depT = txtDepTime.getText().trim();
                String arrT = txtArrTime.getText().trim();
                double price = Double.parseDouble(txtPrice.getText().trim());
                int cap = Integer.parseInt(txtCap.getText().trim());

                if (num.isEmpty() || air.isEmpty() || dep.isEmpty() || dest.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "⚠️ Please fill in all text fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Flight f = new Flight(0, num, air, dep, dest, depT, arrT, price, cap, cap);
                if (flightDAO.addFlight(f)) {
                    JOptionPane.showMessageDialog(dialog, "🎉 Flight schedule added successfully! Seats initialized.", "Schedule Added", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshFlightsTable();
                } else {
                    JOptionPane.showMessageDialog(dialog, "❌ Flight Number already exists.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "⚠️ Invalid numerical fields. Enter price (e.g. 199.99) and capacity (e.g. 60).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        dialog.add(btnSubmit, gbc);
        dialog.setVisible(true);
    }

    private void deleteSelectedFlight() {
        JTable table = (JTable) ((JScrollPane) getComponent(1)).getViewport().getView(); // Fetch Table reference in panel
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Please select a flight from the table to cancel.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) flightTableModel.getValueAt(row, 0);
        String flightNo = (String) flightTableModel.getValueAt(row, 1);

        int opt = JOptionPane.showConfirmDialog(
                this,
                "⚠️ Are you sure you want to cancel flight route " + flightNo + "?\nThis will remove all scheduled seats. Cancellations are permanent.",
                "Cancel Flight Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (opt == JOptionPane.YES_OPTION) {
            if (flightDAO.deleteFlight(id)) {
                JOptionPane.showMessageDialog(this, "🎉 Flight canceled and removed from registry.", "Flight Removed", JOptionPane.INFORMATION_MESSAGE);
                refreshFlightsTable();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Failed to delete flight.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ----------------------------------------------------
    // Sub Panel 3: Manage Bookings
    // ----------------------------------------------------
    private void createBookingsRegistryPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));

        // Header controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setBorder(new EmptyBorder(0, 0, 10, 0));

        JButton btnCancelBooking = new JButton("❌ Void Reservation");
        btnCancelBooking.addActionListener(e -> cancelSelectedBooking());
        controls.add(btnCancelBooking);

        panel.add(controls, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "User ID", "Passenger Name", "Flight No", "Seat No", "Booking Date", "Amount ($)", "Status"};
        bookingTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable table = new JTable(bookingTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);

        contentPanel.add(panel, "BOOKINGS");
    }

    private void refreshBookingsTable() {
        bookingTableModel.setRowCount(0);
        List<Booking> bookings = bookingDAO.getAllBookings();
        for (Booking b : bookings) {
            bookingTableModel.addRow(new Object[]{
                    b.getId(),
                    b.getUserId(),
                    b.getPassengerName(),
                    b.getFlightNumber(),
                    b.getSeatNumber(),
                    b.getBookingDate(),
                    String.format("%.2f", b.getTotalAmount()),
                    b.getStatus()
            });
        }
    }

    private void cancelSelectedBooking() {
        JTable table = (JTable) ((JScrollPane) getComponent(1)).getViewport().getView(); // Fetch Table
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Please select a booking from the table to void.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int bookingId = (int) bookingTableModel.getValueAt(row, 0);
        String status = (String) bookingTableModel.getValueAt(row, 7);

        if ("CANCELLED".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "⚠️ This booking is already cancelled.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int opt = JOptionPane.showConfirmDialog(
                this,
                "⚠️ Are you sure you want to void Booking ID BK-" + bookingId + "?\nThis will release the passenger's seat and set booking status to CANCELLED.",
                "Void Booking Reservation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (opt == JOptionPane.YES_OPTION) {
            if (bookingDAO.cancelBooking(bookingId)) {
                JOptionPane.showMessageDialog(this, "🎉 Booking cancelled successfully. Seat is now available.", "Booking Voided", JOptionPane.INFORMATION_MESSAGE);
                refreshBookingsTable();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Failed to cancel booking.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
