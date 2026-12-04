package com.example.eventmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

/**
 * Creates the SQLite database and does all the INSERT / SELECT / UPDATE / DELETE work.
 */
public class EventDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "events.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_EVENTS = "events";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_LOCATION = "location";
    private static final String COLUMN_ORGANISER = "organiser";
    private static final String COLUMN_TYPE = "type";
    private static final String COLUMN_STATUS = "status";

    public EventDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_EVENTS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT NOT NULL, "
                + COLUMN_DATE + " TEXT NOT NULL, "
                + COLUMN_LOCATION + " TEXT NOT NULL, "
                + COLUMN_ORGANISER + " TEXT NOT NULL, "
                + COLUMN_TYPE + " TEXT NOT NULL, "
                + COLUMN_STATUS + " TEXT NOT NULL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Only one version so far: simply rebuild the table
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        onCreate(db);
    }

    // Puts the event fields into ContentValues (used by both insert and update)
    private ContentValues toValues(Event event) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, event.getName());
        values.put(COLUMN_DATE, event.getDate());
        values.put(COLUMN_LOCATION, event.getLocation());
        values.put(COLUMN_ORGANISER, event.getOrganiser());
        values.put(COLUMN_TYPE, event.getType());
        values.put(COLUMN_STATUS, event.getStatus());
        return values;
    }

    /** INSERT a new event. Returns the new id, or -1 if it failed. */
    public long addEvent(Event event) {
        SQLiteDatabase db = getWritableDatabase();
        long id = db.insert(TABLE_EVENTS, null, toValues(event));
        db.close();
        return id;
    }

    /** SELECT all events, oldest first. */
    public ArrayList<Event> getAllEvents() {
        ArrayList<Event> events = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_EVENTS, null, null, null, null, null, COLUMN_ID + " ASC");

        while (cursor.moveToNext()) {
            events.add(readEvent(cursor));
        }

        cursor.close();
        db.close();
        return events;
    }

    /** SELECT one event by id. Returns null if it does not exist. */
    public Event getEvent(long id) {
        Event event = null;
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_EVENTS, null, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);

        if (cursor.moveToFirst()) {
            event = readEvent(cursor);
        }

        cursor.close();
        db.close();
        return event;
    }

    /** UPDATE an existing event (found by its id). Returns the number of rows changed. */
    public int updateEvent(Event event) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.update(TABLE_EVENTS, toValues(event), COLUMN_ID + " = ?",
                new String[]{String.valueOf(event.getId())});
        db.close();
        return rows;
    }

    /** DELETE an event by id. Returns the number of rows deleted. */
    public int deleteEvent(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_EVENTS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    // Turns the current cursor row into an Event object
    private Event readEvent(Cursor cursor) {
        return new Event(
                cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORGANISER)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
    }
}
