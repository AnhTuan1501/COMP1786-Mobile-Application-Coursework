package com.coursework.conferenceadmin.domain.model;

import java.util.Locale;

/**
 * An event (conference, workshop, ...) created by the admin.
 * Description, contact email and contact phone are optional and may be empty strings.
 */
public class Event {

    private long id;
    private String name;
    private String date;
    private String location;
    private String organiser;
    private String type;
    private String status;
    private String description;
    private String contactEmail;
    private String contactPhone;

    // Filled in by the database when the event list is loaded
    private int sessionCount;

    public Event(long id, String name, String date, String location, String organiser,
                 String type, String status, String description,
                 String contactEmail, String contactPhone) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
        this.status = status;
        this.description = description;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
    }

    public long getId() {
        return id;
    }

    /** The id used as the Firebase key, e.g. E-0003. */
    public String getCloudId() {
        return formatCloudId(id);
    }

    public static String formatCloudId(long id) {
        return String.format(Locale.UK, "E-%04d", id);
    }

    public void setId(long id) {
        this.id = id;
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

    public String getDescription() {
        return description;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public int getSessionCount() {
        return sessionCount;
    }

    public void setSessionCount(int sessionCount) {
        this.sessionCount = sessionCount;
    }
}
