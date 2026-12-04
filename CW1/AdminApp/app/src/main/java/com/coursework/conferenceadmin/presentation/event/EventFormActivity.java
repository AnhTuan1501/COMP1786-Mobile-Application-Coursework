package com.coursework.conferenceadmin.presentation.event;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.coursework.conferenceadmin.R;
import com.coursework.conferenceadmin.data.database.DatabaseHelper;
import com.coursework.conferenceadmin.domain.model.Event;
import com.coursework.conferenceadmin.utils.FormUtils;
import com.coursework.conferenceadmin.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Form for adding a new event or editing an existing one.
 * Flow: Continue -> validate -> check duplicate -> confirmation dialog -> (Edit | Confirm -> save).
 */
public class EventFormActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_ID = "event_id";

    private DatabaseHelper database;
    private long eventId = -1; // -1 means "add a new event"

    private TextInputLayout nameLayout;
    private TextInputLayout dateLayout;
    private TextInputLayout locationLayout;
    private TextInputLayout organiserLayout;
    private TextInputLayout emailLayout;
    private TextInputLayout phoneLayout;
    private EditText nameInput;
    private EditText dateInput;
    private EditText locationInput;
    private EditText organiserInput;
    private EditText descriptionInput;
    private EditText emailInput;
    private EditText phoneInput;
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

        database = new DatabaseHelper(this);

        nameLayout = findViewById(R.id.nameLayout);
        dateLayout = findViewById(R.id.dateLayout);
        locationLayout = findViewById(R.id.locationLayout);
        organiserLayout = findViewById(R.id.organiserLayout);
        emailLayout = findViewById(R.id.emailLayout);
        phoneLayout = findViewById(R.id.phoneLayout);
        nameInput = findViewById(R.id.nameInput);
        dateInput = findViewById(R.id.dateInput);
        locationInput = findViewById(R.id.locationInput);
        organiserInput = findViewById(R.id.organiserInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        emailInput = findViewById(R.id.emailInput);
        phoneInput = findViewById(R.id.phoneInput);
        typeSpinner = findViewById(R.id.typeSpinner);
        statusSpinner = findViewById(R.id.statusSpinner);
        typeError = findViewById(R.id.typeError);
        Button continueButton = findViewById(R.id.continueButton);

        FormUtils.setUpSpinner(this, typeSpinner, R.array.event_types);
        FormUtils.setUpSpinner(this, statusSpinner, R.array.event_statuses);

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
                dateLayout.setError(null);
                FormUtils.showDatePicker(EventFormActivity.this, dateInput);
            }
        });

        continueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateAndConfirm();
            }
        });

        eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, -1);
        if (eventId == -1) {
            setTitle(R.string.add_event_title);
        } else {
            setTitle(R.string.edit_event_title);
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

    private void loadEvent() {
        Event event = database.getEvent(eventId);
        if (event == null) {
            Toast.makeText(this, R.string.error_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        nameInput.setText(event.getName());
        dateInput.setText(event.getDate());
        locationInput.setText(event.getLocation());
        organiserInput.setText(event.getOrganiser());
        descriptionInput.setText(event.getDescription());
        emailInput.setText(event.getContactEmail());
        phoneInput.setText(event.getContactPhone());
        FormUtils.selectSpinnerValue(this, typeSpinner, R.array.event_types, event.getType());
        FormUtils.selectSpinnerValue(this, statusSpinner, R.array.event_statuses, event.getStatus());
    }

    /** Shows an error on a required field if it is empty. Returns true if the field is filled in. */
    private boolean checkRequired(TextInputLayout layout, String value, int errorId) {
        if (value.isEmpty()) {
            layout.setError(getString(errorId));
            return false;
        }
        layout.setError(null);
        return true;
    }

    private void validateAndConfirm() {
        String name = FormUtils.getText(nameInput);
        String date = FormUtils.getText(dateInput);
        String location = FormUtils.getText(locationInput);
        String organiser = FormUtils.getText(organiserInput);
        String email = FormUtils.getText(emailInput);
        String phone = FormUtils.getText(phoneInput);

        // Use & (not &&) so every field is checked and all errors are shown at once
        boolean valid = checkRequired(nameLayout, name, R.string.error_name);
        valid = checkRequired(locationLayout, location, R.string.error_location) & valid;
        valid = checkRequired(organiserLayout, organiser, R.string.error_organiser) & valid;

        if (date.isEmpty()) {
            dateLayout.setError(getString(R.string.error_date_empty));
            valid = false;
        } else if (!ValidationUtils.isValidDate(date)) {
            dateLayout.setError(getString(R.string.error_date_format));
            valid = false;
        } else {
            dateLayout.setError(null);
        }

        if (typeSpinner.getSelectedItemPosition() == 0) {
            typeError.setVisibility(View.VISIBLE);
            valid = false;
        } else {
            typeError.setVisibility(View.GONE);
        }

        // Optional fields: only checked when something was entered
        if (!email.isEmpty() && !ValidationUtils.isValidEmail(email)) {
            emailLayout.setError(getString(R.string.error_email));
            valid = false;
        } else {
            emailLayout.setError(null);
        }
        if (!phone.isEmpty() && !ValidationUtils.isValidPhone(phone)) {
            phoneLayout.setError(getString(R.string.error_phone));
            valid = false;
        } else {
            phoneLayout.setError(null);
        }

        if (!valid) {
            Toast.makeText(this, R.string.error_form, Toast.LENGTH_SHORT).show();
            return;
        }

        // No two events may have the same name and date
        if (database.isDuplicateEvent(name, date, eventId)) {
            nameLayout.setError(getString(R.string.error_duplicate));
            dateLayout.setError(getString(R.string.error_duplicate));
            return;
        }

        Event event = new Event(eventId, name, date, location, organiser,
                typeSpinner.getSelectedItem().toString(),
                statusSpinner.getSelectedItem().toString(),
                FormUtils.getText(descriptionInput), email, phone);
        showConfirmation(event);
    }

    /** Shows all entered details so the user can check them before saving. */
    private void showConfirmation(final Event event) {
        String details = getString(R.string.field_date, event.getDate()) + "\n"
                + getString(R.string.field_location, event.getLocation()) + "\n"
                + getString(R.string.field_organiser, event.getOrganiser()) + "\n"
                + getString(R.string.field_type, event.getType()) + "\n"
                + getString(R.string.field_status, event.getStatus()) + "\n"
                + getString(R.string.field_description, orNotProvided(event.getDescription())) + "\n"
                + getString(R.string.field_email, orNotProvided(event.getContactEmail())) + "\n"
                + getString(R.string.field_phone, orNotProvided(event.getContactPhone()));

        new AlertDialog.Builder(this)
                .setTitle(event.getName())
                .setMessage(getString(R.string.confirm_title) + "\n\n" + details)
                // "Edit" just closes the dialog; the form still holds everything typed
                .setNegativeButton(R.string.edit, null)
                .setPositiveButton(R.string.confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        saveEvent(event);
                    }
                })
                .show();
    }

    private String orNotProvided(String value) {
        if (value.isEmpty()) {
            return getString(R.string.not_provided);
        }
        return value;
    }

    private void saveEvent(Event event) {
        boolean saved;
        if (eventId == -1) {
            saved = database.addEvent(event) != -1;
        } else {
            saved = database.updateEvent(event) > 0;
        }

        if (!saved) {
            Toast.makeText(this, R.string.error_database, Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, eventId == -1 ? R.string.event_added : R.string.event_updated,
                Toast.LENGTH_SHORT).show();
        finish();
    }
}
