package com.flightbooking.dao;

import com.flightbooking.database.DatabaseHelper;
import com.flightbooking.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PaymentDAO {

    public boolean createPayment(Payment payment) {
        String sql = "INSERT INTO payments (booking_id, amount, payment_date, transaction_id, payment_method, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payment.getBookingId());
            ps.setDouble(2, payment.getAmount());
            
            String payDate = payment.getPaymentDate();
            if (payDate == null || payDate.isEmpty()) {
                payDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            }
            ps.setString(3, payDate);
            ps.setString(4, payment.getTransactionId());
            ps.setString(5, payment.getPaymentMethod());
            ps.setString(6, payment.getStatus());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
