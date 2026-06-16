package com.flightbooking.dao;

import com.flightbooking.database.DatabaseHelper;
import com.flightbooking.model.Flight;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FlightDAO {

    public List<Flight> getAllFlights() {
        List<Flight> list = new ArrayList<>();
        String sql = "SELECT * FROM flights ORDER BY departure_time ASC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToFlight(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Flight> searchFlights(String departure, String destination, String departureDate) {
        List<Flight> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM flights WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (departure != null && !departure.trim().isEmpty()) {
            sql.append(" AND departure_airport LIKE ?");
            params.add("%" + departure.trim() + "%");
        }
        if (destination != null && !destination.trim().isEmpty()) {
            sql.append(" AND destination_airport LIKE ?");
            params.add("%" + destination.trim() + "%");
        }
        if (departureDate != null && !departureDate.trim().isEmpty()) {
            sql.append(" AND departure_time LIKE ?");
            params.add(departureDate.trim() + "%"); // Matches date starting with YYYY-MM-DD
        }

        sql.append(" ORDER BY departure_time ASC");

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToFlight(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public Flight getFlightById(int id) {
        String sql = "SELECT * FROM flights WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToFlight(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addFlight(Flight flight) {
        String sql = "INSERT INTO flights (flight_number, airline, departure_airport, destination_airport, departure_time, arrival_time, price, total_seats, available_seats) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, flight.getFlightNumber());
            ps.setString(2, flight.getAirline());
            ps.setString(3, flight.getDepartureAirport());
            ps.setString(4, flight.getDestinationAirport());
            ps.setString(5, flight.getDepartureTime());
            ps.setString(6, flight.getArrivalTime());
            ps.setDouble(7, flight.getPrice());
            ps.setInt(8, flight.getTotalSeats());
            ps.setInt(9, flight.getTotalSeats()); // Available = Total at start

            int affected = ps.executeUpdate();
            if (affected > 0) {
                int flightId = -1;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        flightId = keys.getInt(1);
                    }
                }
                // Generate default seats for the flight
                if (flightId != -1) {
                    generateSeatsForFlight(conn, flightId, flight.getTotalSeats());
                }
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private void generateSeatsForFlight(Connection conn, int flightId, int totalSeats) throws Exception {
        String insertSeat = "INSERT INTO seats (flight_id, seat_number, status) VALUES (?, ?, ?)";
        // Simple logic to distribute seats (6 per row, like A-F)
        int rows = (int) Math.ceil((double) totalSeats / 6);
        try (PreparedStatement psSeat = conn.prepareStatement(insertSeat)) {
            int seatCount = 0;
            for (int row = 1; row <= rows; row++) {
                for (char col = 'A'; col <= 'F'; col++) {
                    if (seatCount >= totalSeats) break;
                    String seatNo = row + String.valueOf(col);
                    psSeat.setInt(1, flightId);
                    psSeat.setString(2, seatNo);
                    psSeat.setString(3, "AVAILABLE");
                    psSeat.addBatch();
                    seatCount++;
                }
            }
            psSeat.executeBatch();
        }
    }

    public boolean deleteFlight(int id) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Delete associated seats
                try (PreparedStatement psSeats = conn.prepareStatement("DELETE FROM seats WHERE flight_id = ?")) {
                    psSeats.setInt(1, id);
                    psSeats.executeUpdate();
                }
                // 2. Delete flight
                try (PreparedStatement psFlight = conn.prepareStatement("DELETE FROM flights WHERE id = ?")) {
                    psFlight.setInt(1, id);
                    psFlight.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateAvailableSeats(int flightId, int change) {
        String sql = "UPDATE flights SET available_seats = available_seats + ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, change);
            ps.setInt(2, flightId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private Flight mapRowToFlight(ResultSet rs) throws Exception {
        return new Flight(
            rs.getInt("id"),
            rs.getString("flight_number"),
            rs.getString("airline"),
            rs.getString("departure_airport"),
            rs.getString("destination_airport"),
            rs.getString("departure_time"),
            rs.getString("arrival_time"),
            rs.getDouble("price"),
            rs.getInt("total_seats"),
            rs.getInt("available_seats")
        );
    }
}
