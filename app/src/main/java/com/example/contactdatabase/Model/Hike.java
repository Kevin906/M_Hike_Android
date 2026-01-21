package com.example.contactdatabase.Model;

public class Hike {
    private long id;
    private String name;
    private String location;
    private String date;
    private String parking;
    private String length;
    private String difficulty;
    private String description;
    private String estTime;
    private String contactPhone;

    public Hike() {}

    // getters and setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getParking() { return parking; }
    public void setParking  (String parking) { this.parking = parking; }

    public String getLength() { return length; }
    public void setLength(String length) { this.length = length; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getDescription() { return description == null ? "" : description; }
    public void setDescription(String description) { this.description = description; }

    public String getEstTime() { return estTime == null ? "" : estTime; }
    public void setEstTime(String estTime) { this.estTime = estTime; }

    public String getContactPhone() { return contactPhone == null ? "" : contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
}
