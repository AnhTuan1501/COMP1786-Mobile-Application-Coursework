package com.example.eventmanager;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.util.List;

/**
 * Shows each Event in the ListView using the item_event.xml card.
 */
public class EventAdapter extends ArrayAdapter<Event> {

    public EventAdapter(Context context, List<Event> events) {
        super(context, 0, events);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        // Reuse the old row if Android gives us one, otherwise create a new row
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_event, parent, false);
        }

        Event event = getItem(position);

        TextView nameText = convertView.findViewById(R.id.nameText);
        TextView typeText = convertView.findViewById(R.id.typeText);
        TextView dateText = convertView.findViewById(R.id.dateText);
        TextView locationText = convertView.findViewById(R.id.locationText);
        TextView organiserText = convertView.findViewById(R.id.organiserText);

        nameText.setText(event.getName());
        typeText.setText(event.getType());
        typeText.setBackgroundColor(ContextCompat.getColor(getContext(), getTypeColour(event.getType())));
        dateText.setText(getContext().getString(R.string.card_date, event.getDate()));
        locationText.setText(getContext().getString(R.string.card_location, event.getLocation()));
        organiserText.setText(getContext().getString(R.string.card_organiser, event.getOrganiser()));

        TextView statusText = convertView.findViewById(R.id.statusText);
        statusText.setText(event.getStatus());
        statusText.setBackgroundColor(ContextCompat.getColor(getContext(), getStatusColour(event.getStatus())));

        return convertView;
    }

    private int getStatusColour(String status) {
        if (status.equals("Completed")) {
            return R.color.status_completed;
        } else if (status.equals("Cancelled")) {
            return R.color.status_cancelled;
        } else {
            return R.color.status_upcoming;
        }
    }

    // Each event type has its own colour so the list is easy to scan
    private int getTypeColour(String type) {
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
}
