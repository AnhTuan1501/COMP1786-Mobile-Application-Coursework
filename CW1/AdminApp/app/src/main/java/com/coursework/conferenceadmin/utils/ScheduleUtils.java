package com.coursework.conferenceadmin.utils;

import com.coursework.conferenceadmin.domain.model.Event;
import com.coursework.conferenceadmin.domain.model.Session;

import java.util.List;

public class ScheduleUtils {

    // Sessions must already be sorted by time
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
