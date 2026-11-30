/*
 * Projet       : CampusEvents - Gestion des événements universitaires
 * Fichier      : EventAdapter.java
 * Description  : Adaptateur ArrayAdapter pour la liste des événements (ListView).
 * Responsable(s) :
 * - Ait bouhou Hamza
 * - Belkoubbi Anas
 * - Ait seddik Imane
 * - El Fanaoui Mariya
 */

package com.example.campusevents.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import com.example.campusevents.R;
import com.example.campusevents.model.Event;
import com.example.campusevents.util.UiUtils;

import java.util.List;

/**
 * Affiche chaque événement avec son titre, sa catégorie, sa date et ses places restantes.
 */
public class EventAdapter extends ArrayAdapter<Event> {

    private final LayoutInflater inflater;

    public EventAdapter(@NonNull Context context, @NonNull List<Event> events) {
        super(context, 0, events);
        this.inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_event, parent, false);
            holder = new ViewHolder();
            holder.categoryBar = convertView.findViewById(R.id.view_category_bar);
            holder.title = convertView.findViewById(R.id.text_event_title);
            holder.category = convertView.findViewById(R.id.text_event_category);
            holder.dateTime = convertView.findViewById(R.id.text_event_datetime);
            holder.location = convertView.findViewById(R.id.text_event_location);
            holder.seats = convertView.findViewById(R.id.text_event_seats);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Event event = getItem(position);
        if (event == null) {
            return convertView;
        }

        int color = UiUtils.categoryColor(getContext(), event.getCategory());
        ColorStateList colors = ColorStateList.valueOf(color);

        holder.title.setText(event.getTitle());
        holder.category.setText(UiUtils.categoryLabel(getContext(), event.getCategory()));
        ViewCompat.setBackgroundTintList(holder.category, colors);
        ViewCompat.setBackgroundTintList(holder.categoryBar, colors);

        holder.dateTime.setText(getContext().getString(R.string.event_datetime_format,
                event.getDate(), event.getTime()));
        holder.location.setText(event.getLocation());

        int remaining = event.getRemainingSeats();
        if (remaining > 0) {
            holder.seats.setText(getContext().getResources()
                    .getQuantityString(R.plurals.seats_remaining, remaining, remaining));
            holder.seats.setTextColor(ContextCompat.getColor(getContext(), R.color.success));
        } else {
            holder.seats.setText(R.string.seats_full);
            holder.seats.setTextColor(ContextCompat.getColor(getContext(), R.color.danger));
        }

        return convertView;
    }

    private static class ViewHolder {
        View categoryBar;
        TextView title;
        TextView category;
        TextView dateTime;
        TextView location;
        TextView seats;
    }
}
