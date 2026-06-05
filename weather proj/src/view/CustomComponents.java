package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

public class CustomComponents {

    /**
     * A beautiful modern panel with rounded corners and optional borders.
     */
    public static class RoundedPanel extends JPanel {
        private int cornerRadius = 16;
        private Color bgColor = new Color(30, 41, 59); // Slate 800
        private Color borderColor = new Color(51, 65, 85); // Slate 700
        private int borderWidth = 1;

        public RoundedPanel() {
            setOpaque(false);
        }

        public RoundedPanel(int radius, Color bg, Color border) {
            this.cornerRadius = radius;
            this.bgColor = bg;
            this.borderColor = border;
            setOpaque(false);
        }

        public void setBgColor(Color bg) {
            this.bgColor = bg;
            repaint();
        }

        public void setBorderColor(Color border) {
            this.borderColor = border;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Paint background
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, cornerRadius, cornerRadius));

            // Paint border if needed
            if (borderWidth > 0 && borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(borderWidth));
                g2.draw(new RoundRectangle2D.Double(
                        borderWidth / 2.0, 
                        borderWidth / 2.0, 
                        w - borderWidth, 
                        h - borderWidth, 
                        cornerRadius, 
                        cornerRadius
                ));
            }
            g2.dispose();
        }
    }

    /**
     * A premium interactive button with rounded corners and hover effects.
     */
    public static class RoundedButton extends JButton {
        private int cornerRadius = 12;
        private Color normalBg = new Color(99, 102, 241); // Indigo 500
        private Color hoverBg = new Color(79, 70, 229);  // Indigo 600
        private Color pressedBg = new Color(67, 56, 202); // Indigo 700
        private Color textColor = Color.WHITE;
        private boolean isHovered = false;
        private boolean isPressed = false;

        public RoundedButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(textColor);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    isPressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    isPressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    isPressed = false;
                    repaint();
                }
            });
        }

        public void setColors(Color normal, Color hover, Color pressed) {
            this.normalBg = normal;
            this.hoverBg = hover;
            this.pressedBg = pressed;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color currentBg = normalBg;
            if (isPressed) {
                currentBg = pressedBg;
            } else if (isHovered) {
                currentBg = hoverBg;
            }

            g2.setColor(currentBg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius));

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Sleek text field with placeholder and glowing focus borders.
     */
    public static class SearchField extends JTextField {
        private final String placeholder;
        private Color borderColor = new Color(51, 65, 85); // Slate 700
        private Color focusBorderColor = new Color(99, 102, 241); // Indigo 500
        private boolean isFocused = false;

        public SearchField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setCaretColor(Color.WHITE);
            setForeground(Color.WHITE);
            setBackground(new Color(15, 23, 42)); // Slate 900
            setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    isFocused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    isFocused = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Paint background
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));

            // Paint border
            g2.setColor(isFocused ? focusBorderColor : borderColor);
            g2.setStroke(new BasicStroke(isFocused ? 1.5f : 1.0f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 12, 12));

            g2.dispose();

            super.paintComponent(g);

            // Paint placeholder text if empty and not focused
            if (getText().isEmpty() && !isFocused) {
                Graphics2D gPlaceholder = (Graphics2D) g.create();
                gPlaceholder.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                gPlaceholder.setColor(new Color(148, 163, 184)); // Slate 400
                gPlaceholder.setFont(getFont().deriveFont(Font.ITALIC));
                FontMetrics fm = gPlaceholder.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gPlaceholder.drawString(placeholder, 15, y);
                gPlaceholder.dispose();
            }
        }
    }

    /**
     * Interactive, beautifully styled temperature line chart.
     */
    public static class HourlyTempChart extends JPanel {
        private List<Double> temperatures = new ArrayList<>();
        private List<String> times = new ArrayList<>();
        private String unit = "°C";

        private final int marginTop = 35;
        private final int marginBottom = 40;
        private final int marginLeft = 45;
        private final int marginRight = 45;

        private int hoveredIndex = -1;

        public HourlyTempChart() {
            setOpaque(false);
            setBackground(new Color(30, 41, 59, 100)); // Transparent slate card

            // Track mouse movements to support hover indicators
            MouseAdapter mouseTracker = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    if (temperatures.isEmpty()) return;
                    int idx = getClosestPointIndex(e.getPoint());
                    if (idx != hoveredIndex) {
                        hoveredIndex = idx;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hoveredIndex = -1;
                    repaint();
                }
            };
            addMouseListener(mouseTracker);
            addMouseMotionListener(mouseTracker);
        }

        public void setData(List<Double> temps, List<String> hourlyTimes, String currentUnit) {
            // Limit to next 24 hours to keep the chart legible
            int size = Math.min(24, Math.min(temps.size(), hourlyTimes.size()));
            this.temperatures = new ArrayList<>(temps.subList(0, size));
            
            // Format full ISO times to "HH:mm"
            this.times = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                String isoTime = hourlyTimes.get(i);
                if (isoTime.contains("T")) {
                    String timePart = isoTime.split("T")[1];
                    this.times.add(timePart);
                } else {
                    this.times.add(isoTime);
                }
            }
            this.unit = currentUnit;
            this.hoveredIndex = -1;
            repaint();
        }

        private int getClosestPointIndex(Point p) {
            if (temperatures.isEmpty()) return -1;
            int w = getWidth();
            int usableWidth = w - marginLeft - marginRight;
            int count = temperatures.size();

            double bestDist = Double.MAX_VALUE;
            int bestIdx = -1;

            for (int i = 0; i < count; i++) {
                double x = marginLeft + i * ((double) usableWidth / (count - 1));
                double dist = Math.abs(x - p.x);
                if (dist < bestDist) {
                    bestDist = dist;
                    bestIdx = i;
                }
            }

            // Only snap if within 25 pixels
            if (bestDist < 25) {
                return bestIdx;
            }
            return -1;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Background card paint
            g2.setColor(new Color(30, 41, 59));
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 16, 16));
            g2.setColor(new Color(51, 65, 85));
            g2.setStroke(new BasicStroke(1.0f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, 16, 16));

            if (temperatures.isEmpty()) {
                g2.setColor(new Color(148, 163, 184));
                g2.setFont(g2.getFont().deriveFont(Font.BOLD, 14f));
                FontMetrics fm = g2.getFontMetrics();
                String noData = "No weather forecast data available";
                g2.drawString(noData, (w - fm.stringWidth(noData)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
                return;
            }

            // Draw Title
            g2.setColor(Color.WHITE);
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 13f));
            g2.drawString("Hourly Temperature Forecast (Next 24 Hours)", 15, 23);

            // Establish Min and Max bounds
            double maxTemp = Double.NEGATIVE_INFINITY;
            double minTemp = Double.POSITIVE_INFINITY;
            for (double t : temperatures) {
                if (t > maxTemp) maxTemp = t;
                if (t < minTemp) minTemp = t;
            }

            // If temperature range is zero, pad it
            if (Double.compare(maxTemp, minTemp) == 0) {
                maxTemp += 2.0;
                minTemp -= 2.0;
            } else {
                // Add vertical margin
                double range = maxTemp - minTemp;
                maxTemp += range * 0.15;
                minTemp -= range * 0.15;
            }

            int usableWidth = w - marginLeft - marginRight;
            int usableHeight = h - marginTop - marginBottom;
            int count = temperatures.size();

            // Pre-calculate point locations
            Point2D.Double[] points = new Point2D.Double[count];
            for (int i = 0; i < count; i++) {
                double x = marginLeft + i * ((double) usableWidth / (count - 1));
                double temp = temperatures.get(i);
                double y = h - marginBottom - ((temp - minTemp) / (maxTemp - minTemp) * usableHeight);
                points[i] = new Point2D.Double(x, y);
            }

            // Draw Y Grid lines & scale labels
            g2.setFont(g2.getFont().deriveFont(10f));
            g2.setColor(new Color(71, 85, 105)); // Slate 600
            float[] dash = {4f, 4f};
            g2.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1.0f, dash, 0f));

            int gridSteps = 4;
            for (int i = 0; i <= gridSteps; i++) {
                double val = minTemp + i * (maxTemp - minTemp) / gridSteps;
                double y = h - marginBottom - (i * (double) usableHeight / gridSteps);
                g2.draw(new Line2D.Double(marginLeft, y, w - marginRight, y));

                g2.setColor(new Color(148, 163, 184)); // Slate 400
                String lbl = String.format("%.0f%s", val, unit);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(lbl, marginLeft - fm.stringWidth(lbl) - 8, (int) y + fm.getAscent() / 2 - 1);
                g2.setColor(new Color(71, 85, 105));
            }

            // Draw X Axis line
            g2.setStroke(new BasicStroke(1.0f));
            g2.setColor(new Color(51, 65, 85)); // Slate 700
            g2.draw(new Line2D.Double(marginLeft, h - marginBottom, w - marginRight, h - marginBottom));

            // Fill gradient below curve
            Path2D.Double fillPath = new Path2D.Double();
            fillPath.moveTo(points[0].x, h - marginBottom);
            for (int i = 0; i < count; i++) {
                fillPath.lineTo(points[i].x, points[i].y);
            }
            fillPath.lineTo(points[count - 1].x, h - marginBottom);
            fillPath.closePath();

            // Vivid Cyan to Dark Slate gradient
            GradientPaint gp = new GradientPaint(
                    0, marginTop, new Color(6, 182, 212, 100), // Cyan 500 w/ 100 alpha
                    0, h - marginBottom, new Color(6, 182, 212, 0)
            );
            g2.setPaint(gp);
            g2.fill(fillPath);

            // Draw line curve
            Path2D.Double linePath = new Path2D.Double();
            linePath.moveTo(points[0].x, points[0].y);
            for (int i = 1; i < count; i++) {
                linePath.lineTo(points[i].x, points[i].y);
            }

            g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(6, 182, 212)); // Cyan 500
            g2.draw(linePath);

            // Draw X axis time tags (draw every 3 hours to avoid overlap)
            g2.setFont(g2.getFont().deriveFont(9f));
            g2.setColor(new Color(148, 163, 184)); // Slate 400
            FontMetrics xFm = g2.getFontMetrics();
            for (int i = 0; i < count; i += 3) {
                Point2D.Double pt = points[i];
                String timeStr = times.get(i);
                int labelX = (int) pt.x - xFm.stringWidth(timeStr) / 2;
                int labelY = h - marginBottom + xFm.getAscent() + 8;
                g2.drawString(timeStr, labelX, labelY);

                // Tiny tick mark
                g2.setColor(new Color(51, 65, 85));
                g2.draw(new Line2D.Double(pt.x, h - marginBottom, pt.x, h - marginBottom + 4));
                g2.setColor(new Color(148, 163, 184));
            }

            // Draw hover indicator line, dot, and card tooltip
            if (hoveredIndex >= 0 && hoveredIndex < count) {
                Point2D.Double activePt = points[hoveredIndex];

                // Vertical dash guide
                g2.setColor(new Color(99, 102, 241, 150)); // Indigo
                g2.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1.0f, dash, 0f));
                g2.draw(new Line2D.Double(activePt.x, marginTop - 10, activePt.x, h - marginBottom));

                // Pulsing dot
                g2.setColor(new Color(99, 102, 241, 80));
                g2.fill(new Ellipse2D.Double(activePt.x - 7, activePt.y - 7, 14, 14));
                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Double(activePt.x - 4, activePt.y - 4, 8, 8));
                g2.setColor(new Color(99, 102, 241));
                g2.setStroke(new BasicStroke(2.0f));
                g2.draw(new Ellipse2D.Double(activePt.x - 4, activePt.y - 4, 8, 8));

                // Tooltip Card info
                String timeText = "Time: " + times.get(activePt.x > (w / 2.0) ? hoveredIndex : hoveredIndex);
                String tempText = String.format("Temp: %.1f%s", temperatures.get(hoveredIndex), unit);
                
                g2.setFont(g2.getFont().deriveFont(Font.BOLD, 10f));
                FontMetrics ttFm = g2.getFontMetrics();
                int ttW = Math.max(ttFm.stringWidth(timeText), ttFm.stringWidth(tempText)) + 16;
                int ttH = ttFm.getHeight() * 2 + 12;

                // Position tooltip to avoid edges
                double ttX = activePt.x + 12;
                if (ttX + ttW > w - 10) {
                    ttX = activePt.x - ttW - 12;
                }
                double ttY = activePt.y - ttH / 2.0;
                if (ttY < marginTop) {
                    ttY = marginTop;
                }

                // Draw Tooltip Container
                g2.setColor(new Color(15, 23, 42, 235)); // Slate 900 translucent
                g2.fill(new RoundRectangle2D.Double(ttX, ttY, ttW, ttH, 8, 8));
                g2.setColor(new Color(99, 102, 241)); // Indigo border
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(new RoundRectangle2D.Double(ttX, ttY, ttW, ttH, 8, 8));

                // Write text
                g2.setColor(Color.WHITE);
                g2.drawString(timeText, (int) ttX + 8, (int) ttY + ttFm.getAscent() + 4);
                g2.setColor(new Color(6, 182, 212)); // Cyan temp
                g2.drawString(tempText, (int) ttX + 8, (int) ttY + ttFm.getHeight() + ttFm.getAscent() + 4);
            }

            g2.dispose();
        }
    }
}
