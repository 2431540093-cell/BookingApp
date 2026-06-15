package com.example.cinematicketbooking.model;

import java.io.Serializable;

public class Booking implements Serializable {
    private int id;
    private int userId;
    private int movieId;
    private String movieTitle;
    private String seats;
    private String bookingDate;
    private String showTime;
    private int totalPrice;

    public Booking(int id, int userId, int movieId, String movieTitle, String seats, String bookingDate, String showTime, int totalPrice) {
        this.id = id;
        this.userId = userId;
        this.movieId = movieId;
        this.movieTitle = movieTitle;
        this.seats = seats;
        this.bookingDate = bookingDate;
        this.showTime = showTime;
        this.totalPrice = totalPrice;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getMovieId() { return movieId; }
    public String getMovieTitle() { return movieTitle; }
    public String getSeats() { return seats; }
    public String getBookingDate() { return bookingDate; }
    public String getShowTime() { return showTime; }
    public int getTotalPrice() { return totalPrice; }
}
