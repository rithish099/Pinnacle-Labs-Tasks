package service;

import model.WeatherData;
import util.JsonParser;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service to interact with Weather API, Geocoding API, and IP Geolocation API.
 */
public class WeatherService {
    private final HttpClient client;

    public WeatherService() {
        this.client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.ALWAYS)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Automatically detects user's location via IP geolocation and fetches weather.
     */
    public WeatherData fetchWeatherByIp() throws Exception {
        Map<String, Object> geoData = null;
        String cityName = "Unknown City";
        String countryName = "";
        double lat = 0.0;
        double lon = 0.0;

        // Try IP-API first (HTTP, free)
        try {
            String response = makeGetRequest("http://ip-api.com/json/");
            Object parsed = JsonParser.parse(response);
            if (parsed instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) parsed;
                if ("success".equals(map.get("status"))) {
                    geoData = map;
                    cityName = (String) map.get("city");
                    countryName = (String) map.get("country");
                    lat = asDouble(map.get("lat"));
                    lon = asDouble(map.get("lon"));
                }
            }
        } catch (Exception e) {
            System.err.println("Primary IP geolocation failed, trying fallback: " + e.getMessage());
        }

        // Fallback to ipapi.co (HTTPS, free tier)
        if (geoData == null) {
            try {
                String response = makeGetRequest("https://ipapi.co/json/");
                Object parsed = JsonParser.parse(response);
                if (parsed instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> map = (Map<String, Object>) parsed;
                    if (map.containsKey("latitude") && map.containsKey("longitude")) {
                        geoData = map;
                        cityName = (String) map.get("city");
                        countryName = (String) map.get("country_name");
                        lat = asDouble(map.get("latitude"));
                        lon = asDouble(map.get("longitude"));
                    }
                }
            } catch (Exception e) {
                System.err.println("Fallback IP geolocation failed: " + e.getMessage());
                throw new Exception("Unable to auto-detect location. Please check your internet connection.");
            }
        }

        if (geoData == null) {
            throw new Exception("Unable to auto-detect location.");
        }

        return fetchWeatherForLocation(lat, lon, cityName, countryName);
    }

    /**
     * Resolves a city name using Open-Meteo's geocoding API, then fetches its weather.
     */
    public WeatherData fetchWeatherByCity(String cityName) throws Exception {
        if (cityName == null || cityName.trim().isEmpty()) {
            throw new IllegalArgumentException("City name cannot be empty.");
        }

        String encodedCity = URLEncoder.encode(cityName.trim(), StandardCharsets.UTF_8);
        String url = "https://geocoding-api.open-meteo.com/v1/search?name=" + encodedCity + "&count=1&language=en&format=json";

        String response = makeGetRequest(url);
        Object parsed = JsonParser.parse(response);
        if (!(parsed instanceof Map)) {
            throw new Exception("Invalid geocoding response format.");
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> root = (Map<String, Object>) parsed;
        Object resultsObj = root.get("results");
        if (!(resultsObj instanceof List) || ((List<?>) resultsObj).isEmpty()) {
            throw new Exception("City not found: " + cityName);
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> firstResult = (Map<String, Object>) ((List<?>) resultsObj).get(0);
        double lat = asDouble(firstResult.get("latitude"));
        double lon = asDouble(firstResult.get("longitude"));
        String resolvedName = (String) firstResult.get("name");
        String country = (String) firstResult.get("country");

        return fetchWeatherForLocation(lat, lon, resolvedName, country != null ? country : "");
    }

    /**
     * Fetches current weather, hourly forecast, and daily forecast for a coordinate pair.
     */
    public WeatherData fetchWeatherForLocation(double lat, double lon, String cityName, String country) throws Exception {
        String url = String.format(
                "https://api.open-meteo.com/v1/forecast?latitude=%.6f&longitude=%.6f" +
                "&current=temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,pressure_msl,wind_speed_10m,wind_direction_10m" +
                "&hourly=temperature_2m,weather_code" +
                "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,wind_speed_10m_max" +
                "&timezone=auto",
                lat, lon
        );

        String response = makeGetRequest(url);
        Object parsed = JsonParser.parse(response);
        if (!(parsed instanceof Map)) {
            throw new Exception("Invalid weather forecast response format.");
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> root = (Map<String, Object>) parsed;
        WeatherData data = new WeatherData();
        data.setLatitude(lat);
        data.setLongitude(lon);
        data.setCityName(cityName);
        data.setCountry(country);

        // Parse current weather
        @SuppressWarnings("unchecked")
        Map<String, Object> currentMap = (Map<String, Object>) root.get("current");
        if (currentMap != null) {
            data.setTemperature(asDouble(currentMap.get("temperature_2m")));
            data.setApparentTemperature(asDouble(currentMap.get("apparent_temperature")));
            data.setHumidity(asInt(currentMap.get("relative_humidity_2m")));
            data.setPrecipitation(asDouble(currentMap.get("precipitation")));
            data.setWeatherCode(asInt(currentMap.get("weather_code")));
            data.setPressure(asDouble(currentMap.get("pressure_msl")));
            data.setWindSpeed(asDouble(currentMap.get("wind_speed_10m")));
            data.setWindDirection(asDouble(currentMap.get("wind_direction_10m")));
        }

        // Parse hourly forecast
        @SuppressWarnings("unchecked")
        Map<String, Object> hourlyMap = (Map<String, Object>) root.get("hourly");
        if (hourlyMap != null) {
            data.setHourlyTimes(asListString(hourlyMap.get("time")));
            data.setHourlyTemps(asListDouble(hourlyMap.get("temperature_2m")));
            data.setHourlyCodes(asListInt(hourlyMap.get("weather_code")));
        }

        // Parse daily forecast
        @SuppressWarnings("unchecked")
        Map<String, Object> dailyMap = (Map<String, Object>) root.get("daily");
        if (dailyMap != null) {
            data.setDailyTimes(asListString(dailyMap.get("time")));
            data.setDailyCodes(asListInt(dailyMap.get("weather_code")));
            data.setDailyMaxTemps(asListDouble(dailyMap.get("temperature_2m_max")));
            data.setDailyMinTemps(asListDouble(dailyMap.get("temperature_2m_min")));
            data.setDailyRainProbs(asListDouble(dailyMap.get("precipitation_probability_max")));
        }

        return data;
    }

    private String makeGetRequest(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new Exception("HTTP request failed with status: " + response.statusCode());
        }
        return response.body();
    }

    // Safe parsing helpers for numbers and lists
    private static double asDouble(Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).doubleValue();
        }
        return 0.0;
    }

    private static int asInt(Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).intValue();
        }
        return 0;
    }

    private static List<String> asListString(Object obj) {
        List<String> result = new ArrayList<>();
        if (obj instanceof List) {
            for (Object item : (List<?>) obj) {
                result.add(item != null ? item.toString() : "");
            }
        }
        return result;
    }

    private static List<Double> asListDouble(Object obj) {
        List<Double> result = new ArrayList<>();
        if (obj instanceof List) {
            for (Object item : (List<?>) obj) {
                result.add(asDouble(item));
            }
        }
        return result;
    }

    private static List<Integer> asListInt(Object obj) {
        List<Integer> result = new ArrayList<>();
        if (obj instanceof List) {
            for (Object item : (List<?>) obj) {
                result.add(asInt(item));
            }
        }
        return result;
    }
}
