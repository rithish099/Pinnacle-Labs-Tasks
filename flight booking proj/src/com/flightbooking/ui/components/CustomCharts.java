package com.flightbooking.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.util.Map;

public class CustomCharts {

    // 1. Bar Chart for Seat Occupancy Rate (%)
    public static class OccupancyBarChart extends JPanel {
        private Map<String, Double> data; // Flight Number -> Occupancy %

        public OccupancyBarChart(Map<String, Double> data) {
            this.data = data;
            setPreferredSize(new Dimension(450, 280));
            setBackground(UIManager.getColor("TitlePane.background"));
        }

        public void setData(Map<String, Double> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data == null || data.isEmpty()) {
                g.drawString("No data available", getWidth() / 2 - 50, getHeight() / 2);
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int margin = 45;
            int chartW = w - 2 * margin;
            int chartH = h - 2 * margin;

            // Draw Y-Axis lines & grid
            g2.setColor(UIManager.getColor("Component.borderColor"));
            g2.setStroke(new BasicStroke(1.0f));
            for (int i = 0; i <= 4; i++) {
                int yVal = i * 25; // 0%, 25%, 50%, 75%, 100%
                int yPos = margin + chartH - (i * chartH / 4);
                g2.drawLine(margin, yPos, margin + chartW, yPos);
                
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.setColor(UIManager.getColor("Label.disabledForeground"));
                g2.drawString(yVal + "%", 15, yPos + 4);
            }

            // Draw X and Y Axes base lines
            g2.setColor(UIManager.getColor("Label.foreground"));
            g2.drawLine(margin, margin + chartH, margin + chartW, margin + chartH); // X Axis
            g2.drawLine(margin, margin, margin, margin + chartH); // Y Axis

            // Draw Bars
            int numBars = data.size();
            int barGap = 20;
            int barWidth = (chartW - (barGap * (numBars + 1))) / numBars;

            int index = 0;
            for (Map.Entry<String, Double> entry : data.entrySet()) {
                String flightNo = entry.getKey();
                double percent = entry.getValue();

                int barH = (int) (percent * chartH / 100.0);
                int barX = margin + barGap + index * (barWidth + barGap);
                int barY = margin + chartH - barH;

                // Color coding based on occupancy rate
                Color barColor;
                if (percent >= 80) barColor = new Color(16, 185, 129); // Green (Good)
                else if (percent >= 40) barColor = new Color(245, 158, 11); // Yellow (Ok)
                else barColor = new Color(239, 68, 68); // Red (Low)

                // Fill Bar with modern look
                g2.setColor(barColor);
                g2.fillRoundRect(barX, barY, barWidth, barH, 6, 6);

                // Outline
                g2.setColor(barColor.darker());
                g2.drawRoundRect(barX, barY, barWidth, barH, 6, 6);

                // Draw percentage label on top of bar
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                g2.setColor(UIManager.getColor("Label.foreground"));
                String percentStr = String.format("%.0f%%", percent);
                int strW = g2.getFontMetrics().stringWidth(percentStr);
                g2.drawString(percentStr, barX + (barWidth - strW) / 2, barY - 6);

                // Draw Flight label below bar
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                int labelW = g2.getFontMetrics().stringWidth(flightNo);
                g2.drawString(flightNo, barX + (barWidth - labelW) / 2, margin + chartH + 18);

                index++;
            }

            g2.dispose();
        }
    }

    // 2. Line/Area Chart for Revenue ($)
    public static class RevenueAreaChart extends JPanel {
        private Map<String, Double> data; // Flight Number -> Revenue

        public RevenueAreaChart(Map<String, Double> data) {
            this.data = data;
            setPreferredSize(new Dimension(450, 280));
            setBackground(UIManager.getColor("TitlePane.background"));
        }

        public void setData(Map<String, Double> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data == null || data.isEmpty()) {
                g.drawString("No data available", getWidth() / 2 - 50, getHeight() / 2);
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int margin = 50;
            int chartW = w - 2 * margin;
            int chartH = h - 2 * margin;

            // Find max revenue value
            double maxRev = 100.0;
            for (double rev : data.values()) {
                if (rev > maxRev) maxRev = rev;
            }
            maxRev = Math.ceil(maxRev / 500.0) * 500.0; // Round up to nearest 500

            // Draw Y-Axis lines & grid
            g2.setColor(UIManager.getColor("Component.borderColor"));
            g2.setStroke(new BasicStroke(1.0f));
            for (int i = 0; i <= 4; i++) {
                double val = i * maxRev / 4.0;
                int yPos = margin + chartH - (i * chartH / 4);
                g2.drawLine(margin, yPos, margin + chartW, yPos);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.setColor(UIManager.getColor("Label.disabledForeground"));
                g2.drawString(String.format("$%.0f", val), 10, yPos + 4);
            }

            // Draw Base Lines
            g2.setColor(UIManager.getColor("Label.foreground"));
            g2.drawLine(margin, margin + chartH, margin + chartW, margin + chartH);

            int numPoints = data.size();
            int stepX = numPoints > 1 ? chartW / (numPoints - 1) : chartW;

            int[] xCoords = new int[numPoints];
            int[] yCoords = new int[numPoints];

            int index = 0;
            for (Map.Entry<String, Double> entry : data.entrySet()) {
                double rev = entry.getValue();
                xCoords[index] = margin + (index * stepX);
                yCoords[index] = margin + chartH - (int) (rev * chartH / maxRev);
                index++;
            }

            // Draw Gradient Area under the line path
            if (numPoints > 0) {
                Path2D areaPath = new Path2D.Double();
                areaPath.moveTo(xCoords[0], margin + chartH);
                for (int i = 0; i < numPoints; i++) {
                    areaPath.lineTo(xCoords[i], yCoords[i]);
                }
                areaPath.lineTo(xCoords[numPoints - 1], margin + chartH);
                areaPath.closePath();

                // Smooth gradient fill
                GradientPaint gp = new GradientPaint(0, margin, new Color(59, 130, 246, 100), 0, margin + chartH, new Color(59, 130, 246, 5));
                g2.setPaint(gp);
                g2.fill(areaPath);

                // Draw Connecting Line
                g2.setColor(new Color(59, 130, 246));
                g2.setStroke(new BasicStroke(2.5f));
                for (int i = 0; i < numPoints - 1; i++) {
                    g2.drawLine(xCoords[i], yCoords[i], xCoords[i+1], yCoords[i+1]);
                }

                // Draw Dots & Labels
                index = 0;
                for (Map.Entry<String, Double> entry : data.entrySet()) {
                    String label = entry.getKey();
                    double val = entry.getValue();

                    int x = xCoords[index];
                    int y = yCoords[index];

                    // Dot
                    g2.setColor(new Color(59, 130, 246));
                    g2.fillOval(x - 5, y - 5, 10, 10);
                    g2.setColor(Color.WHITE);
                    g2.drawOval(x - 5, y - 5, 10, 10);

                    // Value label on top
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                    g2.setColor(UIManager.getColor("Label.foreground"));
                    String valStr = String.format("$%.0f", val);
                    int valW = g2.getFontMetrics().stringWidth(valStr);
                    g2.drawString(valStr, x - valW / 2, y - 10);

                    // X-axis label below
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    int lblW = g2.getFontMetrics().stringWidth(label);
                    g2.drawString(label, x - lblW / 2, margin + chartH + 20);

                    index++;
                }
            }

            g2.dispose();
        }
    }
}
