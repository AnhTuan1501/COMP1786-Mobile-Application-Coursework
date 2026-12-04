package com.coursework.conferenceadmin.presentation.search;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.coursework.conferenceadmin.R;
import com.coursework.conferenceadmin.data.database.DatabaseHelper;
import com.coursework.conferenceadmin.domain.model.Event;
import com.coursework.conferenceadmin.presentation.event.EventAdapter;
import com.coursework.conferenceadmin.presentation.event.EventDetailsActivity;
import com.coursework.conferenceadmin.utils.FormUtils;
import com.coursework.conferenceadmin.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;

/**
 * Search events by name/description (partial match), with advanced options for date and organiser.
 * Results update while the user types; tapping a result opens the event details.
 */
public class SearchActivity extends AppCompatActivity {

    private DatabaseHelper database;
    private final ArrayList<Event> results = new ArrayList<>();
    private EventAdapter adapter;

    private EditText textInput;
    private EditText dateInput;
    private EditText organiserInput;
    private TextInputLayout dateLayout;
    private TextView resultText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        database = new DatabaseHelper(this);

        ListView resultList = findViewById(R.id.resultList);
        View header = getLayoutInflater().inflate(R.layout.header_search, resultList, false);
        resultList.addHeaderView(header, null, false);

        textInput = header.findViewById(R.id.textInput);
        dateInput = header.findViewById(R.id.dateInput);
        organiserInput = header.findViewById(R.id.organiserInput);
        dateLayout = header.findViewById(R.id.dateLayout);
        resultText = header.findViewById(R.id.resultText);
        Button clearButton = header.findViewById(R.id.clearButton);

        adapter = new EventAdapter(this, results);
        resultList.setAdapter(adapter);

        // Any change in any search box runs the search again
        TextWatcher searchWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                runSearch();
            }
        };
        textInput.addTextChangedListener(searchWatcher);
        dateInput.addTextChangedListener(searchWatcher);
        organiserInput.addTextChangedListener(searchWatcher);

        dateLayout.setEndIconOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FormUtils.showDatePicker(SearchActivity.this, dateInput);
            }
        });

        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                textInput.setText("");
                dateInput.setText("");
                organiserInput.setText("");
            }
        });

        resultList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Event event = (Event) parent.getItemAtPosition(position);
                Intent intent = new Intent(SearchActivity.this, EventDetailsActivity.class);
                intent.putExtra(EventDetailsActivity.EXTRA_EVENT_ID, event.getId());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Run again when coming back, in case an event was edited or deleted
        runSearch();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void runSearch() {
        String text = FormUtils.getText(textInput);
        String date = FormUtils.getText(dateInput);
        String organiser = FormUtils.getText(organiserInput);

        // A half-typed date is ignored until it is a complete, valid date
        if (!date.isEmpty() && !ValidationUtils.isValidDate(date)) {
            if (date.length() == 10) {
                dateLayout.setError(getString(R.string.error_date_format));
            } else {
                dateLayout.setError(null);
            }
            date = "";
        } else {
            dateLayout.setError(null);
        }

        results.clear();
        if (text.isEmpty() && date.isEmpty() && organiser.isEmpty()) {
            resultText.setText(R.string.search_start);
        } else {
            results.addAll(database.searchEvents(text, date, organiser));
            if (results.isEmpty()) {
                resultText.setText(R.string.search_none);
            } else {
                resultText.setText(getString(R.string.search_results, results.size()));
            }
        }
        adapter.notifyDataSetChanged();
    }
}
