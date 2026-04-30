package com.example.cinefast;

import java.util.ArrayList;

public class BookingModel {

    public String movieName;
    public ArrayList<Integer> seats;
    public int totalPrice;
    public String dateTime;
    public String bookingId;

    public BookingModel() {}

    public BookingModel(String movieName,
                        ArrayList<Integer> seats,
                        int totalPrice,
                        String dateTime,
                        String bookingId) {
        this.movieName = movieName;
        this.seats = seats;
        this.totalPrice = totalPrice;
        this.dateTime = dateTime;
        this.bookingId=bookingId;
    }
}
