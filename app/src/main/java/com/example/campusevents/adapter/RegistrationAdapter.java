/*
 * Projet       : CampusEvents - Gestion des événements universitaires
 * Fichier      : RegistrationAdapter.java
 * Description  : Adaptateur ArrayAdapter pour la liste « Mes inscriptions ».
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
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;

import com.example.campusevents.R;
import com.example.campusevents.model.Event;
import com.example.campusevents.util.UiUtils;

import java.util.List;

/**
 * Liste des inscriptions, avec un bouton d'actions rapides (voir / se désinscrire).
 */
public class RegistrationAdapter extends ArrayAdapter<Event> {

    /**
     * Callback déclenché lorsqu'un utilisateur touche le bouton « ⋮ » d'une ligne.
     */
    public interface OnMenuClickListener {
        void onMenuClick(View anchor, Event event);
    }

    private final LayoutInflater inflater;
    private final OnMenuClickListener listener;

    public RegistrationAdapter(@NonNull Context context, @NonNull List<Event> events,
                               @NonNull OnMenuClickListener listener) {
        super(context, 0, events);
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_registration, parent, false);
            holder = new ViewHolder();
            holder.categoryBar = convertView.findViewById(R.id.view_registration_bar);
            holder.title = convertView.findViewById(R.id.text_registration_title);
            holder.category = convertView.findViewById(R.id.text_registration_category);
            holder.dateTime = convertView.findViewById(R.id.text_registration_datetime);
            holder.location = convertView.findViewById(R.id.text_registration_location);
            holder.more = convertView.findViewById(R.id.button_registration_more);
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

        holder.more.setOnClickListener(v -> listener.onMenuClick(v, event));

        return convertView;
    }

    private static class ViewHolder {
        View categoryBar;
        TextView title;
        TextView category;
        TextView dateTime;
        TextView location;
        ImageButton more;
    }
}
