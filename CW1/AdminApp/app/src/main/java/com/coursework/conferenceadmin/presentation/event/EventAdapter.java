package com.coursework.conferenceadmin.presentation.event;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.coursework.conferenceadmin.R;
import com.coursework.conferenceadmin.domain.model.Event;

import java.util.List;

/**
 * Shows events as cards (item_event.xml). Used by the event list and the search screen.
 */
public class EventAdapter extends ArrayAdapter<Event> {

    public EventAdapter(Context context, List<Event> events) {
        super(context, 0, events);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_event, parent, false);
        }

        Event event = getItem(position);
        Context context = getContext();

        TextView nameText = convertView.findViewById(R.id.nameText);
        TextView typeText = convertView.findViewById(R.id.typeText);
        TextView dateText = convertView.findViewById(R.id.dateText);
        TextView organiserText = convertView.findViewById(R.id.organiserText);
        TextView statusText = convertView.findViewById(R.id.statusText);
        TextView sessionCountText = convertView.findViewById(R.id.sessionCountText);

        nameText.setText(event.getName());
        dateText.setText(context.getString(R.string.field_date, event.getDate()));
        organiserText.setText(context.getString(R.string.field_organiser, event.getOrganiser()));
        showLabel(typeText, event.getType(), getTypeColour(event.getType()));
        showLabel(statusText, event.getStatus(), getStatusColour(event.getStatus()));
        sessionCountText.setText(context.getResources().getQuantityString(
                R.plurals.session_count, event.getSessionCount(), event.getSessionCount()));

        return convertView;
    }

    private void showLabel(TextView label, String text, int colourId) {
        label.setText(text);
        label.setBackgroundColor(ContextCompat.getColor(getContext(), colourId));
    }

    /** Colour resource for an event type (also used by EventDetailsActivity). */
    public static int getTypeColour(String type) {
        if (type.equals("Conference")) {
            return R.color.type_conference;
        } else if (type.equals("Workshop")) {
            return R.color.type_workshop;
        } else if (type.equals("Seminar")) {
            return R.color.type_seminar;
        } else if (type.equals("Social")) {
            return R.color.type_social;
        } else {
            return R.color.type_other;
        }
    }

    /** Colour resource for an event status (also used by EventDetailsActivity). */
    public static int getStatusColour(String status) {
        if (status.equals("Completed")) {
            return R.color.status_completed;
        } else if (status.equals("Cancelled")) {
            return R.color.status_cancelled;
        } else {
            return R.color.status_upcoming;
        }
    }
}
