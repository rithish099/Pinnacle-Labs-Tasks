package com.flightbooking.ui;

import com.flightbooking.dao.BookingDAO;
import com.flightbooking.model.Booking;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Random;

public class TicketPanel extends JPanel {
    private PassengerDashboard dashboard;
    private int bookingId;
    private Booking booking;
    private BookingDAO bookingDAO;

    private JPanel boardingPassCard;

    public TicketPanel(PassengerDashboard dashboard, int bookingId) {
        this.dashboard = dashboard;
        this.bookingId = bookingId;
        this.bookingDAO = new BookingDAO();

        // Load booking details
        this.booking = bookingDAO.getBookingById(bookingId);

        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(20, 40, 20, 40));

        // 1. Title Header
        JLabel lblTitle = new JLabel("🎉 Booking Confirmed! Here is your E-Ticket", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(16, 185, 129)); // Emerald Green
        add(lblTitle, BorderLayout.NORTH);

        // 2. Boarding Pass Card Container (Centered)
        JPanel cardWrapper = new JPanel(new GridBagLayout());
        cardWrapper.setOpaque(false);

        if (booking != null) {
            boardingPassCard = new BoardingPassCard(booking);
            cardWrapper.add(boardingPassCard);
            add(cardWrapper, BorderLayout.CENTER);
        } else {
            JLabel lblError = new JLabel("❌ Failed to load ticket details.");
            lblError.setFont(new Font("Segoe UI", Font.BOLD, 16));
            add(lblError, BorderLayout.CENTER);
        }

        // 3. Action Buttons (Bottom)
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        actionPanel.setOpaque(false);

        JButton btnSaveImage = new JButton("💾 Save Ticket as PNG");
        btnSaveImage.setBackground(new Color(59, 130, 246));
        btnSaveImage.setForeground(Color.WHITE);
        btnSaveImage.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSaveImage.setPreferredSize(new Dimension(180, 38));
        btnSaveImage.addActionListener(e -> saveTicketAsImage());
        actionPanel.add(btnSaveImage);

        JButton btnSaveReceipt = new JButton("📄 Export Text Receipt");
        btnSaveReceipt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnSaveReceipt.setPreferredSize(new Dimension(170, 38));
        btnSaveReceipt.addActionListener(e -> saveReceiptAsText());
        actionPanel.add(btnSaveReceipt);

        JButton btnDone = new JButton("Done & Back to Search");
        btnDone.setBackground(new Color(16, 185, 129));
        btnDone.setForeground(Color.WHITE);
        btnDone.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnDone.setPreferredSize(new Dimension(180, 38));
        btnDone.addActionListener(e -> dashboard.showPage("SEARCH"));
        actionPanel.add(btnDone);

        add(actionPanel, BorderLayout.SOUTH);
    }

    private void saveTicketAsImage() {
        if (boardingPassCard == null) return;

        try {
            // Render panel directly to BufferedImage
            int w = boardingPassCard.getWidth();
            int h = boardingPassCard.getHeight();
            BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = image.createGraphics();
            
            // Apply rendering hints for export quality
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boardingPassCard.paint(g2);
            g2.dispose();

            // Save to Desktop
            String userHome = System.getProperty("user.home");
            File desktop = new File(userHome, "Desktop");
            File outFile = new File(desktop, "SkyStream_Ticket_" + booking.getFlightNumber() + "_" + booking.getSeatNumber() + ".png");

            ImageIO.write(image, "PNG", outFile);
            JOptionPane.showMessageDialog(this, "🎉 E-Ticket image saved to your Desktop:\n" + outFile.getAbsolutePath(), "Ticket Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Failed to save ticket image.", "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveReceiptAsText() {
        try {
            String userHome = System.getProperty("user.home");
            File desktop = new File(userHome, "Desktop");
            File outFile = new File(desktop, "SkyStream_Receipt_" + bookingId + ".txt");

            try (PrintWriter pw = new PrintWriter(new FileWriter(outFile))) {
                pw.println("==================================================");
                pw.println("            SKYSTREAM AIRLINES RECEIPT            ");
                pw.println("==================================================");
                pw.println("Booking Reference: BK-" + booking.getId());
                pw.println("Booking Date:      " + booking.getBookingDate());
                pw.println("Status:            " + booking.getStatus());
                pw.println("--------------------------------------------------");
                pw.println("Flight Details:");
                pw.println("  Flight Number:   " + booking.getFlightNumber());
                pw.println("  Airline:         " + booking.getAirline());
                pw.println("  From:            " + booking.getDepartureAirport());
                pw.println("  To:              " + booking.getDestinationAirport());
                pw.println("  Departure Time:  " + booking.getDepartureTime());
                pw.println("--------------------------------------------------");
                pw.println("Seat & Passenger Info:");
                pw.println("  Passenger Name:  " + booking.getPassengerName());
                pw.println("  Assigned Seat:   " + booking.getSeatNumber());
                pw.println("--------------------------------------------------");
                pw.println("Payment Details:");
                pw.println("  Total Paid:      " + String.format("$%.2f", booking.getTotalAmount()));
                pw.println("  Payment Status:  " + booking.getPaymentStatus());
                pw.println("==================================================");
                pw.println("          Thank you for flying SkyStream!          ");
                pw.println("==================================================");
            }

            JOptionPane.showMessageDialog(this, "🎉 Receipt saved to your Desktop:\n" + outFile.getAbsolutePath(), "Receipt Exported", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Failed to export receipt.", "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Custom Boarding Pass Card Component
    private class BoardingPassCard extends JPanel {
        private Booking booking;

        public BoardingPassCard(Booking booking) {
            this.booking = booking;
            setPreferredSize(new Dimension(680, 240));
            setBackground(new Color(248, 250, 252)); // Slate-50 background (off-white)
            setLayout(null);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Set background color card styling based on light/dark mode
            boolean isDark = dashboard.getParentFrame().isDarkMode();
            Color cardBg = isDark ? new Color(30, 41, 59) : Color.WHITE; // slate-800 or white
            Color cardBorder = isDark ? new Color(71, 85, 105) : new Color(226, 232, 240); // slate-600 or slate-200
            Color textPrimary = isDark ? Color.WHITE : new Color(15, 23, 42);
            Color textSecondary = isDark ? new Color(148, 163, 184) : new Color(100, 116, 139);

            // Fill card background
            g2.setColor(cardBg);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);

            // Draw card border
            g2.setColor(cardBorder);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);

            // Ticket Stub separator line (perforated look)
            int stubX = 480;
            g2.setColor(cardBorder);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, new float[]{6.0f, 6.0f}, 0.0f));
            g2.drawLine(stubX, 0, stubX, h);

            // Perforation notches (circular cuts on top and bottom of the line)
            g2.setColor(dashboard.getBackground()); // Match dashboard panel background to look "cut out"
            g2.fillOval(stubX - 10, -10, 20, 20);
            g2.fillOval(stubX - 10, h - 10, 20, 20);

            // Draw card border outline on the circles to blend in
            g2.setColor(cardBorder);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawArc(stubX - 10, -10, 20, 20, 180, 180); // bottom arc
            g2.drawArc(stubX - 10, h - 10, 20, 20, 0, 180); // top arc

            // 4. DRAW CONTENT: Main Part (Left of separator)
            g2.setColor(new Color(59, 130, 246)); // Electric Blue Accent
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString("✈️ SkyStream Airlines", 25, 35);

            g2.setColor(new Color(16, 185, 129)); // Confirmed Tag
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.fillRoundRect(350, 20, 95, 20, 6, 6);
            g2.setColor(Color.WHITE);
            g2.drawString("✓ CONFIRMED", 360, 34);

            // Origin / Destination codes
            g2.setColor(textPrimary);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
            String fromCode = booking.getDepartureAirport().substring(0, 3);
            String toCode = booking.getDestinationAirport().substring(0, 3);
            g2.drawString(fromCode, 25, 80);
            g2.drawString(toCode, 220, 80);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            g2.setColor(new Color(59, 130, 246));
            g2.drawString(" ───────── ✈ ───────── ", 90, 75);

            // Passenger Name
            g2.setColor(textSecondary);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.drawString("PASSENGER", 25, 115);
            g2.setColor(textPrimary);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            // Load passenger name from DB
            g2.drawString(booking.getPassengerName() != null ? booking.getPassengerName() : "John Doe", 25, 132);

            // Flight details row (Flight, Seat, Date, Gate)
            String[] cols = {"FLIGHT", "SEAT", "DATE", "GATE"};
            String[] vals = {booking.getFlightNumber(), booking.getSeatNumber(), booking.getDepartureTime().substring(0, 10), "G2"};
            for (int i = 0; i < 4; i++) {
                int colX = 25 + (i * 110);
                g2.setColor(textSecondary);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                g2.drawString(cols[i], colX, 165);

                g2.setColor(textPrimary);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                g2.drawString(vals[i], colX, 185);
            }

            // Fare detail
            g2.setColor(textSecondary);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.drawString("PRICE PAID", 25, 215);
            g2.setColor(new Color(16, 185, 129));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.drawString(String.format("$%.2f", booking.getTotalAmount()), 100, 215);

            // 5. DRAW CONTENT: Stub Part (Right of separator)
            int stubContentX = stubX + 20;

            g2.setColor(textSecondary);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.drawString("PASSENGER STUB", stubContentX, 30);

            g2.setColor(textPrimary);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.drawString(booking.getPassengerName() != null ? booking.getPassengerName() : "John Doe", stubContentX, 55);

            g2.setColor(textSecondary);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
            g2.drawString("FLIGHT: " + booking.getFlightNumber(), stubContentX, 75);
            g2.drawString("SEAT:   " + booking.getSeatNumber(), stubContentX, 90);
            g2.drawString("DATE:   " + booking.getDepartureTime().substring(5, 10), stubContentX, 105);

            // Draw Mock Barcode (varying vertical lines)
            int barcodeY = 125;
            int barcodeH = 50;
            g2.setColor(textPrimary);
            Random rand = new Random(booking.getId() * 17L); // Seed based on booking ID so barcode is consistent
            int currentX = stubContentX;
            for (int i = 0; i < 25; i++) {
                int thickness = rand.nextInt(3) + 1; // 1 to 3 pixels
                int gap = rand.nextInt(3) + 1; // 1 to 3 pixels
                g2.fillRect(currentX, barcodeY, thickness, barcodeH);
                currentX += thickness + gap;
            }

            g2.setColor(textSecondary);
            g2.setFont(new Font("Courier New", Font.PLAIN, 10));
            g2.drawString("BK-" + String.format("%06d", booking.getId()), stubContentX + 30, barcodeY + barcodeH + 15);

            g2.dispose();
        }
    }
}
