package com.coursework.conferenceadmin.presentation.event;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.coursework.conferenceadmin.R;
import com.coursework.conferenceadmin.data.database.DatabaseHelper;
import com.coursework.conferenceadmin.data.firebase.FirebaseHelper;
import com.coursework.conferenceadmin.utils.NetworkUtils;
import com.coursework.conferenceadmin.utils.SyncStatus;
import com.coursework.conferenceadmin.domain.model.Event;
import com.coursework.conferenceadmin.presentation.search.SearchActivity;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;

/**
 * Home screen: lists all events with their number of sessions.
 */
public class EventListActivity extends AppCompatActivity {

    private DatabaseHelper database;
    private final ArrayList<Event> events = new ArrayList<>();
    private EventAdapter adapter;
    private TextView countText;
    private TextView hintText;
    private TextView syncText;

    private static final long UPLOAD_TIMEOUT_MS = 15000;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean uploading = false;
    private AlertDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_list);

        database = new DatabaseHelper(this);

        ListView eventList = findViewById(R.id.eventList);
        countText = findViewById(R.id.countText);
        hintText = findViewById(R.id.hintText);
        syncText = findViewById(R.id.syncText);
        ExtendedFloatingActionButton addButton = findViewById(R.id.addButton);

        adapter = new EventAdapter(this, events);
        eventList.setAdapter(adapter);
        eventList.setEmptyView(findViewById(R.id.emptyText));

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(EventListActivity.this, EventFormActivity.class));
            }
        });

        eventList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(EventListActivity.this, EventDetailsActivity.class);
                intent.putExtra(EventDetailsActivity.EXTRA_EVENT_ID, events.get(position).getId());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload every time the screen is shown, so changes made on other screens appear
        loadEvents();

        // Automatic sync: once the data has been uploaded at least once, any later local
        // change (add / edit / delete) is sent to the cloud as soon as we are back here and online
        if (SyncStatus.getLastUploadTime(this) > 0 && SyncStatus.hasPendingChanges(this)) {
            startUpload(true);
        }
        updateSyncText();
    }

    private void loadEvents() {
        events.clear();
        events.addAll(database.getAllEvents());
        adapter.notifyDataSetChanged();

        if (events.isEmpty()) {
            countText.setVisibility(View.GONE);
            hintText.setVisibility(View.GONE);
        } else {
            countText.setVisibility(View.VISIBLE);
            hintText.setVisibility(View.VISIBLE);
            countText.setText(getString(R.string.event_count, events.size()));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_event_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_search) {
            startActivity(new Intent(this, SearchActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_upload) {
            startUpload(false);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ------------------------------------------------------------ Cloud upload / sync

    private void updateSyncText() {
        long lastUpload = SyncStatus.getLastUploadTime(this);
        if (uploading) {
            syncText.setText(R.string.sync_syncing);
        } else if (lastUpload == 0) {
            syncText.setText(R.string.sync_never);
        } else if (SyncStatus.hasPendingChanges(this)) {
            syncText.setText(R.string.sync_pending);
        } else {
            String time = DateFormat.format("dd/MM/yyyy HH:mm", lastUpload).toString();
            syncText.setText(getString(R.string.sync_done, time));
        }
    }

    /**
     * Uploads all local events and sessions.
     * silent = true is used for the automatic sync, which only updates the status line.
     */
    private void startUpload(final boolean silent) {
        if (uploading) {
            return;
        }
        // 1. Check the network first
        if (!NetworkUtils.isOnline(this)) {
            if (!silent) {
                showMessage(getString(R.string.upload_offline));
            }
            updateSyncText();
            return;
        }

        uploading = true;
        updateSyncText();
        if (!silent) {
            progressDialog = new AlertDialog.Builder(this)
                    .setView(R.layout.dialog_progress)
                    .setCancelable(false)
                    .show();
        }

        // 2. If Firebase cannot be reached, its callback only comes when the connection returns,
        //    so don't keep the user waiting for ever
        final Runnable timeout = new Runnable() {
            @Override
            public void run() {
                if (uploading && !silent) {
                    closeProgress();
                    showMessage(getString(R.string.upload_slow));
                }
            }
        };
        handler.postDelayed(timeout, UPLOAD_TIMEOUT_MS);

        // 3. Read SQLite and write to Firebase in the background
        FirebaseHelper.uploadAll(this, new FirebaseHelper.UploadListener() {
            @Override
            public void onUploadFinished(boolean success, int eventCount, int sessionCount, String errorMessage) {
                uploading = false;
                handler.removeCallbacks(timeout);
                if (success) {
                    SyncStatus.markUploaded(EventListActivity.this);
                }
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                closeProgress();
                updateSyncText();
                if (success && !silent) {
                    showMessage(getString(R.string.upload_success, eventCount, sessionCount));
                } else if (!success) {
                    showMessage(getString(R.string.upload_failed, errorMessage));
                }
            }
        });
    }

    private void closeProgress() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
        progressDialog = null;
    }

    private void showMessage(String message) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.upload_title)
                .setMessage(message)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    @Override
    protected void onDestroy() {
        closeProgress();
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
