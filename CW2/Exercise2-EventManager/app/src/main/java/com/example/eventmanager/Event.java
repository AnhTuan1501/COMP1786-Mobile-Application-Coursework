package com.example.eventmanager;

import java.io.Serializable;

/**
 * One event entered by the user.
 * Serializable so it can be passed from AddEventActivity back to MainActivity in an Intent.
 */
public class Event implements Serializable {

    private String name;
    private String date;
    private String location;
    private String organiser;
    private String type;

    public Event(String name, String date, String location, String organiser, String type) {
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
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
}
