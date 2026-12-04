package com.coursework.conferenceadmin.domain.model;

import java.util.Locale;

/**
 * A session (talk, workshop, ...) that belongs to one event.
 * Speaker, room and description are optional and may be empty strings.
 */
public class Session {

    private long id;
    private long eventId;
    private String name;
    private String time;
    private String speaker;
    private String room;
    private String type;
    private String description;

    public Session(long id, long eventId, String name, String time, String speaker,
                   String room, String type, String description) {
        this.id = id;
        this.eventId = eventId;
        this.name = name;
        this.time = time;
        this.speaker = speaker;
        this.room = room;
        this.type = type;
        this.description = description;
    }

    public long getId() {
        return id;
    }

    /** The Session ID shown to the user and used as the Firebase key, e.g. S-0007. */
    public String getCloudId() {
        return formatCloudId(id);
    }

    public static String formatCloudId(long id) {
        return String.format(Locale.UK, "S-%04d", id);
    }

    public long getEventId() {
        return eventId;
    }

    public String getName() {
        return name;
    }

    public String getTime() {
        return time;
    }

    public String getSpeaker() {
        return speaker;
    }

    public String getRoom() {
        return room;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }
}
