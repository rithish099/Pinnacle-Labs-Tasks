package com.flightbooking.ui;

import com.flightbooking.dao.FlightDAO;
import com.flightbooking.model.Flight;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class FlightSearchPanel extends JPanel {
    private PassengerDashboard dashboard;
    private FlightDAO flightDAO;

    private JTextField txtDeparture;
    private JTextField txtDestination;
    private JTextField txtDate; // YYYY-MM-DD
    private JComboBox<String> cbAirline;
    private JSlider priceSlider;
    private JLabel lblPriceLimit;

    private JPanel resultsContainer;
    private JScrollPane scrollPane;

    public FlightSearchPanel(PassengerDashboard dashboard) {
        this.dashboard = dashboard;
        this.flightDAO = new FlightDAO();

        setLayout(new BorderLayout(15, 15));

        // 1. Top Search Bar & Filters Panel
        JPanel searchForm = new JPanel(new GridBagLayout());
        searchForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.weightx = 1.0;

        // Origin
        gbc.gridx = 0; gbc.gridy = 0;
        searchForm.add(new JLabel("Departure Airport"), gbc);
        gbc.gridy = 1;
        txtDeparture = new JTextField();
        txtDeparture.putClientProperty("JTextField.placeholderText", "e.g., JFK or New York");
        txtDeparture.setPreferredSize(new Dimension(150, 32));
        searchForm.add(txtDeparture, gbc);

        // Destination
        gbc.gridx = 1; gbc.gridy = 0;
        searchForm.add(new JLabel("Destination Airport"), gbc);
        gbc.gridy = 1;
        txtDestination = new JTextField();
        txtDestination.putClientProperty("JTextField.placeholderText", "e.g., LHR or London");
        txtDestination.setPreferredSize(new Dimension(150, 32));
        searchForm.add(txtDestination, gbc);

        // Departure Date
        gbc.gridx = 2; gbc.gridy = 0;
        searchForm.add(new JLabel("Departure Date"), gbc);
        gbc.gridy = 1;
        txtDate = new JTextField();
        txtDate.putClientProperty("JTextField.placeholderText", "YYYY-MM-DD");
        txtDate.setPreferredSize(new Dimension(120, 32));
        searchForm.add(txtDate, gbc);

        // Airline Combobox
        gbc.gridx = 3; gbc.gridy = 0;
        searchForm.add(new JLabel("Airline"), gbc);
        gbc.gridy = 1;
        cbAirline = new JComboBox<>(new String[]{"All Airlines", "American Airlines", "Delta Air Lines", "United Airlines", "British Airways", "Lufthansa"});
        cbAirline.setPreferredSize(new Dimension(150, 32));
        searchForm.add(cbAirline, gbc);

        // Price Slider
        gbc.gridx = 4; gbc.gridy = 0;
        lblPriceLimit = new JLabel("Max Price: $1000");
        searchForm.add(lblPriceLimit, gbc);
        gbc.gridy = 1;
        priceSlider = new JSlider(100, 1000, 1000);
        priceSlider.setPreferredSize(new Dimension(150, 32));
        priceSlider.addChangeListener(e -> lblPriceLimit.setText("Max Price: $" + priceSlider.getValue()));
        searchForm.add(priceSlider, gbc);

        // Search Button
        gbc.gridx = 5; gbc.gridy = 1;
        gbc.weightx = 0.2;
        JButton btnSearch = new JButton("Search 🔍");
        btnSearch.setBackground(new Color(59, 130, 246));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSearch.setPreferredSize(new Dimension(110, 32));
        btnSearch.addActionListener(e -> performSearch());
        searchForm.add(btnSearch, gbc);

        add(searchForm, BorderLayout.NORTH);

        // 2. Results Container (Scrollable)
        resultsContainer = new JPanel();
        resultsContainer.setLayout(new BoxLayout(resultsContainer, BoxLayout.Y_AXIS));
        resultsContainer.setBorder(new EmptyBorder(5, 5, 5, 5));

        scrollPane = new JScrollPane(resultsContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        // Load all flights initially
        performSearch();
    }

    public void resetSearch() {
        txtDeparture.setText("");
        txtDestination.setText("");
        txtDate.setText("");
        cbAirline.setSelectedIndex(0);
        priceSlider.setValue(1000);
        performSearch();
    }

    private void performSearch() {
        resultsContainer.removeAll();

        String dep = txtDeparture.getText().trim();
        String dest = txtDestination.getText().trim();
        String date = txtDate.getText().trim();
        String airline = cbAirline.getSelectedItem().toString();
        int maxPrice = priceSlider.getValue();

        List<Flight> flights = flightDAO.searchFlights(dep, dest, date);

        int count = 0;
        for (Flight f : flights) {
            // Client-side filtering for Airline and Price
            if (!"All Airlines".equals(airline) && !f.getAirline().equalsIgnoreCase(airline)) {
                continue;
            }
            if (f.getPrice() > maxPrice) {
                continue;
            }

            resultsContainer.add(new FlightCard(f));
            resultsContainer.add(Box.createRigidArea(new Dimension(0, 12))); // Gap between cards
            count++;
        }

        if (count == 0) {
            JPanel noResultPanel = new JPanel(new GridBagLayout());
            JLabel lblNoResult = new JLabel("❌ No flights found matching your criteria.");
            lblNoResult.setFont(new Font("Segoe UI", Font.BOLD, 16));
            lblNoResult.setForeground(UIManager.getColor("Label.disabledForeground"));
            noResultPanel.add(lblNoResult);
            resultsContainer.add(noResultPanel);
        }

        resultsContainer.revalidate();
        resultsContainer.repaint();
    }

    // Custom Flight Card Component
    private class FlightCard extends JPanel {
        public FlightCard(Flight flight) {
            setLayout(new BorderLayout(15, 10));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true),
                    new EmptyBorder(15, 20, 15, 20)
            ));
            setBackground(UIManager.getColor("TitlePane.background"));

            // 1. Left side: Airline Info & Flight Number
            JPanel leftPanel = new JPanel(new GridLayout(2, 1, 2, 2));
            leftPanel.setOpaque(false);
            JLabel lblAirlineName = new JLabel(flight.getAirline());
            lblAirlineName.setFont(new Font("Segoe UI", Font.BOLD, 16));
            JLabel lblFlightNo = new JLabel("Flight " + flight.getFlightNumber());
            lblFlightNo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblFlightNo.setForeground(UIManager.getColor("Label.disabledForeground"));
            leftPanel.add(lblAirlineName);
            leftPanel.add(lblFlightNo);

            // 2. Center side: Route Timeline & Airport Info
            JPanel centerPanel = new JPanel(new GridBagLayout());
            centerPanel.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(0, 10, 0, 10);

            JLabel lblDepTime = new JLabel(flight.getDepartureTime().substring(11)); // Just HH:MM
            lblDepTime.setFont(new Font("Segoe UI", Font.BOLD, 18));
            JLabel lblDepDate = new JLabel(flight.getDepartureTime().substring(0, 10)); // YYYY-MM-DD
            lblDepDate.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblDepDate.setForeground(UIManager.getColor("Label.disabledForeground"));

            JLabel lblRoute = new JLabel(" ──── ✈ ──── ");
            lblRoute.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lblRoute.setForeground(new Color(59, 130, 246));

            JLabel lblArrTime = new JLabel(flight.getArrivalTime().substring(11));
            lblArrTime.setFont(new Font("Segoe UI", Font.BOLD, 18));
            JLabel lblArrDate = new JLabel(flight.getArrivalTime().substring(0, 10));
            lblArrDate.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblArrDate.setForeground(UIManager.getColor("Label.disabledForeground"));

            JLabel lblDepAirport = new JLabel(flight.getDepartureAirport());
            lblDepAirport.setFont(new Font("Segoe UI", Font.BOLD, 12));
            JLabel lblArrAirport = new JLabel(flight.getDestinationAirport());
            lblArrAirport.setFont(new Font("Segoe UI", Font.BOLD, 12));

            // Grid layout positioning
            gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.CENTER;
            centerPanel.add(lblDepTime, gbc);
            gbc.gridy = 1;
            centerPanel.add(lblDepAirport, gbc);
            gbc.gridy = 2;
            centerPanel.add(lblDepDate, gbc);

            gbc.gridx = 1; gbc.gridy = 0; gbc.gridheight = 2;
            centerPanel.add(lblRoute, gbc);
            gbc.gridheight = 1; // Reset

            gbc.gridx = 2; gbc.gridy = 0;
            centerPanel.add(lblArrTime, gbc);
            gbc.gridy = 1;
            centerPanel.add(lblArrAirport, gbc);
            gbc.gridy = 2;
            centerPanel.add(lblArrDate, gbc);

            // 3. Right side: Price & Booking Action
            JPanel rightPanel = new JPanel(new GridBagLayout());
            rightPanel.setOpaque(false);
            GridBagConstraints gbcRight = new GridBagConstraints();
            gbcRight.gridx = 0; gbcRight.gridy = 0;
            gbcRight.anchor = GridBagConstraints.EAST;
            gbcRight.insets = new Insets(0, 0, 4, 0);

            JLabel lblPrice = new JLabel(String.format("$%.2f", flight.getPrice()));
            lblPrice.setFont(new Font("Segoe UI", Font.BOLD, 22));
            lblPrice.setForeground(new Color(16, 185, 129)); // Emerald Green
            rightPanel.add(lblPrice, gbcRight);

            gbcRight.gridy = 1;
            JLabel lblSeatsLeft = new JLabel();
            lblSeatsLeft.setFont(new Font("Segoe UI", Font.BOLD, 11));
            int seatsLeft = flight.getAvailableSeats();
            if (seatsLeft == 0) {
                lblSeatsLeft.setText("❌ Sold Out");
                lblSeatsLeft.setForeground(new Color(239, 68, 68));
            } else if (seatsLeft <= 10) {
                lblSeatsLeft.setText("⚠️ Only " + seatsLeft + " seats left!");
                lblSeatsLeft.setForeground(new Color(245, 158, 11)); // Orange/Amber
            } else {
                lblSeatsLeft.setText("✔ Available (" + seatsLeft + " seats)");
                lblSeatsLeft.setForeground(new Color(16, 185, 129));
            }
            rightPanel.add(lblSeatsLeft, gbcRight);

            gbcRight.gridy = 2;
            gbcRight.insets = new Insets(10, 0, 0, 0);
            JButton btnBook = new JButton(seatsLeft == 0 ? "Unavailable" : "Book Now");
            btnBook.setEnabled(seatsLeft > 0);
            btnBook.setBackground(new Color(59, 130, 246));
            btnBook.setForeground(Color.WHITE);
            btnBook.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btnBook.setPreferredSize(new Dimension(100, 30));
            btnBook.setFocusable(false);
            btnBook.addActionListener(e -> dashboard.showSeatSelection(flight));
            rightPanel.add(btnBook, gbcRight);

            add(leftPanel, BorderLayout.WEST);
            add(centerPanel, BorderLayout.CENTER);
            add(rightPanel, BorderLayout.EAST);
        }
    }
}
