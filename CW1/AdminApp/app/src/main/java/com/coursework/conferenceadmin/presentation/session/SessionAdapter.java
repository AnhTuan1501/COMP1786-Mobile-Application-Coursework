package com.coursework.conferenceadmin.presentation.session;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.coursework.conferenceadmin.R;
import com.coursework.conferenceadmin.domain.model.Session;

import java.util.List;

/**
 * Shows the sessions of an event as cards (item_session.xml).
 */
public class SessionAdapter extends ArrayAdapter<Session> {

    public SessionAdapter(Context context, List<Session> sessions) {
        super(context, 0, sessions);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_session, parent, false);
        }

        Session session = getItem(position);
        Context context = getContext();

        TextView timeText = convertView.findViewById(R.id.timeText);
        TextView nameText = convertView.findViewById(R.id.nameText);
        TextView metaText = convertView.findViewById(R.id.metaText);
        TextView typeText = convertView.findViewById(R.id.typeText);
        TextView idText = convertView.findViewById(R.id.idText);

        String speaker = session.getSpeaker().isEmpty() ? context.getString(R.string.no_speaker) : session.getSpeaker();
        String room = session.getRoom().isEmpty() ? context.getString(R.string.no_room) : session.getRoom();

        timeText.setText(session.getTime());
        nameText.setText(session.getName());
        metaText.setText(context.getString(R.string.session_meta, speaker, room));
        typeText.setText(session.getType());
        idText.setText(session.getCloudId());

        return convertView;
    }
}
