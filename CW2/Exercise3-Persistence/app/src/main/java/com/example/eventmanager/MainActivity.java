package com.example.eventmanager;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EventDatabaseHelper database;
    private final ArrayList<Event> events = new ArrayList<>();
    private EventAdapter adapter;
    private TextView countText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        database = new EventDatabaseHelper(this);

        ListView eventList = findViewById(R.id.eventList);
        TextView emptyText = findViewById(R.id.emptyText);
        countText = findViewById(R.id.countText);
        ExtendedFloatingActionButton addButton = findViewById(R.id.addButton);

        adapter = new EventAdapter(this, events);
        eventList.setAdapter(adapter);
        eventList.setEmptyView(emptyText);

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // No id means the form opens in "add" mode
                startActivity(new Intent(MainActivity.this, EventFormActivity.class));
            }
        });

        // Tap an event to edit it
        eventList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(MainActivity.this, EventFormActivity.class);
                intent.putExtra(EventFormActivity.EXTRA_EVENT_ID, events.get(position).getId());
                startActivity(intent);
            }
        });

        // Long-press an event to delete it
        eventList.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                confirmDelete(events.get(position));
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload from the database every time we come back to this screen,
        // so new, edited and deleted events are always shown correctly
        loadEvents();
    }

    private void loadEvents() {
        events.clear();
        events.addAll(database.getAllEvents());
        adapter.notifyDataSetChanged();

        if (events.isEmpty()) {
            countText.setVisibility(View.GONE);
        } else {
            countText.setVisibility(View.VISIBLE);
            countText.setText(getString(R.string.event_count, events.size()));
        }
    }

    private void confirmDelete(final Event event) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, event.getName()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        database.deleteEvent(event.getId());
                        Toast.makeText(MainActivity.this, R.string.event_deleted, Toast.LENGTH_SHORT).show();
                        loadEvents();
                    }
                })
                .show();
    }
}
