package com.example.firebasetest;

public class Movie {
    private String id;
    private String title;
    private String imageUrl;
    private String genre;
    private String duration;
    private double rating;
    private String description;

    public Movie() {} // Required for Firestore

    public Movie(String id, String title, String imageUrl, String genre, String duration, double rating) {
        this.id = id;
        this.title = title;
        this.imageUrl = imageUrl;
        this.genre = genre;
        this.duration = duration;
        this.rating = rating;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public String getImageUrl() { return imageUrl; }
    public String getGenre() { return genre; }
    public String getDuration() { return duration; }
    public double getRating() { return rating; }
    public String getDescription() { return description; }
}
