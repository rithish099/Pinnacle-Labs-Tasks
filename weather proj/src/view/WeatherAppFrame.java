package view;

import model.WeatherData;
import service.WeatherService;
import view.CustomComponents.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class WeatherAppFrame extends JFrame {
    private final WeatherService weatherService;
    private WeatherData currentWeatherData;
    private boolean isFahrenheit = false;

    // UI Panels for State Management
    private CardLayout stateCardLayout;
    private JPanel stateContainerPanel;
    private JPanel loadingPanel;
    private JPanel errorPanel;
    private JPanel contentPanel;

    // Error Panel Elements
    private JLabel errorMsgLabel;

    // Sidebar Interactive Elements
    private SearchField searchField;
    private RoundedButton searchButton;
    private RoundedButton locateButton;
    private RoundedButton cToggleBtn;
    private RoundedButton fToggleBtn;

    // Dashboard Content Elements
    private JLabel cityLabel;
    private JLabel countryLabel;
    private JLabel dateLabel;
    private JLabel weatherEmojiLabel;
    private JLabel weatherDescLabel;
    private JLabel tempLabel;

    // Metric Cards
    private JLabel apparentTempLabel;
    private JLabel humidityLabel;
    private JLabel windLabel;
    private JLabel pressureLabel;

    // Forecast Cards Container
    private JPanel forecastContainer;

    // Interactive Hourly Chart
    private HourlyTempChart hourlyChart;

    // Active Theme Palette
    private final Color COLOR_BG_DARK = new Color(15, 23, 42);      // Slate 900
    private final Color COLOR_CARD_DARK = new Color(30, 41, 59);    // Slate 800
    private final Color COLOR_BORDER_DARK = new Color(51, 65, 85);  // Slate 700
    private final Color COLOR_TEXT_PRIMARY = new Color(248, 250, 252); // Slate 50
    private final Color COLOR_TEXT_MUTED = new Color(148, 163, 184);   // Slate 400
    private final Color COLOR_INDIGO = new Color(99, 102, 241);     // Indigo 500
    private final Color COLOR_CYAN = new Color(6, 182, 212);        // Cyan 500

    public WeatherAppFrame() {
        this.weatherService = new WeatherService();
        
        setTitle("AeroCast - Weather Intelligence");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 720);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(960, 640));

        // Initialize background/root UI
        initRootLayout();

        // Trigger automatic location detection on startup
        loadWeatherAsync(null, true);
    }

    private void initRootLayout() {
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(COLOR_BG_DARK);

        // --- 1. SIDEBAR PANEL ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(COLOR_CARD_DARK);
        sidebar.setPreferredSize(new Dimension(260, 720));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, COLOR_BORDER_DARK));

        // Logo
        JLabel logoLabel = new JLabel("AeroCast");
        logoLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        logoLabel.setForeground(COLOR_CYAN);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoLabel.setBorder(BorderFactory.createEmptyBorder(30, 0, 5, 0));

        JLabel logoSubtitle = new JLabel("WEATHER INTELLIGENCE");
        logoSubtitle.setFont(new Font("SansSerif", Font.BOLD, 9));
        logoSubtitle.setForeground(COLOR_TEXT_MUTED);
        logoSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoSubtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));

        sidebar.add(logoLabel);
        sidebar.add(logoSubtitle);

        // Search Section
        JPanel searchBox = new JPanel(new BorderLayout(5, 5));
        searchBox.setOpaque(false);
        searchBox.setMaximumSize(new Dimension(220, 45));
        searchField = new SearchField("Search city...");
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        
        searchButton = new RoundedButton("Search");
        searchButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        searchButton.setPreferredSize(new Dimension(80, 36));
        searchButton.setColors(COLOR_INDIGO, new Color(79, 70, 229), new Color(67, 56, 202));
        
        searchBox.add(searchField, BorderLayout.CENTER);
        searchBox.add(searchButton, BorderLayout.EAST);
        sidebar.add(searchBox);

        // Enter key search binder
        searchField.addActionListener(e -> performSearch());
        searchButton.addActionListener(e -> performSearch());

        sidebar.add(Box.createVerticalStrut(10));

        // Locate Me Button
        locateButton = new RoundedButton("Locate Me 📍");
        locateButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        locateButton.setMaximumSize(new Dimension(220, 38));
        locateButton.setColors(new Color(16, 185, 129), new Color(5, 150, 105), new Color(4, 120, 87)); // Emerald
        locateButton.addActionListener(e -> loadWeatherAsync(null, true));
        sidebar.add(locateButton);

        sidebar.add(Box.createVerticalStrut(30));

        // Favorites Label
        JLabel favTitle = new JLabel("FAVORITES");
        favTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        favTitle.setForeground(COLOR_TEXT_MUTED);
        favTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(favTitle);
        sidebar.add(Box.createVerticalStrut(10));

        // Favorite Buttons (Quick searches)
        String[] favoriteCities = {"New York", "London", "Tokyo", "Paris", "Sydney"};
        for (String city : favoriteCities) {
            RoundedButton favBtn = new RoundedButton(city);
            favBtn.setFont(new Font("SansSerif", Font.PLAIN, 13));
            favBtn.setMaximumSize(new Dimension(220, 32));
            favBtn.setColors(new Color(51, 65, 85), new Color(71, 85, 105), new Color(30, 41, 59)); // Grayish-slate
            favBtn.addActionListener(e -> loadWeatherAsync(city, false));
            sidebar.add(favBtn);
            sidebar.add(Box.createVerticalStrut(6));
        }

        sidebar.add(Box.createVerticalGlue());

        // Toggle Celsius / Fahrenheit Unit
        JLabel unitTitle = new JLabel("TEMPERATURE UNIT");
        unitTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
        unitTitle.setForeground(COLOR_TEXT_MUTED);
        unitTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(unitTitle);
        sidebar.add(Box.createVerticalStrut(8));

        JPanel togglePanel = new JPanel(new GridLayout(1, 2, 8, 0));
        togglePanel.setOpaque(false);
        togglePanel.setMaximumSize(new Dimension(220, 36));

        cToggleBtn = new RoundedButton("Celsius (°C)");
        cToggleBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        cToggleBtn.setColors(COLOR_INDIGO, COLOR_INDIGO, COLOR_INDIGO); // Active by default
        cToggleBtn.addActionListener(e -> setTemperatureUnit(false));

        fToggleBtn = new RoundedButton("Fahrenheit (°F)");
        fToggleBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        fToggleBtn.setColors(COLOR_BORDER_DARK, new Color(71, 85, 105), COLOR_BG_DARK); // Inactive
        fToggleBtn.addActionListener(e -> setTemperatureUnit(true));

        togglePanel.add(cToggleBtn);
        togglePanel.add(fToggleBtn);
        sidebar.add(togglePanel);
        sidebar.add(Box.createVerticalStrut(30));

        rootPanel.add(sidebar, BorderLayout.WEST);

        // --- 2. STATE CONTAINER PANEL (Center Content) ---
        stateCardLayout = new CardLayout();
        stateContainerPanel = new JPanel(stateCardLayout);
        stateContainerPanel.setOpaque(false);

        createLoadingPanel();
        createErrorPanel();
        createContentPanel();

        stateContainerPanel.add(loadingPanel, "LOADING");
        stateContainerPanel.add(errorPanel, "ERROR");
        stateContainerPanel.add(contentPanel, "CONTENT");

        rootPanel.add(stateContainerPanel, BorderLayout.CENTER);

        setContentPane(rootPanel);
    }

    private void createLoadingPanel() {
        loadingPanel = new JPanel(new GridBagLayout());
        loadingPanel.setBackground(COLOR_BG_DARK);

        JLabel spinner = new JLabel("⚡");
        spinner.setFont(new Font("SansSerif", Font.PLAIN, 48));
        spinner.setForeground(COLOR_CYAN);

        JLabel text = new JLabel("Retrieving Weather Intelligence...");
        text.setFont(new Font("SansSerif", Font.BOLD, 18));
        text.setForeground(COLOR_TEXT_PRIMARY);

        JLabel subtext = new JLabel("Contacting IP geolocator & meteorology servers...");
        subtext.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtext.setForeground(COLOR_TEXT_MUTED);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 10, 10);
        loadingPanel.add(spinner, gbc);

        gbc.gridy = 1;
        loadingPanel.add(text, gbc);

        gbc.gridy = 2;
        loadingPanel.add(subtext, gbc);
    }

    private void createErrorPanel() {
        errorPanel = new JPanel(new GridBagLayout());
        errorPanel.setBackground(COLOR_BG_DARK);

        JLabel errorIcon = new JLabel("⚠️");
        errorIcon.setFont(new Font("SansSerif", Font.PLAIN, 52));
        errorIcon.setForeground(new Color(239, 68, 68)); // Red 500

        JLabel errorTitle = new JLabel("Retrieval Failed");
        errorTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        errorTitle.setForeground(COLOR_TEXT_PRIMARY);

        errorMsgLabel = new JLabel("Error message placeholder");
        errorMsgLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        errorMsgLabel.setForeground(COLOR_TEXT_MUTED);
        errorMsgLabel.setHorizontalAlignment(SwingConstants.CENTER);

        RoundedButton retryBtn = new RoundedButton("Try Auto-Location Again");
        retryBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        retryBtn.setPreferredSize(new Dimension(200, 38));
        retryBtn.setColors(COLOR_INDIGO, new Color(79, 70, 229), new Color(67, 56, 202));
        retryBtn.addActionListener(e -> loadWeatherAsync(null, true));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 10, 10);
        errorPanel.add(errorIcon, gbc);

        gbc.gridy = 1;
        errorPanel.add(errorTitle, gbc);

        gbc.gridy = 2;
        errorPanel.add(errorMsgLabel, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(20, 10, 10, 10);
        errorPanel.add(retryBtn, gbc);
    }

    private void createContentPanel() {
        contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(COLOR_BG_DARK);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        // SECTION 1: Current Weather Card & Metrics Cards
        JPanel section1 = new JPanel(new GridBagLayout());
        section1.setOpaque(false);

        // Section 1 Left: Big Current Weather Panel
        RoundedPanel mainWeatherCard = new RoundedPanel(20, COLOR_CARD_DARK, COLOR_BORDER_DARK);
        mainWeatherCard.setLayout(new GridBagLayout());
        mainWeatherCard.setPreferredSize(new Dimension(360, 200));

        GridBagConstraints mGbc = new GridBagConstraints();
        mGbc.fill = GridBagConstraints.HORIZONTAL;
        mGbc.weightx = 1.0;
        mGbc.gridx = 0;
        mGbc.gridy = 0;
        mGbc.insets = new Insets(15, 20, 0, 20);

        cityLabel = new JLabel("San Francisco");
        cityLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        cityLabel.setForeground(COLOR_TEXT_PRIMARY);
        mainWeatherCard.add(cityLabel, mGbc);

        mGbc.gridy = 1;
        mGbc.insets = new Insets(2, 20, 0, 20);
        countryLabel = new JLabel("United States");
        countryLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        countryLabel.setForeground(COLOR_CYAN);
        mainWeatherCard.add(countryLabel, mGbc);

        mGbc.gridy = 2;
        mGbc.insets = new Insets(2, 20, 0, 20);
        dateLabel = new JLabel("Wednesday, June 3rd");
        dateLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        dateLabel.setForeground(COLOR_TEXT_MUTED);
        mainWeatherCard.add(dateLabel, mGbc);

        mGbc.gridy = 3;
        mGbc.weighty = 1.0;
        mGbc.fill = GridBagConstraints.BOTH;
        mGbc.insets = new Insets(10, 20, 15, 20);

        JPanel detailsRow = new JPanel(new BorderLayout());
        detailsRow.setOpaque(false);

        weatherEmojiLabel = new JLabel("☀️");
        weatherEmojiLabel.setFont(new Font("SansSerif", Font.PLAIN, 62));
        weatherEmojiLabel.setHorizontalAlignment(SwingConstants.CENTER);
        detailsRow.add(weatherEmojiLabel, BorderLayout.WEST);

        JPanel textDetailCol = new JPanel(new GridLayout(2, 1));
        textDetailCol.setOpaque(false);
        textDetailCol.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 0));

        tempLabel = new JLabel("22°C");
        tempLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        tempLabel.setForeground(COLOR_TEXT_PRIMARY);
        textDetailCol.add(tempLabel);

        weatherDescLabel = new JLabel("Clear Sky");
        weatherDescLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        weatherDescLabel.setForeground(COLOR_TEXT_MUTED);
        textDetailCol.add(weatherDescLabel);

        detailsRow.add(textDetailCol, BorderLayout.CENTER);
        mainWeatherCard.add(detailsRow, mGbc);

        // Section 1 Right: 4 Metrics Grid
        JPanel metricsGrid = new JPanel(new GridLayout(2, 2, 12, 12));
        metricsGrid.setOpaque(false);

        apparentTempLabel = new JLabel("--");
        humidityLabel = new JLabel("--");
        windLabel = new JLabel("--");
        pressureLabel = new JLabel("--");

        metricsGrid.add(createMetricCard("Feels Like", apparentTempLabel, "🌡️"));
        metricsGrid.add(createMetricCard("Relative Humidity", humidityLabel, "💧"));
        metricsGrid.add(createMetricCard("Wind Intelligence", windLabel, "💨"));
        metricsGrid.add(createMetricCard("Barometric Pressure", pressureLabel, "⏲️"));

        // Position Section 1 Panels
        GridBagConstraints s1Gbc = new GridBagConstraints();
        s1Gbc.fill = GridBagConstraints.BOTH;
        s1Gbc.gridx = 0;
        s1Gbc.gridy = 0;
        s1Gbc.weightx = 0.45;
        s1Gbc.weighty = 1.0;
        s1Gbc.insets = new Insets(0, 0, 0, 12);
        section1.add(mainWeatherCard, s1Gbc);

        s1Gbc.gridx = 1;
        s1Gbc.weightx = 0.55;
        s1Gbc.insets = new Insets(0, 0, 0, 0);
        section1.add(metricsGrid, s1Gbc);

        // Section 1 constraints inside Main Content Panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weighty = 0.35;
        contentPanel.add(section1, gbc);

        // SECTION 2: Hourly Chart Panel
        hourlyChart = new HourlyTempChart();
        hourlyChart.setPreferredSize(new Dimension(800, 230));

        gbc.gridy = 1;
        gbc.weighty = 0.38;
        gbc.insets = new Insets(12, 0, 12, 0);
        contentPanel.add(hourlyChart, gbc);

        // SECTION 3: 7-Day Forecast Label & Row
        JPanel forecastSection = new JPanel(new BorderLayout(0, 6));
        forecastSection.setOpaque(false);

        JLabel forecastTitle = new JLabel("7-Day Weather Forecast");
        forecastTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        forecastTitle.setForeground(COLOR_TEXT_PRIMARY);
        forecastSection.add(forecastTitle, BorderLayout.NORTH);

        forecastContainer = new JPanel(new GridLayout(1, 7, 8, 0));
        forecastContainer.setOpaque(false);
        forecastContainer.setPreferredSize(new Dimension(800, 140));
        forecastSection.add(forecastContainer, BorderLayout.CENTER);

        gbc.gridy = 2;
        gbc.weighty = 0.27;
        gbc.insets = new Insets(0, 0, 0, 0);
        contentPanel.add(forecastSection, gbc);
    }

    private JPanel createMetricCard(String title, JLabel valLabel, String emoji) {
        RoundedPanel card = new RoundedPanel(16, COLOR_CARD_DARK, COLOR_BORDER_DARK);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        titleLbl.setForeground(COLOR_TEXT_MUTED);
        card.add(titleLbl, BorderLayout.NORTH);

        JPanel centerRow = new JPanel(new BorderLayout());
        centerRow.setOpaque(false);

        JLabel iconLbl = new JLabel(emoji);
        iconLbl.setFont(new Font("SansSerif", Font.PLAIN, 28));
        centerRow.add(iconLbl, BorderLayout.WEST);

        valLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        valLabel.setForeground(COLOR_TEXT_PRIMARY);
        valLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        centerRow.add(valLabel, BorderLayout.CENTER);

        card.add(centerRow, BorderLayout.CENTER);
        return card;
    }

    /**
     * Formats Celsius value according to active Fahrenheit setting.
     */
    private String formatTemp(double celsius) {
        if (isFahrenheit) {
            double f = celsius * 1.8 + 32;
            return String.format("%.1f°F", f);
        } else {
            return String.format("%.1f°C", celsius);
        }
    }

    /**
     * Formats Celsius value with integer-level precision (for forecast cards).
     */
    private String formatTempShort(double celsius) {
        if (isFahrenheit) {
            double f = celsius * 1.8 + 32;
            return String.format("%.0f°", f);
        } else {
            return String.format("%.0f°", celsius);
        }
    }

    private void performSearch() {
        String input = searchField.getText().trim();
        if (!input.isEmpty()) {
            loadWeatherAsync(input, false);
        }
    }

    private void setTemperatureUnit(boolean fahrenheit) {
        if (this.isFahrenheit == fahrenheit) return;
        this.isFahrenheit = fahrenheit;

        // Visual toggle refresh
        if (isFahrenheit) {
            fToggleBtn.setColors(COLOR_INDIGO, COLOR_INDIGO, COLOR_INDIGO);
            cToggleBtn.setColors(COLOR_BORDER_DARK, new Color(71, 85, 105), COLOR_BG_DARK);
        } else {
            cToggleBtn.setColors(COLOR_INDIGO, COLOR_INDIGO, COLOR_INDIGO);
            fToggleBtn.setColors(COLOR_BORDER_DARK, new Color(71, 85, 105), COLOR_BG_DARK);
        }

        // Re-populate values if data is loaded
        if (currentWeatherData != null) {
            updateUIWithWeatherData(currentWeatherData);
        }
    }

    private void loadWeatherAsync(final String cityQuery, final boolean autoDetect) {
        // Clear search text field if auto-detect or favorites selected
        if (autoDetect || cityQuery == null) {
            searchField.setText("");
        }

        stateCardLayout.show(stateContainerPanel, "LOADING");

        SwingWorker<WeatherData, Void> worker = new SwingWorker<>() {
            @Override
            protected WeatherData doInBackground() throws Exception {
                if (autoDetect) {
                    return weatherService.fetchWeatherByIp();
                } else {
                    return weatherService.fetchWeatherByCity(cityQuery);
                }
            }

            @Override
            protected void done() {
                try {
                    WeatherData data = get();
                    currentWeatherData = data;
                    updateUIWithWeatherData(data);
                    stateCardLayout.show(stateContainerPanel, "CONTENT");
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    String message = cause.getMessage();
                    if (message == null || message.trim().isEmpty()) {
                        message = "An unexpected network or parsing error occurred.";
                    }
                    errorMsgLabel.setText("<html><center>" + message + "</center></html>");
                    stateCardLayout.show(stateContainerPanel, "ERROR");
                }
            }
        };
        worker.execute();
    }

    private void updateUIWithWeatherData(WeatherData data) {
        // 1. Current Panel Info
        cityLabel.setText(data.getCityName());
        countryLabel.setText(data.getCountry().isEmpty() ? "Coordinates Location" : data.getCountry());
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy", Locale.ENGLISH);
        dateLabel.setText(LocalDateTime.now().format(dtf));

        weatherEmojiLabel.setText(data.getWeatherEmoji());
        weatherDescLabel.setText(data.getWeatherDescription());
        tempLabel.setText(formatTemp(data.getTemperature()));

        // 2. Metrics Info
        apparentTempLabel.setText(formatTemp(data.getApparentTemperature()));
        humidityLabel.setText(data.getHumidity() + " %");
        windLabel.setText(String.format("%.1f km/h %s", data.getWindSpeed(), data.getWindDirectionCardinal()));
        pressureLabel.setText(String.format("%.0f hPa", data.getPressure()));

        // 3. Update Custom Temperature Line Chart
        List<Double> temps = data.getHourlyTemps();
        if (isFahrenheit) {
            List<Double> fTemps = new java.util.ArrayList<>();
            for (double t : temps) {
                fTemps.add(t * 1.8 + 32);
            }
            hourlyChart.setData(fTemps, data.getHourlyTimes(), "°F");
        } else {
            hourlyChart.setData(temps, data.getHourlyTimes(), "°C");
        }

        // 4. Update 7-Day Cards List
        forecastContainer.removeAll();

        List<String> dates = data.getDailyTimes();
        List<Integer> codes = data.getDailyCodes();
        List<Double> maxTemps = data.getDailyMaxTemps();
        List<Double> minTemps = data.getDailyMinTemps();
        List<Double> rainProbs = data.getDailyRainProbs();

        int limit = Math.min(7, dates.size());
        for (int i = 0; i < limit; i++) {
            forecastContainer.add(createForecastCard(
                    dates.get(i),
                    codes.get(i),
                    maxTemps.get(i),
                    minTemps.get(i),
                    rainProbs.get(i),
                    i == 0 // highlight today
            ));
        }

        forecastContainer.revalidate();
        forecastContainer.repaint();
    }

    private JPanel createForecastCard(String dateStr, int weatherCode, double maxTemp, double minTemp, double rainProb, boolean isToday) {
        // Format date string to display short day name (e.g. "Mon")
        String dayName = "Mon";
        try {
            LocalDate date = LocalDate.parse(dateStr);
            dayName = date.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, Locale.ENGLISH);
            if (isToday) {
                dayName = "Today";
            }
        } catch (Exception e) {
            dayName = dateStr;
        }

        Color bg = isToday ? new Color(45, 55, 72) : COLOR_CARD_DARK;
        Color border = isToday ? COLOR_INDIGO : COLOR_BORDER_DARK;

        RoundedPanel card = new RoundedPanel(14, bg, border);
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // Day Name
        gbc.gridy = 0;
        JLabel dayLbl = new JLabel(dayName);
        dayLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        dayLbl.setForeground(isToday ? COLOR_CYAN : COLOR_TEXT_PRIMARY);
        dayLbl.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(dayLbl, gbc);

        // Emoji
        gbc.gridy = 1;
        gbc.insets = new Insets(4, 0, 4, 0);
        JLabel emojiLbl = new JLabel(WeatherData.getWeatherEmoji(weatherCode));
        emojiLbl.setFont(new Font("SansSerif", Font.PLAIN, 28));
        emojiLbl.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(emojiLbl, gbc);

        // Max / Min Temp Row
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        String tempText = String.format("%s / %s", formatTempShort(maxTemp), formatTempShort(minTemp));
        JLabel tempLbl = new JLabel(tempText);
        tempLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        tempLbl.setForeground(COLOR_TEXT_PRIMARY);
        tempLbl.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(tempLbl, gbc);

        // Rain Probability
        gbc.gridy = 3;
        gbc.insets = new Insets(4, 0, 0, 0);
        JLabel rainLbl = new JLabel(String.format("☔ %.0f%%", rainProb));
        rainLbl.setFont(new Font("SansSerif", Font.PLAIN, 9));
        rainLbl.setForeground(COLOR_TEXT_MUTED);
        rainLbl.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(rainLbl, gbc);

        return card;
    }
}
