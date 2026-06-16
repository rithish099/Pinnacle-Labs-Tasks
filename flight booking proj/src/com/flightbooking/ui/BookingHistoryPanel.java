package com.flightbooking.ui;

import com.flightbooking.dao.BookingDAO;
import com.flightbooking.model.Booking;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class BookingHistoryPanel extends JPanel {
    private PassengerDashboard dashboard;
    private BookingDAO bookingDAO;

    private JPanel bookingsListContainer;
    private JScrollPane scrollPane;

    public BookingHistoryPanel(PassengerDashboard dashboard) {
        this.dashboard = dashboard;
        this.bookingDAO = new BookingDAO();

        setLayout(new BorderLayout(15, 15));

        // 1. Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(10, 5, 15, 5));
        
        JLabel lblTitle = new JLabel("📜 Your Booking History");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        headerPanel.add(lblTitle, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Refresh 🔄");
        btnRefresh.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnRefresh.addActionListener(e -> refreshHistory());
        headerPanel.add(btnRefresh, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // 2. Bookings Container
        bookingsListContainer = new JPanel();
        bookingsListContainer.setLayout(new BoxLayout(bookingsListContainer, BoxLayout.Y_AXIS));
        bookingsListContainer.setBorder(new EmptyBorder(5, 5, 5, 5));

        scrollPane = new JScrollPane(bookingsListContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void refreshHistory() {
        bookingsListContainer.removeAll();

        int userId = dashboard.getCurrentUser().getId();
        List<Booking> bookings = bookingDAO.getBookingsByUserId(userId);

        if (bookings.isEmpty()) {
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setOpaque(false);
            JLabel lblEmpty = new JLabel("✈️ You have no previous bookings. Start searching for flights to book!");
            lblEmpty.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lblEmpty.setForeground(UIManager.getColor("Label.disabledForeground"));
            emptyPanel.add(lblEmpty);
            bookingsListContainer.add(emptyPanel);
        } else {
            for (Booking b : bookings) {
                bookingsListContainer.add(new BookingHistoryCard(b));
                bookingsListContainer.add(Box.createRigidArea(new Dimension(0, 12)));
            }
        }

        bookingsListContainer.revalidate();
        bookingsListContainer.repaint();
    }

    // Custom UI card for each booking
    private class BookingHistoryCard extends JPanel {
        public BookingHistoryCard(Booking booking) {
            setLayout(new BorderLayout(15, 10));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true),
                    new EmptyBorder(15, 20, 15, 20)
            ));
            setBackground(UIManager.getColor("TitlePane.background"));

            boolean isCancelled = "CANCELLED".equalsIgnoreCase(booking.getStatus());

            // Left side: Flight details & Route
            JPanel leftPanel = new JPanel(new GridBagLayout());
            leftPanel.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.anchor = GridBagConstraints.WEST;
            gbc.insets = new Insets(0, 0, 4, 15);

            // Flight logo & No
            gbc.gridx = 0; gbc.gridy = 0;
            JLabel lblFlight = new JLabel(booking.getAirline() + " (" + booking.getFlightNumber() + ")");
            lblFlight.setFont(new Font("Segoe UI", Font.BOLD, 15));
            leftPanel.add(lblFlight, gbc);

            // Route
            gbc.gridy = 1;
            JLabel lblRoute = new JLabel(booking.getDepartureAirport() + " ➔ " + booking.getDestinationAirport());
            lblRoute.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            leftPanel.add(lblRoute, gbc);

            // Time & Date
            gbc.gridy = 2;
            JLabel lblTime = new JLabel("Departure: " + booking.getDepartureTime());
            lblTime.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblTime.setForeground(UIManager.getColor("Label.disabledForeground"));
            leftPanel.add(lblTime, gbc);

            // Passenger & Seat
            gbc.gridy = 3;
            JLabel lblPassenger = new JLabel("Passenger: " + booking.getPassengerName() + " (Seat " + booking.getSeatNumber() + ")");
            lblPassenger.setFont(new Font("Segoe UI", Font.BOLD, 12));
            leftPanel.add(lblPassenger, gbc);

            // Right side: Price, Status, Actions
            JPanel rightPanel = new JPanel(new GridBagLayout());
            rightPanel.setOpaque(false);
            GridBagConstraints gbcRight = new GridBagConstraints();
            gbcRight.anchor = GridBagConstraints.EAST;
            gbcRight.gridx = 0;
            gbcRight.gridy = 0;
            gbcRight.insets = new Insets(0, 0, 4, 0);

            // Total Amount
            JLabel lblAmount = new JLabel(String.format("$%.2f", booking.getTotalAmount()));
            lblAmount.setFont(new Font("Segoe UI", Font.BOLD, 18));
            lblAmount.setForeground(isCancelled ? UIManager.getColor("Label.disabledForeground") : new Color(16, 185, 129));
            rightPanel.add(lblAmount, gbcRight);

            // Status Tag
            gbcRight.gridy = 1;
            JLabel lblStatus = new JLabel(booking.getStatus());
            lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 11));
            if (isCancelled) {
                lblStatus.setForeground(new Color(239, 68, 68));
            } else {
                lblStatus.setForeground(new Color(16, 185, 129));
            }
            rightPanel.add(lblStatus, gbcRight);

            // Action Buttons
            gbcRight.gridy = 2;
            gbcRight.insets = new Insets(8, 0, 0, 0);
            JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            btnGroup.setOpaque(false);

            if (!isCancelled) {
                JButton btnTicket = new JButton("View E-Ticket");
                btnTicket.setFont(new Font("Segoe UI", Font.BOLD, 11));
                btnTicket.setBackground(new Color(59, 130, 246));
                btnTicket.setForeground(Color.WHITE);
                btnTicket.addActionListener(e -> dashboard.showTicket(booking.getId()));
                btnGroup.add(btnTicket);

                JButton btnCancel = new JButton("Cancel Booking");
                btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                btnCancel.addActionListener(e -> confirmCancellation(booking));
                btnGroup.add(btnCancel);
            } else {
                JLabel lblRefunded = new JLabel("Cancelled (Refunded)");
                lblRefunded.setFont(new Font("Segoe UI", Font.ITALIC, 11));
                lblRefunded.setForeground(UIManager.getColor("Label.disabledForeground"));
                btnGroup.add(lblRefunded);
            }
            rightPanel.add(btnGroup, gbcRight);

            add(leftPanel, BorderLayout.WEST);
            add(rightPanel, BorderLayout.EAST);
        }

        private void confirmCancellation(Booking booking) {
            int opt = JOptionPane.showConfirmDialog(
                    this,
                    "⚠️ Are you sure you want to cancel your booking for flight " + booking.getFlightNumber() + "?\nThis will free up your seat (" + booking.getSeatNumber() + ") and issue a full refund.",
                    "Confirm Booking Cancellation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (opt == JOptionPane.YES_OPTION) {
                if (bookingDAO.cancelBooking(booking.getId())) {
                    JOptionPane.showMessageDialog(this, "🎉 Booking successfully cancelled. Your seat is now released.", "Cancellation Successful", JOptionPane.INFORMATION_MESSAGE);
                    refreshHistory();
                } else {
                    JOptionPane.showMessageDialog(this, "❌ Failed to cancel booking. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}
