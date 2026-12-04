package com.coursework.conferenceadmin.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.coursework.conferenceadmin.domain.model.Event;
import com.coursework.conferenceadmin.domain.model.Session;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class ScheduleUtilsTest {

    private Event makeEvent() {
        return new Event(1, "Mobile Dev Summit", "15/03/2027", "Greenwich", "Dr Smith",
                "Conference", "Upcoming", "", "", "");
    }

    @Test
    public void scheduleListsSessionsInOrderWithDetails() {
        List<Session> sessions = new ArrayList<>();
        sessions.add(new Session(1, 1, "Opening Keynote", "09:00", "Jane Doe", "Main Hall", "Keynote", ""));
        sessions.add(new Session(2, 1, "Networking", "15:00", "", "", "Networking", ""));

        String schedule = ScheduleUtils.buildSchedule(makeEvent(), sessions);

        assertTrue(schedule.startsWith("Mobile Dev Summit\n15/03/2027 · Greenwich · Organiser: Dr Smith"));
        assertTrue(schedule.contains("09:00 — Keynote — Opening Keynote — Main Hall (Jane Doe)\n"));
        assertTrue(schedule.contains("15:00 — Networking — Networking\n"));
        assertTrue(schedule.indexOf("09:00") < schedule.indexOf("15:00"));
        assertTrue(schedule.endsWith("2 session(s)"));
    }

    @Test
    public void scheduleWithoutSessions() {
        String schedule = ScheduleUtils.buildSchedule(makeEvent(), new ArrayList<Session>());
        assertTrue(schedule.endsWith("0 session(s)"));
        assertEquals(-1, schedule.indexOf(" — "));
    }
}
