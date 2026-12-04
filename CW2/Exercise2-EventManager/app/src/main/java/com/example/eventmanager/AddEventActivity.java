package com.example.eventmanager;

import android.app.DatePickerDialog;
import android.content.Intent;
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

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEventActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT = "event";

    private TextInputLayout nameLayout;
    private TextInputLayout dateLayout;
    private TextInputLayout locationLayout;
    private TextInputLayout organiserLayout;
    private EditText nameInput;
    private EditText dateInput;
    private EditText locationInput;
    private EditText organiserInput;
    private Spinner typeSpinner;
    private TextView typeError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);

        // Show the back arrow in the action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        nameLayout = findViewById(R.id.nameLayout);
        dateLayout = findViewById(R.id.dateLayout);
        locationLayout = findViewById(R.id.locationLayout);
        organiserLayout = findViewById(R.id.organiserLayout);
        nameInput = findViewById(R.id.nameInput);
        dateInput = findViewById(R.id.dateInput);
        locationInput = findViewById(R.id.locationInput);
        organiserInput = findViewById(R.id.organiserInput);
        typeSpinner = findViewById(R.id.typeSpinner);
        typeError = findViewById(R.id.typeError);
        Button saveButton = findViewById(R.id.saveButton);

        ArrayAdapter<CharSequence> typeAdapter = ArrayAdapter.createFromResource(
                this, R.array.event_types, android.R.layout.simple_spinner_item);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(typeAdapter);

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

        // The calendar icon opens a date picker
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
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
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

        if (!valid) {
            Toast.makeText(this, R.string.error_form, Toast.LENGTH_SHORT).show();
            return;
        }

        String type = typeSpinner.getSelectedItem().toString();
        Event event = new Event(name, date, location, organiser, type);

        Intent result = new Intent();
        result.putExtra(EXTRA_EVENT, event);
        setResult(RESULT_OK, result);
        finish();
    }
}
