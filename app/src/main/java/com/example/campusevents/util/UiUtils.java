/*
 * Projet       : CampusEvents - Gestion des événements universitaires
 * Fichier      : UiUtils.java
 * Description  : Fonctions utilitaires de présentation (libellés, couleurs, initiales).
 * Responsable(s) :
 * - Ait bouhou Hamza
 * - Belkoubbi Anas
 * - Ait seddik Imane
 * - El Fanaoui Mariya
 */

package com.example.campusevents.util;

import android.content.Context;
import android.content.Intent;

import androidx.core.content.ContextCompat;

import com.example.campusevents.R;
import com.example.campusevents.model.Event;

/**
 * Centralise la correspondance entre les clés du modèle et les ressources visuelles.
 */
public final class UiUtils {

    private UiUtils() {
    }

    public static String categoryLabel(Context context, String category) {
        if (Event.CATEGORY_CONFERENCE.equals(category)) {
            return context.getString(R.string.category_conference);
        }
        if (Event.CATEGORY_ATELIER.equals(category)) {
            return context.getString(R.string.category_atelier);
        }
        if (Event.CATEGORY_SPORT.equals(category)) {
            return context.getString(R.string.category_sport);
        }
        if (Event.CATEGORY_CULTUREL.equals(category)) {
            return context.getString(R.string.category_culturel);
        }
        return category;
    }

    public static int categoryColor(Context context, String category) {
        int colorRes;
        if (Event.CATEGORY_ATELIER.equals(category)) {
            colorRes = R.color.category_atelier;
        } else if (Event.CATEGORY_SPORT.equals(category)) {
            colorRes = R.color.category_sport;
        } else if (Event.CATEGORY_CULTUREL.equals(category)) {
            colorRes = R.color.category_culturel;
        } else {
            colorRes = R.color.category_conference;
        }
        return ContextCompat.getColor(context, colorRes);
    }

    public static String typeLabel(Context context, String type) {
        if (Event.TYPE_ONLINE.equals(type)) {
            return context.getString(R.string.type_online);
        }
        return context.getString(R.string.type_onsite);
    }

    /**
     * Ouvre le sélecteur Android pour partager un événement (Intent implicite ACTION_SEND).
     */
    public static void shareEvent(Context context, Event event) {
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, event.getTitle());
        sendIntent.putExtra(Intent.EXTRA_TEXT,
                context.getString(R.string.share_text, event.getTitle(), event.getDate(),
                        event.getTime(), event.getLocation()));
        context.startActivity(Intent.createChooser(sendIntent,
                context.getString(R.string.share_chooser)));
    }

    public static String initials(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "CE";
        }
        String[] parts = name.trim().split("\\s+");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            builder.append(Character.toUpperCase(part.charAt(0)));
            if (builder.length() == 2) {
                break;
            }
        }
        return builder.length() == 0 ? "CE" : builder.toString();
    }
}
