package com.example.contactdatabase.Model;

public class Observation {
    private long id;
    private long hikeId;
    private String observation;
    private String obsTime;
    private String comments;

    public Observation() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getHikeId() { return hikeId; }
    public void setHikeId(long hikeId) { this.hikeId = hikeId; }

    public String getObservation() { return observation; }
    public void setObservation(String observation) { this.observation = observation; }

    public String getObsTime() { return obsTime; }
    public void setObsTime(String obsTime) { this.obsTime = obsTime; }

    public String getComments() { return comments == null ? "" : comments; }
    public void setComments(String comments) { this.comments = comments; }
}

