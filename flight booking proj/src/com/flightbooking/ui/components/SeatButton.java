package com.flightbooking.ui.components;

import com.flightbooking.model.Seat;

import javax.swing.*;
import java.awt.*;

public class SeatButton extends JButton {
    private Seat seat;
    private boolean isSelected = false;

    // Colors matching modern theme
    private static final Color COLOR_AVAILABLE_BORDER = new Color(59, 130, 246); // Blue-500
    private static final Color COLOR_AVAILABLE_BG = new Color(59, 130, 246, 25);
    
    private static final Color COLOR_BOOKED_BG = new Color(75, 85, 99); // Gray-600
    private static final Color COLOR_BOOKED_BORDER = new Color(55, 65, 81); // Gray-700
    
    private static final Color COLOR_SELECTED_BG = new Color(245, 158, 11); // Amber-500
    private static final Color COLOR_SELECTED_BORDER = new Color(217, 119, 6); // Amber-600

    public SeatButton(Seat seat) {
        this.seat = seat;
        setText(seat.getSeatNumber());
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setPreferredSize(new Dimension(38, 38));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        if ("BOOKED".equals(seat.getStatus()) || "RESERVED".equals(seat.getStatus())) {
            setEnabled(false);
            setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        }
    }

    public Seat getSeat() {
        return seat;
    }

    public boolean isSelectedSeat() {
        return isSelected;
    }

    public void setSelectedSeat(boolean selected) {
        this.isSelected = selected;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // 1. Determine colors based on state
        Color bgColor;
        Color borderColor;
        Color textColor;

        if (!isEnabled()) {
            // Booked state
            bgColor = COLOR_BOOKED_BG;
            borderColor = COLOR_BOOKED_BORDER;
            textColor = new Color(209, 213, 219); // Light gray text
        } else if (isSelected) {
            // Selected state
            bgColor = COLOR_SELECTED_BG;
            borderColor = COLOR_SELECTED_BORDER;
            textColor = Color.WHITE;
        } else {
            // Available state
            if (getModel().isRollover()) {
                bgColor = new Color(59, 130, 246, 60); // Lighter blue hover
            } else {
                bgColor = COLOR_AVAILABLE_BG;
            }
            borderColor = COLOR_AVAILABLE_BORDER;
            textColor = COLOR_AVAILABLE_BORDER;
        }

        // 2. Draw Seat back cushion
        g2.setColor(bgColor);
        g2.fillRoundRect(4, 4, w - 8, h - 8, 8, 8);

        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(4, 4, w - 8, h - 8, 8, 8);

        // 3. Draw headrest (cushion at the top)
        g2.setColor(borderColor);
        g2.fillRoundRect(8, 6, w - 16, 6, 3, 3);

        // 4. Draw armrests (slight rectangles on left and right)
        g2.setColor(borderColor);
        g2.fillRect(2, 12, 3, 16);
        g2.fillRect(w - 5, 12, 3, 16);

        // 5. Draw text (seat number)
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fm = g2.getFontMetrics();
        int textX = (w - fm.stringWidth(getText())) / 2;
        int textY = ((h - fm.getHeight()) / 2) + fm.getAscent() + 2;

        g2.setColor(textColor);
        g2.drawString(getText(), textX, textY);

        g2.dispose();
    }
}
