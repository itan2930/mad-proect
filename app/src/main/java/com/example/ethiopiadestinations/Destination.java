package com.example.ethiopiadestinations;

public class Destination {
    private String title;
    private String description;
    private String latitude;
    private String longitude;
    private int imageResId; // Added field to store the drawable resource ID

    // Updated constructor to accept the image resource ID
    public Destination(String title, String description, String latitude, String longitude, int imageResId) {
        this.title = title;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
        this.imageResId = imageResId;
    }

    // New getter method for the adapter to load the image
    public int getImageResId() {
        return imageResId;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLatitude() { return latitude; }
    public String getLongitude() { return longitude; }
}