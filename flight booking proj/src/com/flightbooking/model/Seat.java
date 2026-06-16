package com.flightbooking.model;

public class Seat {
    private int id;
    private int flightId;
    private String seatNumber;
    private String status; // 'AVAILABLE', 'RESERVED', 'BOOKED'
    private String passengerName;
    private int passengerAge;
    private Integer bookingId; // Nullable

    public Seat() {}

    public Seat(int id, int flightId, String seatNumber, String status, String passengerName, int passengerAge, Integer bookingId) {
        this.id = id;
        this.flightId = flightId;
        this.seatNumber = seatNumber;
        this.status = status;
        this.passengerName = passengerName;
        this.passengerAge = passengerAge;
        this.bookingId = bookingId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFlightId() { return flightId; }
    public void setFlightId(int flightId) { this.flightId = flightId; }

    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public int getPassengerAge() { return passengerAge; }
    public void setPassengerAge(int passengerAge) { this.passengerAge = passengerAge; }

    public Integer getBookingId() { return bookingId; }
    public void setBookingId(Integer bookingId) { this.bookingId = bookingId; }
}
