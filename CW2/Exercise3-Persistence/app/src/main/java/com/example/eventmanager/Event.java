package com.example.eventmanager;

/**
 * One event stored in the database.
 */
public class Event {

    private long id;
    private String name;
    private String date;
    private String location;
    private String organiser;
    private String type;
    private String status;

    public Event(long id, String name, String date, String location, String organiser,
                 String type, String status) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    public String getOrganiser() {
        return organiser;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }
}
