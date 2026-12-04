package com.coursework.conferenceadmin.presentation.session;

import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.coursework.conferenceadmin.R;
import com.coursework.conferenceadmin.data.database.DatabaseHelper;
import com.coursework.conferenceadmin.domain.model.Event;
import com.coursework.conferenceadmin.domain.model.Session;
import com.coursework.conferenceadmin.utils.FormUtils;
import com.coursework.conferenceadmin.utils.QrCodeUtils;
import com.coursework.conferenceadmin.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputLayout;
import com.google.zxing.WriterException;

import java.io.IOException;

/**
 * Add, edit or delete one session of an event.
 * Add mode when EXTRA_SESSION_ID is -1, edit mode otherwise.
 */
public class SessionFormActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_ID = "event_id";
    public static final String EXTRA_SESSION_ID = "session_id";

    private DatabaseHelper database;
    private long eventId;
    private long sessionId;

    private TextInputLayout nameLayout;
    private TextInputLayout timeLayout;
    private EditText nameInput;
    private EditText timeInput;
    private EditText speakerInput;
    private EditText roomInput;
    private EditText descriptionInput;
    private Spinner typeSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_session_form);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        database = new DatabaseHelper(this);
        eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, -1);
        sessionId = getIntent().getLongExtra(EXTRA_SESSION_ID, -1);

        nameLayout = findViewById(R.id.nameLayout);
        timeLayout = findViewById(R.id.timeLayout);
        nameInput = findViewById(R.id.nameInput);
        timeInput = findViewById(R.id.timeInput);
        speakerInput = findViewById(R.id.speakerInput);
        roomInput = findViewById(R.id.roomInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        typeSpinner = findViewById(R.id.typeSpinner);
        TextView sessionIdText = findViewById(R.id.sessionIdText);
        TextView eventNameText = findViewById(R.id.eventNameText);
        Button saveButton = findViewById(R.id.saveButton);
        Button deleteButton = findViewById(R.id.deleteButton);
        Button qrButton = findViewById(R.id.qrButton);
        qrButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showQrCode();
            }
        });

        FormUtils.setUpSpinner(this, typeSpinner, R.array.session_types);

        Event event = database.getEvent(eventId);
        if (event == null) {
            Toast.makeText(this, R.string.error_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        eventNameText.setText(event.getName());

        // Tapping the time box or the clock icon opens the time picker
        View.OnClickListener openTimePicker = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                timeLayout.setError(null);
                FormUtils.showTimePicker(SessionFormActivity.this, timeInput);
            }
        };
        timeInput.setOnClickListener(openTimePicker);
        timeLayout.setEndIconOnClickListener(openTimePicker);

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveSession();
            }
        });

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDelete();
            }
        });

        if (sessionId == -1) {
            setTitle(R.string.add_session_title);
            sessionIdText.setText(R.string.session_id_new);
        } else {
            setTitle(R.string.edit_session_title);
            sessionIdText.setText(Session.formatCloudId(sessionId));
            deleteButton.setVisibility(View.VISIBLE);
            // A QR code only makes sense once the session is saved and has its ID
            qrButton.setVisibility(View.VISIBLE);
            if (savedInstanceState == null) {
                loadSession();
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadSession() {
        Session session = database.getSession(sessionId);
        if (session == null) {
            Toast.makeText(this, R.string.error_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        nameInput.setText(session.getName());
        timeInput.setText(session.getTime());
        speakerInput.setText(session.getSpeaker());
        roomInput.setText(session.getRoom());
        descriptionInput.setText(session.getDescription());
        FormUtils.selectSpinnerValue(this, typeSpinner, R.array.session_types, session.getType());
    }

    private void saveSession() {
        String name = FormUtils.getText(nameInput);
        String time = FormUtils.getText(timeInput);
        boolean valid = true;

        if (name.isEmpty()) {
            nameLayout.setError(getString(R.string.error_session_name));
            valid = false;
        } else {
            nameLayout.setError(null);
        }

        if (!ValidationUtils.isValidTime(time)) {
            timeLayout.setError(getString(R.string.error_time));
            valid = false;
        } else {
            timeLayout.setError(null);
        }

        if (!valid) {
            Toast.makeText(this, R.string.error_form, Toast.LENGTH_SHORT).show();
            return;
        }

        Session session = new Session(sessionId, eventId, name, time,
                FormUtils.getText(speakerInput), FormUtils.getText(roomInput),
                typeSpinner.getSelectedItem().toString(), FormUtils.getText(descriptionInput));

        boolean saved;
        if (sessionId == -1) {
            saved = database.addSession(session) != -1;
        } else {
            saved = database.updateSession(session) > 0;
        }

        if (!saved) {
            Toast.makeText(this, R.string.error_database, Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, R.string.session_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    // ------------------------------------------------------------- QR code (creative feature)

    /** Shows a QR code that contains the Session ID (e.g. S-0003), with Share and Save buttons. */
    private void showQrCode() {
        final String qrText = Session.formatCloudId(sessionId);
        final Bitmap qrBitmap;
        try {
            qrBitmap = QrCodeUtils.createQrBitmap(qrText, 600);
        } catch (WriterException e) {
            Toast.makeText(this, getString(R.string.qr_error, e.getMessage()), Toast.LENGTH_LONG).show();
            return;
        }

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_qr, null);
        ImageView qrImage = dialogView.findViewById(R.id.qrImage);
        TextView qrTextView = dialogView.findViewById(R.id.qrText);
        qrImage.setImageBitmap(qrBitmap);
        qrTextView.setText(qrText);

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setNegativeButton(R.string.close, null)
                .setNeutralButton(R.string.qr_save, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        saveQrCode(qrBitmap, qrText);
                    }
                })
                .setPositiveButton(R.string.qr_share, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        shareQrCode(qrBitmap, qrText);
                    }
                })
                .show();
    }

    private void shareQrCode(Bitmap bitmap, String qrText) {
        try {
            Uri imageUri = QrCodeUtils.saveForSharing(this, bitmap, "qr_" + qrText + ".png");
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("image/png");
            share.putExtra(Intent.EXTRA_STREAM, imageUri);
            share.putExtra(Intent.EXTRA_TEXT, FormUtils.getText(nameInput) + " (" + qrText + ")");
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, getString(R.string.qr_share_title)));
        } catch (IOException e) {
            Toast.makeText(this, getString(R.string.qr_error, e.getMessage()), Toast.LENGTH_LONG).show();
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_share_app, Toast.LENGTH_LONG).show();
        }
    }

    private void saveQrCode(Bitmap bitmap, String qrText) {
        try {
            QrCodeUtils.saveToGallery(this, bitmap, "qr_" + qrText + ".png");
            Toast.makeText(this, R.string.qr_saved, Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(this, getString(R.string.qr_error, e.getMessage()), Toast.LENGTH_LONG).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_session_title)
                .setMessage(getString(R.string.delete_session_message, FormUtils.getText(nameInput)))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        database.deleteSession(sessionId);
                        Toast.makeText(SessionFormActivity.this, R.string.session_deleted, Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .show();
    }
}
