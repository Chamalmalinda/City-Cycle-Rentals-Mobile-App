package com.example.ccr;

public class RentalHistoryItem {
    private String bikeModel;
    private String reservationTime;
    private String pricing;

    public RentalHistoryItem(String bikeModel, String reservationTime, String pricing) {
        this.bikeModel = bikeModel;
        this.reservationTime = reservationTime;
        this.pricing = pricing;
    }

    public String getBikeModel() {
        return bikeModel;
    }

    public String getReservationTime() {
        return reservationTime;
    }

    public String getPricing() {
        return pricing;
    }
}