package com.flightbooking.database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:sqlite:flights.db";

    static {
        try {
            // Force load SQLite JDBC Driver
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found. Add it to classpath.");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            // 1. Users Table
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE NOT NULL," +
                    "password TEXT NOT NULL," +
                    "role TEXT NOT NULL," + // 'ADMIN' or 'USER'
                    "full_name TEXT NOT NULL," +
                    "email TEXT," +
                    "phone TEXT" +
                    ")");

            // 2. Flights Table
            stmt.execute("CREATE TABLE IF NOT EXISTS flights (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "flight_number TEXT UNIQUE NOT NULL," +
                    "airline TEXT NOT NULL," +
                    "departure_airport TEXT NOT NULL," +
                    "destination_airport TEXT NOT NULL," +
                    "departure_time TEXT NOT NULL," + // YYYY-MM-DD HH:MM
                    "arrival_time TEXT NOT NULL," +
                    "price REAL NOT NULL," +
                    "total_seats INTEGER NOT NULL," +
                    "available_seats INTEGER NOT NULL" +
                    ")");

            // 3. Bookings Table
            stmt.execute("CREATE TABLE IF NOT EXISTS bookings (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER NOT NULL," +
                    "flight_id INTEGER NOT NULL," +
                    "booking_date TEXT NOT NULL," +
                    "status TEXT NOT NULL," + // 'CONFIRMED', 'CANCELLED'
                    "total_amount REAL NOT NULL," +
                    "payment_status TEXT NOT NULL," + // 'PENDING', 'PAID'
                    "FOREIGN KEY(user_id) REFERENCES users(id)," +
                    "FOREIGN KEY(flight_id) REFERENCES flights(id)" +
                    ")");

            // 4. Seats Table
            stmt.execute("CREATE TABLE IF NOT EXISTS seats (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "flight_id INTEGER NOT NULL," +
                    "seat_number TEXT NOT NULL," + // e.g., '1A', '12F'
                    "status TEXT NOT NULL," + // 'AVAILABLE', 'RESERVED', 'BOOKED'
                    "passenger_name TEXT," +
                    "passenger_age INTEGER," +
                    "booking_id INTEGER," +
                    "FOREIGN KEY(flight_id) REFERENCES flights(id)," +
                    "FOREIGN KEY(booking_id) REFERENCES bookings(id)," +
                    "UNIQUE(flight_id, seat_number)" +
                    ")");

            // 5. Payments Table
            stmt.execute("CREATE TABLE IF NOT EXISTS payments (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "booking_id INTEGER NOT NULL," +
                    "amount REAL NOT NULL," +
                    "payment_date TEXT NOT NULL," +
                    "transaction_id TEXT UNIQUE NOT NULL," +
                    "payment_method TEXT NOT NULL," +
                    "status TEXT NOT NULL," + // 'SUCCESS', 'FAILED'
                    "FOREIGN KEY(booking_id) REFERENCES bookings(id)" +
                    ")");

            seedInitialData(conn);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void seedInitialData(Connection conn) throws Exception {
        // Seed admin user if it doesn't exist
        String checkUserSql = "SELECT COUNT(*) FROM users";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(checkUserSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                // Seed Admin
                String insertAdmin = "INSERT INTO users (username, password, role, full_name, email, phone) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertAdmin)) {
                    ps.setString(1, "admin");
                    ps.setString(2, hashPassword("admin123"));
                    ps.setString(3, "ADMIN");
                    ps.setString(4, "System Administrator");
                    ps.setString(5, "admin@flightbooking.com");
                    ps.setString(6, "1-800-555-0199");
                    ps.executeUpdate();
                }

                // Seed Default Customer
                String insertCustomer = "INSERT INTO users (username, password, role, full_name, email, phone) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertCustomer)) {
                    ps.setString(1, "passenger");
                    ps.setString(2, hashPassword("password123"));
                    ps.setString(3, "USER");
                    ps.setString(4, "John Doe");
                    ps.setString(5, "johndoe@example.com");
                    ps.setString(6, "+1-555-0143");
                    ps.executeUpdate();
                }

                // Seed Flights
                String insertFlight = "INSERT INTO flights (flight_number, airline, departure_airport, destination_airport, departure_time, arrival_time, price, total_seats, available_seats) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                String[][] flightsData = {
                    {"AA-101", "American Airlines", "JFK (New York)", "LHR (London)", "2026-06-20 08:30", "2026-06-20 20:45", "650.00", "60", "60"},
                    {"DL-202", "Delta Air Lines", "LAX (Los Angeles)", "JFK (New York)", "2026-06-21 10:15", "2026-06-21 18:30", "320.00", "60", "60"},
                    {"UA-303", "United Airlines", "ORD (Chicago)", "MIA (Miami)", "2026-06-22 14:00", "2026-06-22 17:15", "180.00", "60", "60"},
                    {"BA-404", "British Airways", "LHR (London)", "LAX (Los Angeles)", "2026-06-23 11:30", "2026-06-23 15:00", "780.00", "60", "60"},
                    {"LH-505", "Lufthansa", "FRA (Frankfurt)", "ORD (Chicago)", "2026-06-24 09:45", "2026-06-24 12:30", "590.00", "60", "60"}
                };

                for (String[] flight : flightsData) {
                    int flightId = -1;
                    try (PreparedStatement ps = conn.prepareStatement(insertFlight, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setString(1, flight[0]);
                        ps.setString(2, flight[1]);
                        ps.setString(3, flight[2]);
                        ps.setString(4, flight[3]);
                        ps.setString(5, flight[4]);
                        ps.setString(6, flight[5]);
                        ps.setDouble(7, Double.parseDouble(flight[6]));
                        ps.setInt(8, Integer.parseInt(flight[7]));
                        ps.setInt(9, Integer.parseInt(flight[8]));
                        ps.executeUpdate();

                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) {
                                flightId = keys.getInt(1);
                            }
                        }
                    }

                    // Seed seats for the newly created flight (60 seats: rows 1 to 10, seats A to F)
                    if (flightId != -1) {
                        String insertSeat = "INSERT INTO seats (flight_id, seat_number, status) VALUES (?, ?, ?)";
                        try (PreparedStatement psSeat = conn.prepareStatement(insertSeat)) {
                            for (int row = 1; row <= 10; row++) {
                                for (char col = 'A'; col <= 'F'; col++) {
                                    String seatNo = row + String.valueOf(col);
                                    psSeat.setInt(1, flightId);
                                    psSeat.setString(2, seatNo);
                                    psSeat.setString(3, "AVAILABLE");
                                    psSeat.addBatch();
                                }
                            }
                            psSeat.executeBatch();
                        }
                    }
                }
            }
        }
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
