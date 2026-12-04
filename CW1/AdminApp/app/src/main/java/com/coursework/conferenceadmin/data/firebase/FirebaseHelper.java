package com.coursework.conferenceadmin.data.firebase;

import android.content.Context;

import com.coursework.conferenceadmin.data.database.DatabaseHelper;
import com.coursework.conferenceadmin.domain.model.Event;
import com.coursework.conferenceadmin.domain.model.Session;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Uploads the local SQLite data to the Firebase Realtime Database.
 *
 * Cloud structure:
 *   events/E-0001   = { id, name, date, ..., sessionCount }
 *   sessions/S-0001 = { id, eventId: "E-0001", name, time, ... }
 *   info/lastUpload = server time of the last upload
 *
 * The local database is the "source of truth": every upload replaces the whole events and
 * sessions nodes with the local data, so edited items are updated and deleted items
 * disappear from the cloud as well.
 */
public class FirebaseHelper {

    /** Lets the screen know how the upload ended. Called on the main (UI) thread. */
    public interface UploadListener {
        void onUploadFinished(boolean success, int eventCount, int sessionCount, String errorMessage);
    }

    /**
     * The database rules only accept writes from a signed-in app (see database.rules.json),
     * so sign in anonymously first (once per installation), then upload.
     */
    public static void uploadAll(final Context context, final UploadListener listener) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            upload(context, listener);
            return;
        }
        auth.signInAnonymously().addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    upload(context, listener);
                } else {
                    String reason = task.getException() != null ? task.getException().getMessage() : "unknown error";
                    listener.onUploadFinished(false, 0, 0, "could not sign in to the cloud. "
                            + "Check that Anonymous sign-in is enabled in Firebase Authentication. (" + reason + ")");
                }
            }
        });
    }

    private static void upload(Context context, final UploadListener listener) {
        final DatabaseHelper database = new DatabaseHelper(context.getApplicationContext());

        // Reading SQLite can take a moment, so do it on a background thread, not the UI thread
        new Thread(new Runnable() {
            @Override
            public void run() {
                final ArrayList<Event> events = database.getAllEvents();
                final ArrayList<Session> sessions = database.getAllSessions();

                Map<String, Object> eventsNode = new HashMap<>();
                for (Event event : events) {
                    eventsNode.put(event.getCloudId(), eventToMap(event));
                }
                Map<String, Object> sessionsNode = new HashMap<>();
                for (Session session : sessions) {
                    sessionsNode.put(session.getCloudId(), sessionToMap(session));
                }

                // One updateChildren call writes everything at once (all or nothing)
                Map<String, Object> updates = new HashMap<>();
                updates.put("events", eventsNode);
                updates.put("sessions", sessionsNode);
                updates.put("info/lastUpload", ServerValue.TIMESTAMP);

                DatabaseReference root = FirebaseDatabase.getInstance().getReference();
                root.updateChildren(updates, new DatabaseReference.CompletionListener() {
                    @Override
                    public void onComplete(DatabaseError error, DatabaseReference ref) {
                        // Firebase calls this on the main thread
                        if (error == null) {
                            listener.onUploadFinished(true, events.size(), sessions.size(), null);
                        } else {
                            listener.onUploadFinished(false, 0, 0, error.getMessage());
                        }
                    }
                });
            }
        }).start();
    }

    private static Map<String, Object> eventToMap(Event event) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", event.getCloudId());
        map.put("name", event.getName());
        map.put("date", event.getDate());
        map.put("location", event.getLocation());
        map.put("organiser", event.getOrganiser());
        map.put("type", event.getType());
        map.put("status", event.getStatus());
        map.put("description", event.getDescription());
        map.put("contactEmail", event.getContactEmail());
        map.put("contactPhone", event.getContactPhone());
        map.put("sessionCount", event.getSessionCount());
        return map;
    }

    private static Map<String, Object> sessionToMap(Session session) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", session.getCloudId());
        map.put("eventId", Event.formatCloudId(session.getEventId()));
        map.put("name", session.getName());
        map.put("time", session.getTime());
        map.put("speaker", session.getSpeaker());
        map.put("room", session.getRoom());
        map.put("type", session.getType());
        map.put("description", session.getDescription());
        return map;
    }
}
