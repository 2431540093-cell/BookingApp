package com.example.cinematicketbooking.model;

import java.io.Serializable;

public class Showtime implements Serializable {
    private int id;
    private int movieId;
    private String timeString;

    public Showtime(int id, int movieId, String timeString) {
        this.id = id;
        this.movieId = movieId;
        this.timeString = timeString;
    }

    public int getId() { return id; }
    public int getMovieId() { return movieId; }
    public String getTimeString() { return timeString; }
}
