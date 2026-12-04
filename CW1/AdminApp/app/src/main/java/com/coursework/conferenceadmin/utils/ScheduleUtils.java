package com.coursework.conferenceadmin.utils;

import com.coursework.conferenceadmin.domain.model.Event;
import com.coursework.conferenceadmin.domain.model.Session;

import java.util.List;

/**
 * Builds a plain-text schedule for an event, ready to share or save.
 * Plain Java only, so it can be unit tested.
 *
 * Example:
 *   Mobile Dev Summit
 *   15/03/2027 · Greenwich Campus · Organiser: Dr Smith
 *
 *   09:00 — Keynote — Opening Keynote — Main Hall
 *   10:30 — Workshop — Compose Workshop — Lab 2
 */
public class ScheduleUtils {

    /** The sessions must already be sorted by time (the database returns them that way). */
    public static String buildSchedule(Event event, List<Session> sessions) {
        StringBuilder text = new StringBuilder();
        text.append(event.getName()).append("\n");
        text.append(event.getDate()).append(" · ").append(event.getLocation())
                .append(" · Organiser: ").append(event.getOrganiser()).append("\n");
        text.append("\n");

        for (Session session : sessions) {
            text.append(session.getTime()).append(" — ")
                    .append(session.getType()).append(" — ")
                    .append(session.getName());
            if (!session.getRoom().isEmpty()) {
                text.append(" — ").append(session.getRoom());
            }
            if (!session.getSpeaker().isEmpty()) {
                text.append(" (").append(session.getSpeaker()).append(")");
            }
            text.append("\n");
        }

        text.append("\n").append(sessions.size()).append(" session(s)");
        return text.toString();
    }
}
