package com.example.eventmanager;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    // Events are only kept in memory in this exercise (no database yet).
    // The list is static so it is not lost when the screen is rotated.
    private static final ArrayList<Event> events = new ArrayList<>();

    private EventAdapter adapter;
    private TextView countText;
    private ActivityResultLauncher<Intent> addEventLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ListView eventList = findViewById(R.id.eventList);
        TextView emptyText = findViewById(R.id.emptyText);
        countText = findViewById(R.id.countText);
        ExtendedFloatingActionButton addButton = findViewById(R.id.addButton);

        adapter = new EventAdapter(this, events);
        eventList.setAdapter(adapter);
        eventList.setEmptyView(emptyText);
        updateCount();

        // Receives the new event back from AddEventActivity
        addEventLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                            Event newEvent = (Event) result.getData().getSerializableExtra(AddEventActivity.EXTRA_EVENT);
                            if (newEvent != null) {
                                events.add(newEvent);
                                adapter.notifyDataSetChanged();
                                updateCount();
                                Toast.makeText(MainActivity.this, R.string.event_added, Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AddEventActivity.class);
                addEventLauncher.launch(intent);
            }
        });
    }

    private void updateCount() {
        if (events.isEmpty()) {
            countText.setVisibility(View.GONE);
        } else {
            countText.setVisibility(View.VISIBLE);
            countText.setText(getString(R.string.event_count, events.size()));
        }
    }
}
