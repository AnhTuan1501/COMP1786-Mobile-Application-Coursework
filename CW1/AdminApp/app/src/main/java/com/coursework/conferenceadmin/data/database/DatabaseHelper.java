package com.coursework.conferenceadmin.data.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.coursework.conferenceadmin.domain.model.Event;
import com.coursework.conferenceadmin.domain.model.Session;
import com.coursework.conferenceadmin.utils.SyncStatus;

import java.util.ArrayList;

/**
 * The local SQLite database of the admin app.
 * Two tables: events and sessions. Each session belongs to one event (sessions.event_id),
 * and deleting an event deletes its sessions automatically (ON DELETE CASCADE).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "conference.db";
    private static final int DATABASE_VERSION = 1;

    // Events table
    private static final String TABLE_EVENTS = "events";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_DATE = "date";
    private static final String COL_LOCATION = "location";
    private static final String COL_ORGANISER = "organiser";
    private static final String COL_TYPE = "type";
    private static final String COL_STATUS = "status";
    private static final String COL_DESCRIPTION = "description";
    private static final String COL_EMAIL = "contact_email";
    private static final String COL_PHONE = "contact_phone";

    // Sessions table (also uses COL_ID, COL_NAME, COL_TYPE, COL_DESCRIPTION)
    private static final String TABLE_SESSIONS = "sessions";
    private static final String COL_EVENT_ID = "event_id";
    private static final String COL_TIME = "time";
    private static final String COL_SPEAKER = "speaker";
    private static final String COL_ROOM = "room";

    private final Context context;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context.getApplicationContext();
    }

    // Every change to local data means the cloud copy is now out of date
    private void markChanged() {
        SyncStatus.markChanged(context);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Foreign keys are off by default in SQLite; ON DELETE CASCADE needs them on
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_EVENTS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_DATE + " TEXT NOT NULL, "
                + COL_LOCATION + " TEXT NOT NULL, "
                + COL_ORGANISER + " TEXT NOT NULL, "
                + COL_TYPE + " TEXT NOT NULL, "
                + COL_STATUS + " TEXT NOT NULL, "
                + COL_DESCRIPTION + " TEXT, "
                + COL_EMAIL + " TEXT, "
                + COL_PHONE + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_SESSIONS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_EVENT_ID + " INTEGER NOT NULL, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_TIME + " TEXT NOT NULL, "
                + COL_SPEAKER + " TEXT, "
                + COL_ROOM + " TEXT, "
                + COL_TYPE + " TEXT NOT NULL, "
                + COL_DESCRIPTION + " TEXT, "
                + "FOREIGN KEY(" + COL_EVENT_ID + ") REFERENCES " + TABLE_EVENTS + "(" + COL_ID + ")"
                + " ON DELETE CASCADE)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Simple approach while the app is in development: rebuild the tables
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SESSIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        onCreate(db);
    }

    // ---------------------------------------------------------------- Events

    private ContentValues eventToValues(Event event) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, event.getName());
        values.put(COL_DATE, event.getDate());
        values.put(COL_LOCATION, event.getLocation());
        values.put(COL_ORGANISER, event.getOrganiser());
        values.put(COL_TYPE, event.getType());
        values.put(COL_STATUS, event.getStatus());
        values.put(COL_DESCRIPTION, event.getDescription());
        values.put(COL_EMAIL, event.getContactEmail());
        values.put(COL_PHONE, event.getContactPhone());
        return values;
    }

    /** INSERT a new event. Returns the new id, or -1 if it failed. */
    public long addEvent(Event event) {
        SQLiteDatabase db = getWritableDatabase();
        long id = db.insert(TABLE_EVENTS, null, eventToValues(event));
        if (id != -1) {
            markChanged();
        }
        return id;
    }

    /** UPDATE an existing event. Returns the number of rows changed. */
    public int updateEvent(Event event) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.update(TABLE_EVENTS, eventToValues(event), COL_ID + " = ?",
                new String[]{String.valueOf(event.getId())});
        if (rows > 0) {
            markChanged();
        }
        return rows;
    }

    /** DELETE an event. Its sessions are removed by ON DELETE CASCADE. */
    public int deleteEvent(long eventId) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_EVENTS, COL_ID + " = ?", new String[]{String.valueOf(eventId)});
        if (rows > 0) {
            markChanged();
        }
        return rows;
    }

    /** SELECT one event by id, or null if it does not exist. */
    public Event getEvent(long eventId) {
        ArrayList<Event> events = queryEvents(COL_ID + " = ?", new String[]{String.valueOf(eventId)});
        if (events.isEmpty()) {
            return null;
        }
        return events.get(0);
    }

    /** SELECT all events, ordered by name. */
    public ArrayList<Event> getAllEvents() {
        return queryEvents(null, null);
    }

    /**
     * True if another event already has the same name (ignoring upper/lower case) and date.
     * When editing, pass the id of the event being edited so it is not compared with itself.
     */
    public boolean isDuplicateEvent(String name, String date, long excludeId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_EVENTS
                        + " WHERE LOWER(" + COL_NAME + ") = LOWER(?) AND " + COL_DATE + " = ? AND " + COL_ID + " != ?",
                new String[]{name.trim(), date.trim(), String.valueOf(excludeId)});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count > 0;
    }

    /**
     * Search events. Every criterion is optional; empty ones are ignored.
     * text matches part of the name or description, date must match exactly,
     * organiser matches part of the organiser name.
     */
    public ArrayList<Event> searchEvents(String text, String date, String organiser) {
        String where = "";
        ArrayList<String> args = new ArrayList<>();

        if (!text.isEmpty()) {
            where = "(" + COL_NAME + " LIKE ? OR " + COL_DESCRIPTION + " LIKE ?)";
            args.add("%" + text + "%");
            args.add("%" + text + "%");
        }
        if (!date.isEmpty()) {
            where = addCondition(where, COL_DATE + " = ?");
            args.add(date);
        }
        if (!organiser.isEmpty()) {
            where = addCondition(where, COL_ORGANISER + " LIKE ?");
            args.add("%" + organiser + "%");
        }

        if (where.isEmpty()) {
            return new ArrayList<>();
        }
        return queryEvents(where, args.toArray(new String[0]));
    }

    private String addCondition(String where, String condition) {
        if (where.isEmpty()) {
            return condition;
        }
        return where + " AND " + condition;
    }

    // Runs a SELECT on the events table and also counts the sessions of each event
    private ArrayList<Event> queryEvents(String where, String[] args) {
        ArrayList<Event> events = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String sql = "SELECT e.*, (SELECT COUNT(*) FROM " + TABLE_SESSIONS + " s WHERE s." + COL_EVENT_ID
                + " = e." + COL_ID + ") AS session_count FROM " + TABLE_EVENTS + " e";
        if (where != null) {
            sql = sql + " WHERE " + where;
        }
        sql = sql + " ORDER BY e." + COL_NAME + " COLLATE NOCASE";

        Cursor cursor = db.rawQuery(sql, args);
        while (cursor.moveToNext()) {
            Event event = new Event(
                    cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_ORGANISER)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)),
                    getText(cursor, COL_DESCRIPTION),
                    getText(cursor, COL_EMAIL),
                    getText(cursor, COL_PHONE));
            event.setSessionCount(cursor.getInt(cursor.getColumnIndexOrThrow("session_count")));
            events.add(event);
        }
        cursor.close();
        return events;
    }

    // Optional columns can be NULL; return an empty string instead
    private String getText(Cursor cursor, String column) {
        String value = cursor.getString(cursor.getColumnIndexOrThrow(column));
        if (value == null) {
            return "";
        }
        return value;
    }

    // -------------------------------------------------------------- Sessions

    private ContentValues sessionToValues(Session session) {
        ContentValues values = new ContentValues();
        values.put(COL_EVENT_ID, session.getEventId());
        values.put(COL_NAME, session.getName());
        values.put(COL_TIME, session.getTime());
        values.put(COL_SPEAKER, session.getSpeaker());
        values.put(COL_ROOM, session.getRoom());
        values.put(COL_TYPE, session.getType());
        values.put(COL_DESCRIPTION, session.getDescription());
        return values;
    }

    /** INSERT a new session. The id is generated by SQLite (AUTOINCREMENT). */
    public long addSession(Session session) {
        SQLiteDatabase db = getWritableDatabase();
        long id = db.insert(TABLE_SESSIONS, null, sessionToValues(session));
        if (id != -1) {
            markChanged();
        }
        return id;
    }

    public int updateSession(Session session) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.update(TABLE_SESSIONS, sessionToValues(session), COL_ID + " = ?",
                new String[]{String.valueOf(session.getId())});
        if (rows > 0) {
            markChanged();
        }
        return rows;
    }

    public int deleteSession(long sessionId) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_SESSIONS, COL_ID + " = ?", new String[]{String.valueOf(sessionId)});
        if (rows > 0) {
            markChanged();
        }
        return rows;
    }

    /** All sessions of all events (used for the cloud upload). */
    public ArrayList<Session> getAllSessions() {
        return querySessions(null, null);
    }

    public Session getSession(long sessionId) {
        ArrayList<Session> sessions = querySessions(COL_ID + " = ?", new String[]{String.valueOf(sessionId)});
        if (sessions.isEmpty()) {
            return null;
        }
        return sessions.get(0);
    }

    /**
     * Sessions of one event, ordered by time.
     * If searchText is not empty, only sessions whose name or description contains it are returned.
     */
    public ArrayList<Session> getSessionsForEvent(long eventId, String searchText) {
        if (searchText.isEmpty()) {
            return querySessions(COL_EVENT_ID + " = ?", new String[]{String.valueOf(eventId)});
        }
        String like = "%" + searchText + "%";
        return querySessions(COL_EVENT_ID + " = ? AND (" + COL_NAME + " LIKE ? OR " + COL_DESCRIPTION + " LIKE ?)",
                new String[]{String.valueOf(eventId), like, like});
    }

    private ArrayList<Session> querySessions(String where, String[] args) {
        ArrayList<Session> sessions = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_SESSIONS, null, where, args, null, null, COL_TIME + " ASC");
        while (cursor.moveToNext()) {
            sessions.add(new Session(
                    cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(COL_EVENT_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TIME)),
                    getText(cursor, COL_SPEAKER),
                    getText(cursor, COL_ROOM),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                    getText(cursor, COL_DESCRIPTION)));
        }
        cursor.close();
        return sessions;
    }
}
