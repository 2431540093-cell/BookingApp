package com.example.cinematicketbooking.model;

import java.io.Serializable;

/**
 * Model Movie — đại diện cho một bộ phim trong database
 */
public class Movie implements Serializable {
    private int id;            // ID trong DB
    private String title;
    private String genre;
    private float rating;
    private String duration;
    private String price;
    private int imageResId;
    private boolean isComingSoon;
    private String description;
    private String director;
    private String castList;

    // Constructor đầy đủ (dùng khi load từ DB)
    public Movie(int id, String title, String genre, float rating, String duration,
                 String price, int imageResId, boolean isComingSoon,
                 String description, String director, String castList) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.rating = rating;
        this.duration = duration;
        this.price = price;
        this.imageResId = imageResId;
        this.isComingSoon = isComingSoon;
        this.description = description;
        this.director = director;
        this.castList = castList;
    }

    // Constructor rút gọn (tương thích với code cũ)
    public Movie(String title, String genre, float rating, String duration,
                 String price, int imageResId, boolean isComingSoon) {
        this(0, title, genre, rating, duration, price, imageResId, isComingSoon, "", "", "");
    }

    public int getId()           { return id; }
    public String getTitle()     { return title; }
    public String getGenre()     { return genre; }
    public float getRating()     { return rating; }
    public String getDuration()  { return duration; }
    public String getPrice()     { return price; }
    public int getImageResId()   { return imageResId; }
    public boolean isComingSoon(){ return isComingSoon; }
    public String getDescription(){ return description; }
    public String getDirector()  { return director; }
    public String getCastList()  { return castList; }
}