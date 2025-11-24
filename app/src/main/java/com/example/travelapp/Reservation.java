package com.example.travelapp;

import java.util.Date;

public class Reservation {
    private String id;  // ID auto de Firestore
    private String userId;
    private String hotelId;
    private String hotelName;
    private Date arrivalDate;
    private Date departureDate;
    private int numPeople;
    private double totalPrice;
    private long timestamp;

    public Reservation() {}  // Pour Firestore

    // Constructeur
    public Reservation(String userId, String hotelId, String hotelName, Date arrivalDate, Date departureDate, int numPeople, double totalPrice) {
        this.userId = userId;
        this.hotelId = hotelId;
        this.hotelName = hotelName;
        this.arrivalDate = arrivalDate;
        this.departureDate = departureDate;
        this.numPeople = numPeople;
        this.totalPrice = totalPrice;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters/Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getHotelId() { return hotelId; }
    public void setHotelId(String hotelId) { this.hotelId = hotelId; }

    public String getHotelName() { return hotelName; }
    public void setHotelName(String hotelName) { this.hotelName = hotelName; }

    public Date getArrivalDate() { return arrivalDate; }
    public void setArrivalDate(Date arrivalDate) { this.arrivalDate = arrivalDate; }

    public Date getDepartureDate() { return departureDate; }
    public void setDepartureDate(Date departureDate) { this.departureDate = departureDate; }

    public int getNumPeople() { return numPeople; }
    public void setNumPeople(int numPeople) { this.numPeople = numPeople; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}