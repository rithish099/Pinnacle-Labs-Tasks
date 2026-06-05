package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Model class containing current weather information and hourly/daily forecasts.
 */
public class WeatherData {
    private String cityName = "Unknown Location";
    private String country = "";
    private double latitude;
    private double longitude;

    // Current weather
    private double temperature;
    private double apparentTemperature;
    private int humidity;
    private double precipitation;
    private int weatherCode;
    private double pressure;
    private double windSpeed;
    private double windDirection;

    // Hourly forecast (for line chart)
    private List<String> hourlyTimes = new ArrayList<>();
    private List<Double> hourlyTemps = new ArrayList<>();
    private List<Integer> hourlyCodes = new ArrayList<>();

    // Daily forecast (for 7-day view)
    private List<String> dailyTimes = new ArrayList<>();
    private List<Integer> dailyCodes = new ArrayList<>();
    private List<Double> dailyMaxTemps = new ArrayList<>();
    private List<Double> dailyMinTemps = new ArrayList<>();
    private List<Double> dailyRainProbs = new ArrayList<>();

    // Getters and Setters
    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public double getApparentTemperature() { return apparentTemperature; }
    public void setApparentTemperature(double apparentTemperature) { this.apparentTemperature = apparentTemperature; }

    public int getHumidity() { return humidity; }
    public void setHumidity(int humidity) { this.humidity = humidity; }

    public double getPrecipitation() { return precipitation; }
    public void setPrecipitation(double precipitation) { this.precipitation = precipitation; }

    public int getWeatherCode() { return weatherCode; }
    public void setWeatherCode(int weatherCode) { this.weatherCode = weatherCode; }

    public double getPressure() { return pressure; }
    public void setPressure(double pressure) { this.pressure = pressure; }

    public double getWindSpeed() { return windSpeed; }
    public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }

    public double getWindDirection() { return windDirection; }
    public void setWindDirection(double windDirection) { this.windDirection = windDirection; }

    public List<String> getHourlyTimes() { return hourlyTimes; }
    public void setHourlyTimes(List<String> hourlyTimes) { this.hourlyTimes = hourlyTimes; }

    public List<Double> getHourlyTemps() { return hourlyTemps; }
    public void setHourlyTemps(List<Double> hourlyTemps) { this.hourlyTemps = hourlyTemps; }

    public List<Integer> getHourlyCodes() { return hourlyCodes; }
    public void setHourlyCodes(List<Integer> hourlyCodes) { this.hourlyCodes = hourlyCodes; }

    public List<String> getDailyTimes() { return dailyTimes; }
    public void setDailyTimes(List<String> dailyTimes) { this.dailyTimes = dailyTimes; }

    public List<Integer> getDailyCodes() { return dailyCodes; }
    public void setDailyCodes(List<Integer> dailyCodes) { this.dailyCodes = dailyCodes; }

    public List<Double> getDailyMaxTemps() { return dailyMaxTemps; }
    public void setDailyMaxTemps(List<Double> dailyMaxTemps) { this.dailyMaxTemps = dailyMaxTemps; }

    public List<Double> getDailyMinTemps() { return dailyMinTemps; }
    public void setDailyMinTemps(List<Double> dailyMinTemps) { this.dailyMinTemps = dailyMinTemps; }

    public List<Double> getDailyRainProbs() { return dailyRainProbs; }
    public void setDailyRainProbs(List<Double> dailyRainProbs) { this.dailyRainProbs = dailyRainProbs; }

    // Helpers
    public String getWeatherDescription() {
        return getWeatherDescription(this.weatherCode);
    }

    public String getWeatherEmoji() {
        return getWeatherEmoji(this.weatherCode);
    }

    public String getWindDirectionCardinal() {
        return getWindDirectionCardinal(this.windDirection);
    }

    public static String getWeatherDescription(int code) {
        switch (code) {
            case 0: return "Clear sky";
            case 1: return "Mainly clear";
            case 2: return "Partly cloudy";
            case 3: return "Overcast";
            case 45: return "Fog";
            case 48: return "Depositing rime fog";
            case 51: return "Light drizzle";
            case 53: return "Moderate drizzle";
            case 55: return "Dense drizzle";
            case 56: return "Light freezing drizzle";
            case 57: return "Dense freezing drizzle";
            case 61: return "Slight rain";
            case 63: return "Moderate rain";
            case 65: return "Heavy rain";
            case 66: return "Light freezing rain";
            case 67: return "Heavy freezing rain";
            case 71: return "Slight snow fall";
            case 73: return "Moderate snow fall";
            case 75: return "Heavy snow fall";
            case 77: return "Snow grains";
            case 80: return "Slight rain showers";
            case 81: return "Moderate rain showers";
            case 82: return "Violent rain showers";
            case 85: return "Slight snow showers";
            case 86: return "Heavy snow showers";
            case 95: return "Thunderstorm";
            case 96: return "Thunderstorm with slight hail";
            case 99: return "Thunderstorm with heavy hail";
            default: return "Unknown weather";
        }
    }

    public static String getWeatherEmoji(int code) {
        switch (code) {
            case 0: return "☀️"; // Sun
            case 1: return "🌤️"; // Sun with cloud
            case 2: return "⛅"; // Sun and cloud
            case 3: return "☁️"; // Cloud
            case 45: case 48: return "🌫️"; // Fog
            case 51: case 53: case 55: return "🌧️"; // Drizzle
            case 56: case 57: return "❄️"; // Freezing drizzle
            case 61: case 63: case 65: return "🌧️"; // Rain
            case 66: case 67: return "❄️"; // Freezing rain
            case 71: case 73: case 75: case 77: return "❄️"; // Snow
            case 80: case 81: case 82: return "🌦️"; // Showers
            case 85: case 86: return "❄️"; // Snow showers
            case 95: case 96: case 99: return "⛈️"; // Thunderstorm
            default: return "🌡️";
        }
    }

    public static String getWindDirectionCardinal(double degree) {
        String[] directions = {"N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"};
        int val = (int) Math.round(((degree % 360) / 22.5));
        return directions[val % 16];
    }
}
