package com.flightbooking.dao;

import com.flightbooking.database.DatabaseHelper;
import com.flightbooking.model.Booking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BookingDAO {

    public int createBooking(int userId, int flightId, double amount, String seatNumber, String passengerName, int passengerAge) {
        String insertBookingSql = "INSERT INTO bookings (user_id, flight_id, booking_date, status, total_amount, payment_status) VALUES (?, ?, ?, ?, ?, ?)";
        String updateSeatSql = "UPDATE seats SET status = 'BOOKED', passenger_name = ?, passenger_age = ?, booking_id = ? WHERE flight_id = ? AND seat_number = ? AND status = 'AVAILABLE'";
        String updateFlightSql = "UPDATE flights SET available_seats = available_seats - 1 WHERE id = ? AND available_seats > 0";

        Connection conn = null;
        try {
            conn = DatabaseHelper.getConnection();
            conn.setAutoCommit(false);

            // 1. Insert Booking
            int bookingId = -1;
            String todayStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            try (PreparedStatement psBooking = conn.prepareStatement(insertBookingSql, Statement.RETURN_GENERATED_KEYS)) {
                psBooking.setInt(1, userId);
                psBooking.setInt(2, flightId);
                psBooking.setString(3, todayStr);
                psBooking.setString(4, "CONFIRMED");
                psBooking.setDouble(5, amount);
                psBooking.setString(6, "PAID");
                psBooking.executeUpdate();

                try (ResultSet keys = psBooking.getGeneratedKeys()) {
                    if (keys.next()) {
                        bookingId = keys.getInt(1);
                    }
                }
            }

            if (bookingId == -1) {
                conn.rollback();
                return -1;
            }

            // 2. Reserve Seat
            try (PreparedStatement psSeat = conn.prepareStatement(updateSeatSql)) {
                psSeat.setString(1, passengerName);
                psSeat.setInt(2, passengerAge);
                psSeat.setInt(3, bookingId);
                psSeat.setInt(4, flightId);
                psSeat.setString(5, seatNumber);
                int seatUpdated = psSeat.executeUpdate();
                if (seatUpdated == 0) {
                    // Seat not available anymore or doesn't exist
                    conn.rollback();
                    return -1;
                }
            }

            // 3. Decrement available seats in Flight
            try (PreparedStatement psFlight = conn.prepareStatement(updateFlightSql)) {
                psFlight.setInt(1, flightId);
                int flightUpdated = psFlight.executeUpdate();
                if (flightUpdated == 0) {
                    // Flight full
                    conn.rollback();
                    return -1;
                }
            }

            conn.commit();
            return bookingId;

        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            }
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (Exception ex) { ex.printStackTrace(); }
            }
        }
        return -1;
    }

    public boolean cancelBooking(int bookingId) {
        String getBookingInfo = "SELECT flight_id, status FROM bookings WHERE id = ?";
        String updateBookingSql = "UPDATE bookings SET status = 'CANCELLED' WHERE id = ?";
        String updateSeatSql = "UPDATE seats SET status = 'AVAILABLE', passenger_name = NULL, passenger_age = NULL, booking_id = NULL WHERE booking_id = ?";
        String updateFlightSql = "UPDATE flights SET available_seats = available_seats + 1 WHERE id = ?";

        Connection conn = null;
        try {
            conn = DatabaseHelper.getConnection();
            conn.setAutoCommit(false);

            int flightId = -1;
            String status = "";

            // 1. Get booking info
            try (PreparedStatement psInfo = conn.prepareStatement(getBookingInfo)) {
                psInfo.setInt(1, bookingId);
                try (ResultSet rs = psInfo.executeQuery()) {
                    if (rs.next()) {
                        flightId = rs.getInt("flight_id");
                        status = rs.getString("status");
                    }
                }
            }

            if (flightId == -1 || "CANCELLED".equals(status)) {
                conn.rollback();
                return false;
            }

            // 2. Set booking status to CANCELLED
            try (PreparedStatement psBooking = conn.prepareStatement(updateBookingSql)) {
                psBooking.setInt(1, bookingId);
                psBooking.executeUpdate();
            }

            // 3. Release Seats
            try (PreparedStatement psSeat = conn.prepareStatement(updateSeatSql)) {
                psSeat.setInt(1, bookingId);
                psSeat.executeUpdate();
            }

            // 4. Increment available seats in Flight
            try (PreparedStatement psFlight = conn.prepareStatement(updateFlightSql)) {
                psFlight.setInt(1, flightId);
                psFlight.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            }
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (Exception ex) { ex.printStackTrace(); }
            }
        }
        return false;
    }

    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, f.flight_number, f.airline, f.departure_airport, f.destination_airport, f.departure_time, s.seat_number, s.passenger_name, s.passenger_age " +
                     "FROM bookings b " +
                     "JOIN flights f ON b.flight_id = f.id " +
                     "JOIN seats s ON s.booking_id = b.id " +
                     "WHERE b.user_id = ? " +
                     "ORDER BY b.booking_date DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToBooking(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, f.flight_number, f.airline, f.departure_airport, f.destination_airport, f.departure_time, s.seat_number, s.passenger_name, s.passenger_age " +
                     "FROM bookings b " +
                     "JOIN flights f ON b.flight_id = f.id " +
                     "JOIN seats s ON s.booking_id = b.id " +
                     "ORDER BY b.booking_date DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToBooking(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public Booking getBookingById(int id) {
        String sql = "SELECT b.*, f.flight_number, f.airline, f.departure_airport, f.destination_airport, f.departure_time, s.seat_number, s.passenger_name, s.passenger_age " +
                     "FROM bookings b " +
                     "JOIN flights f ON b.flight_id = f.id " +
                     "JOIN seats s ON s.booking_id = b.id " +
                     "WHERE b.id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBooking(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private Booking mapRowToBooking(ResultSet rs) throws Exception {
        Booking b = new Booking(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getInt("flight_id"),
            rs.getString("booking_date"),
            rs.getString("status"),
            rs.getDouble("total_amount"),
            rs.getString("payment_status")
        );
        b.setFlightNumber(rs.getString("flight_number"));
        b.setAirline(rs.getString("airline"));
        b.setDepartureAirport(rs.getString("departure_airport"));
        b.setDestinationAirport(rs.getString("destination_airport"));
        b.setDepartureTime(rs.getString("departure_time"));
        b.setSeatNumber(rs.getString("seat_number"));
        b.setPassengerName(rs.getString("passenger_name"));
        b.setPassengerAge(rs.getInt("passenger_age"));
        return b;
    }
}
