package com.flightbooking.ui;

import com.flightbooking.model.Flight;
import com.flightbooking.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PassengerDashboard extends JPanel {
    private MainFrame parent;
    private User currentUser;

    private CardLayout contentCardLayout;
    private JPanel contentPanel;

    private JButton btnSearchNav;
    private JButton btnHistoryNav;

    // Sub-panels
    private FlightSearchPanel searchPanel;
    private BookingHistoryPanel historyPanel;

    public PassengerDashboard(MainFrame parent, User currentUser) {
        this.parent = parent;
        this.currentUser = currentUser;

        setLayout(new BorderLayout());

        // 1. Sidebar Panel (Left side)
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Dark Blue sidebar gradient matching branding
                GradientPaint gp = new GradientPaint(0, 0, new Color(22, 38, 70), getWidth(), getHeight(), new Color(15, 23, 42));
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
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 30, 0);

        // Sidebar Header / User Welcome
        JLabel lblAppName = new JLabel("✈️ SkyStream");
        lblAppName.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblAppName.setForeground(Color.WHITE);
        lblAppName.setHorizontalAlignment(SwingConstants.CENTER);
        sidebar.add(lblAppName, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 40, 0);
        JLabel lblWelcome = new JLabel("<html>Hello, <br><b>" + currentUser.getFullName() + "</b></html>");
        lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblWelcome.setForeground(new Color(200, 210, 230));
        lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);
        sidebar.add(lblWelcome, gbc);

        // Navigation Buttons
        gbc.insets = new Insets(0, 0, 12, 0);

        gbc.gridy = 2;
        btnSearchNav = createSidebarButton("🔍  Search Flights");
        sidebar.add(btnSearchNav, gbc);

        gbc.gridy = 3;
        btnHistoryNav = createSidebarButton("📜  My Bookings");
        sidebar.add(btnHistoryNav, gbc);

        // Spacer to push remaining buttons to bottom
        gbc.gridy = 4;
        gbc.weighty = 1.0;
        sidebar.add(Box.createGlue(), gbc);

        // Bottom Navigation Buttons (Logout & Theme)
        gbc.weighty = 0.0;
        gbc.insets = new Insets(10, 0, 0, 0);

        gbc.gridy = 5;
        JButton btnTheme = createSidebarButton(parent.isDarkMode() ? "☀️ Light Theme" : "🌙 Dark Theme");
        btnTheme.addActionListener(e -> {
            parent.toggleTheme();
            btnTheme.setText(parent.isDarkMode() ? "☀️ Light Theme" : "🌙 Dark Theme");
        });
        sidebar.add(btnTheme, gbc);

        gbc.gridy = 6;
        JButton btnLogout = createSidebarButton("🚪  Logout");
        btnLogout.addActionListener(e -> parent.showLogin());
        sidebar.add(btnLogout, gbc);

        // 2. Content Panel (Right side)
        contentCardLayout = new CardLayout();
        contentPanel = new JPanel(contentCardLayout);
        contentPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Create and register sub-panels
        searchPanel = new FlightSearchPanel(this);
        historyPanel = new BookingHistoryPanel(this);

        contentPanel.add(searchPanel, "SEARCH");
        contentPanel.add(historyPanel, "HISTORY");

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Active State Action Listeners
        btnSearchNav.addActionListener(e -> showPage("SEARCH"));
        btnHistoryNav.addActionListener(e -> showPage("HISTORY"));

        // Default screen
        showPage("SEARCH");
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(190, 40));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(255, 255, 255, 15));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(0, 15, 0, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Subtle hover effects
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(255, 255, 255, 30));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(255, 255, 255, 15));
            }
        });
        return btn;
    }

    public void showPage(String pageName) {
        if ("HISTORY".equals(pageName)) {
            historyPanel.refreshHistory();
        } else if ("SEARCH".equals(pageName)) {
            searchPanel.resetSearch();
        }
        contentCardLayout.show(contentPanel, pageName);
    }

    public void showSeatSelection(Flight flight) {
        SeatSelectionPanel seatSelection = new SeatSelectionPanel(this, flight);
        contentPanel.add(seatSelection, "SEAT_SELECTION");
        contentCardLayout.show(contentPanel, "SEAT_SELECTION");
    }

    public void showPayment(Flight flight, String seatNo, String passName, int passAge) {
        PaymentPanel paymentPanel = new PaymentPanel(this, flight, seatNo, passName, passAge);
        contentPanel.add(paymentPanel, "PAYMENT");
        contentCardLayout.show(contentPanel, "PAYMENT");
    }

    public void showTicket(int bookingId) {
        TicketPanel ticketPanel = new TicketPanel(this, bookingId);
        contentPanel.add(ticketPanel, "TICKET");
        contentCardLayout.show(contentPanel, "TICKET");
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public MainFrame getParentFrame() {
        return parent;
    }
}
