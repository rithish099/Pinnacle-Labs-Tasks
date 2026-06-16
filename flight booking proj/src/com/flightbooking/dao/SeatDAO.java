package com.flightbooking.dao;

import com.flightbooking.database.DatabaseHelper;
import com.flightbooking.model.Seat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class SeatDAO {

    public List<Seat> getSeatsByFlightId(int flightId) {
        List<Seat> list = new ArrayList<>();
        String sql = "SELECT * FROM seats WHERE flight_id = ? ORDER BY seat_number ASC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, flightId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToSeat(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean reserveSeat(int flightId, String seatNumber, String passengerName, int passengerAge, int bookingId) {
        String sql = "UPDATE seats SET status = 'BOOKED', passenger_name = ?, passenger_age = ?, booking_id = ? WHERE flight_id = ? AND seat_number = ? AND status = 'AVAILABLE'";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passengerName);
            ps.setInt(2, passengerAge);
            ps.setInt(3, bookingId);
            ps.setInt(4, flightId);
            ps.setString(5, seatNumber);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean releaseSeatsByBookingId(int bookingId) {
        String sql = "UPDATE seats SET status = 'AVAILABLE', passenger_name = NULL, passenger_age = NULL, booking_id = NULL WHERE booking_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private Seat mapRowToSeat(ResultSet rs) throws Exception {
        int bookingIdVal = rs.getInt("booking_id");
        Integer bookingId = rs.wasNull() ? null : bookingIdVal;

        return new Seat(
            rs.getInt("id"),
            rs.getInt("flight_id"),
            rs.getString("seat_number"),
            rs.getString("status"),
            rs.getString("passenger_name"),
            rs.getInt("passenger_age"),
            bookingId
        );
    }
}
