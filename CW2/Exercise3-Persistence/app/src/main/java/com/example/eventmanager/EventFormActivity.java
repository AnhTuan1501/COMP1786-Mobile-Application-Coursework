package com.example.eventmanager;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * One form used for both adding a new event and editing an existing one.
 * If the Intent contains an event id the form is in edit mode.
 */
public class EventFormActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_ID = "event_id";

    private EventDatabaseHelper database;
    private long eventId = -1; // -1 means "add a new event"

    private TextInputLayout nameLayout;
    private TextInputLayout dateLayout;
    private TextInputLayout locationLayout;
    private TextInputLayout organiserLayout;
    private EditText nameInput;
    private EditText dateInput;
    private EditText locationInput;
    private EditText organiserInput;
    private Spinner typeSpinner;
    private Spinner statusSpinner;
    private TextView typeError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_form);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        database = new EventDatabaseHelper(this);

        nameLayout = findViewById(R.id.nameLayout);
        dateLayout = findViewById(R.id.dateLayout);
        locationLayout = findViewById(R.id.locationLayout);
        organiserLayout = findViewById(R.id.organiserLayout);
        nameInput = findViewById(R.id.nameInput);
        dateInput = findViewById(R.id.dateInput);
        locationInput = findViewById(R.id.locationInput);
        organiserInput = findViewById(R.id.organiserInput);
        typeSpinner = findViewById(R.id.typeSpinner);
        statusSpinner = findViewById(R.id.statusSpinner);
        typeError = findViewById(R.id.typeError);
        Button saveButton = findViewById(R.id.saveButton);
        Button deleteButton = findViewById(R.id.deleteButton);

        setUpSpinner(typeSpinner, R.array.event_types);
        setUpSpinner(statusSpinner, R.array.event_statuses);

        // Hide the type error as soon as a real type is chosen
        typeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    typeError.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        dateLayout.setEndIconOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveEvent();
            }
        });

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDelete();
            }
        });

        eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, -1);
        if (eventId == -1) {
            // Add mode
            setTitle(R.string.add_event_title);
            saveButton.setText(R.string.button_add);
            deleteButton.setVisibility(View.GONE);
        } else {
            // Edit mode: load the saved event into the form
            setTitle(R.string.edit_event_title);
            saveButton.setText(R.string.button_save);
            deleteButton.setVisibility(View.VISIBLE);
            // Only fill the form the first time, so typed changes survive rotation
            if (savedInstanceState == null) {
                loadEvent();
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void setUpSpinner(Spinner spinner, int arrayId) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, arrayId, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void loadEvent() {
        Event event = database.getEvent(eventId);
        if (event == null) {
            // The event no longer exists (e.g. deleted), so just close the form
            finish();
            return;
        }
        nameInput.setText(event.getName());
        dateInput.setText(event.getDate());
        locationInput.setText(event.getLocation());
        organiserInput.setText(event.getOrganiser());
        selectSpinnerValue(typeSpinner, R.array.event_types, event.getType());
        selectSpinnerValue(statusSpinner, R.array.event_statuses, event.getStatus());
    }

    // Finds the text in the string array and selects that row in the spinner
    private void selectSpinnerValue(Spinner spinner, int arrayId, String value) {
        String[] items = getResources().getStringArray(arrayId);
        for (int i = 0; i < items.length; i++) {
            if (items[i].equals(value)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        // Start the picker on the date already typed, if it is valid
        String typed = dateInput.getText().toString().trim();
        if (DateValidator.isValidDate(typed)) {
            try {
                SimpleDateFormat format = new SimpleDateFormat(DateValidator.DATE_FORMAT, Locale.UK);
                calendar.setTime(format.parse(typed));
            } catch (ParseException e) {
                // keep today's date
            }
        }

        DatePickerDialog dialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        // month starts at 0 in Calendar, so add 1
                        String date = String.format(Locale.UK, "%02d/%02d/%04d", day, month + 1, year);
                        dateInput.setText(date);
                        dateLayout.setError(null);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void saveEvent() {
        String name = nameInput.getText().toString().trim();
        String date = dateInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String organiser = organiserInput.getText().toString().trim();
        int typePosition = typeSpinner.getSelectedItemPosition();

        boolean valid = true;

        if (name.isEmpty()) {
            nameLayout.setError(getString(R.string.error_name));
            valid = false;
        } else {
            nameLayout.setError(null);
        }

        if (date.isEmpty()) {
            dateLayout.setError(getString(R.string.error_date_empty));
            valid = false;
        } else if (!DateValidator.isValidDate(date)) {
            dateLayout.setError(getString(R.string.error_date_format));
            valid = false;
        } else {
            dateLayout.setError(null);
        }

        if (location.isEmpty()) {
            locationLayout.setError(getString(R.string.error_location));
            valid = false;
        } else {
            locationLayout.setError(null);
        }

        if (organiser.isEmpty()) {
            organiserLayout.setError(getString(R.string.error_organiser));
            valid = false;
        } else {
            organiserLayout.setError(null);
        }

        // Position 0 is "Choose a type…", which is not a real type
        if (typePosition == 0) {
            typeError.setVisibility(View.VISIBLE);
            valid = false;
        } else {
            typeError.setVisibility(View.GONE);
        }

        // Invalid data is never written to the database
        if (!valid) {
            Toast.makeText(this, R.string.error_form, Toast.LENGTH_SHORT).show();
            return;
        }

        String type = typeSpinner.getSelectedItem().toString();
        // Status always has a value because the spinner only offers the predefined choices
        String status = statusSpinner.getSelectedItem().toString();
        Event event = new Event(eventId, name, date, location, organiser, type, status);

        if (eventId == -1) {
            database.addEvent(event);
            Toast.makeText(this, R.string.event_added, Toast.LENGTH_SHORT).show();
        } else {
            database.updateEvent(event);
            Toast.makeText(this, R.string.event_updated, Toast.LENGTH_SHORT).show();
        }
        // MainActivity reloads the list from the database in onResume()
        finish();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, nameInput.getText().toString().trim()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        database.deleteEvent(eventId);
                        Toast.makeText(EventFormActivity.this, R.string.event_deleted, Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .show();
    }
}
