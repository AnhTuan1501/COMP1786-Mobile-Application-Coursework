package com.coursework.conferenceadmin.presentation.event;

import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.coursework.conferenceadmin.R;
import com.coursework.conferenceadmin.data.database.DatabaseHelper;
import com.coursework.conferenceadmin.domain.model.Event;
import com.coursework.conferenceadmin.domain.model.Session;
import com.coursework.conferenceadmin.presentation.session.SessionAdapter;
import com.coursework.conferenceadmin.presentation.session.SessionFormActivity;
import com.coursework.conferenceadmin.utils.FormUtils;
import com.coursework.conferenceadmin.utils.ScheduleUtils;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Shows all details of one event and the list of its sessions (with a session search box).
 */
public class EventDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_ID = "event_id";

    private DatabaseHelper database;
    private long eventId;
    private Event event;

    private final ArrayList<Session> sessions = new ArrayList<>();
    private SessionAdapter sessionAdapter;
    private View header;
    private EditText sessionSearchInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        database = new DatabaseHelper(this);
        eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, -1);

        ListView sessionList = findViewById(R.id.sessionList);
        ExtendedFloatingActionButton addSessionButton = findViewById(R.id.addSessionButton);

        // The event details card scrolls together with the sessions
        header = getLayoutInflater().inflate(R.layout.header_event_details, sessionList, false);
        sessionList.addHeaderView(header, null, false);
        sessionSearchInput = header.findViewById(R.id.sessionSearchInput);

        sessionAdapter = new SessionAdapter(this, sessions);
        sessionList.setAdapter(sessionAdapter);

        sessionList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // position includes the header row, so use the item from the adapter
                Session session = (Session) parent.getItemAtPosition(position);
                openSessionForm(session.getId());
            }
        });

        addSessionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSessionForm(-1);
            }
        });

        // Filter the sessions while the user types
        sessionSearchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                loadSessions();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        event = database.getEvent(eventId);
        if (event == null) {
            // e.g. the event was deleted
            finish();
            return;
        }
        showEvent();
        loadSessions();
    }

    private void showEvent() {
        setTitle(event.getName());

        TextView nameText = header.findViewById(R.id.nameText);
        TextView typeText = header.findViewById(R.id.typeText);
        TextView statusText = header.findViewById(R.id.statusText);
        TextView dateText = header.findViewById(R.id.dateText);
        TextView locationText = header.findViewById(R.id.locationText);
        TextView organiserText = header.findViewById(R.id.organiserText);
        TextView descriptionText = header.findViewById(R.id.descriptionText);
        TextView emailText = header.findViewById(R.id.emailText);
        TextView phoneText = header.findViewById(R.id.phoneText);

        nameText.setText(event.getName());
        typeText.setText(event.getType());
        typeText.setBackgroundColor(ContextCompat.getColor(this, EventAdapter.getTypeColour(event.getType())));
        statusText.setText(event.getStatus());
        statusText.setBackgroundColor(ContextCompat.getColor(this, EventAdapter.getStatusColour(event.getStatus())));
        dateText.setText(getString(R.string.field_date, event.getDate()));
        locationText.setText(getString(R.string.field_location, event.getLocation()));
        organiserText.setText(getString(R.string.field_organiser, event.getOrganiser()));
        descriptionText.setText(getString(R.string.field_description, orNotProvided(event.getDescription())));
        emailText.setText(getString(R.string.field_email, orNotProvided(event.getContactEmail())));
        phoneText.setText(getString(R.string.field_phone, orNotProvided(event.getContactPhone())));
    }

    private String orNotProvided(String value) {
        if (value.isEmpty()) {
            return getString(R.string.not_provided);
        }
        return value;
    }

    private void loadSessions() {
        // The search text can be restored (e.g. after rotation) before onResume has loaded the event
        if (event == null) {
            return;
        }
        String searchText = FormUtils.getText(sessionSearchInput);
        sessions.clear();
        sessions.addAll(database.getSessionsForEvent(eventId, searchText));
        sessionAdapter.notifyDataSetChanged();

        TextView sessionsHeader = header.findViewById(R.id.sessionsHeader);
        sessionsHeader.setText(getString(R.string.sessions_header, event.getSessionCount()));

        TextView noSessionsText = header.findViewById(R.id.noSessionsText);
        if (!sessions.isEmpty()) {
            noSessionsText.setVisibility(View.GONE);
        } else if (searchText.isEmpty()) {
            noSessionsText.setText(R.string.no_sessions);
            noSessionsText.setVisibility(View.VISIBLE);
        } else {
            noSessionsText.setText(R.string.no_matching_sessions);
            noSessionsText.setVisibility(View.VISIBLE);
        }
    }

    private void openSessionForm(long sessionId) {
        Intent intent = new Intent(this, SessionFormActivity.class);
        intent.putExtra(SessionFormActivity.EXTRA_EVENT_ID, eventId);
        intent.putExtra(SessionFormActivity.EXTRA_SESSION_ID, sessionId);
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_event_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_edit) {
            Intent intent = new Intent(this, EventFormActivity.class);
            intent.putExtra(EventFormActivity.EXTRA_EVENT_ID, eventId);
            startActivity(intent);
            return true;
        } else if (item.getItemId() == R.id.action_export) {
            exportSchedule();
            return true;
        } else if (item.getItemId() == R.id.action_delete) {
            confirmDelete();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // ------------------------------------------------- Schedule export (creative feature)

    /**
     * Builds a text schedule of all sessions (sorted by time), saves it as a .txt file in the
     * app's files folder and opens the Android share sheet (email, messages, Drive, ...).
     */
    private void exportSchedule() {
        ArrayList<Session> allSessions = database.getSessionsForEvent(eventId, "");
        if (allSessions.isEmpty()) {
            Toast.makeText(this, R.string.export_no_sessions, Toast.LENGTH_LONG).show();
            return;
        }
        String schedule = ScheduleUtils.buildSchedule(event, allSessions);

        // Keep a copy on the phone
        String fileName = "schedule_" + event.getCloudId() + ".txt";
        try {
            FileOutputStream out = openFileOutput(fileName, MODE_PRIVATE);
            try {
                out.write(schedule.getBytes(StandardCharsets.UTF_8));
            } finally {
                out.close();
            }
            Toast.makeText(this, getString(R.string.export_saved, fileName), Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, getString(R.string.export_failed, e.getMessage()), Toast.LENGTH_LONG).show();
        }

        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.export_subject, event.getName()));
        share.putExtra(Intent.EXTRA_TEXT, schedule);
        try {
            startActivity(Intent.createChooser(share, getString(R.string.export_title)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_share_app, Toast.LENGTH_LONG).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_event_title)
                .setMessage(getString(R.string.delete_event_message, event.getName(), event.getSessionCount()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // The event's sessions are deleted too (ON DELETE CASCADE)
                        database.deleteEvent(eventId);
                        Toast.makeText(EventDetailsActivity.this, R.string.event_deleted, Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .show();
    }
}
