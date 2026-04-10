package com.example.firebasetest;

public class Ticket {
    private String id;
    private String userId;
    private String movieId;
    private String movieTitle;
    private String showtime;
    private int seatCount;
    private long timestamp;

    public Ticket() {} // Required for Firestore

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public String getMovieId() { return movieId; }
    public String getMovieTitle() { return movieTitle; }
    public String getShowtime() { return showtime; }
    public int getSeatCount() { return seatCount; }
    public long getTimestamp() { return timestamp; }
}
