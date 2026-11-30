/*
 * Projet       : CampusEvents - Gestion des événements universitaires
 * Fichier      : SessionManager.java
 * Description  : Gestion de la session utilisateur et des préférences (SharedPreferences).
 * Responsable(s) :
 * - Ait bouhou Hamza
 * - Belkoubbi Anas
 * - Ait seddik Imane
 * - El Fanaoui Mariya
 */

package com.example.campusevents.data;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

/**
 * Sauvegarde l'utilisateur connecté, l'option « Se souvenir de moi » et les préférences.
 */
public final class SessionManager {

    private static final String PREFS_NAME = "campusevents_prefs";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_REMEMBER = "remember";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_NOTIFICATIONS = "notifications";

    private SessionManager() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void saveLogin(Context context, String email, String password, boolean remember) {
        SharedPreferences.Editor editor = prefs(context).edit()
                .putString(KEY_EMAIL, email)
                .putBoolean(KEY_REMEMBER, remember);
        if (remember) {
            editor.putString(KEY_PASSWORD, password);
        } else {
            editor.remove(KEY_PASSWORD);
        }
        editor.apply();
    }

    public static boolean isRemembered(Context context) {
        return prefs(context).getBoolean(KEY_REMEMBER, false);
    }

    public static String getEmail(Context context) {
        return prefs(context).getString(KEY_EMAIL, "");
    }

    public static String getRememberedPassword(Context context) {
        return prefs(context).getString(KEY_PASSWORD, "");
    }

    public static String getDisplayName(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Étudiant EMSI";
        }
        String local = email.trim();
        int at = local.indexOf('@');
        if (at > 0) {
            local = local.substring(0, at);
        }
        String[] parts = local.split("[._\\-]");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                builder.append(part.substring(1).toLowerCase(Locale.ROOT));
            }
        }
        String name = builder.toString().trim();
        return name.isEmpty() ? "Étudiant EMSI" : name;
    }

    public static String getProgram(Context context) {
        return prefs(context).getString("program", "Génie Informatique — 3ᵉ année");
    }

    public static boolean areNotificationsEnabled(Context context) {
        return prefs(context).getBoolean(KEY_NOTIFICATIONS, true);
    }

    public static void setNotificationsEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply();
    }

    public static void logout(Context context) {
        prefs(context).edit()
                .remove(KEY_EMAIL)
                .remove(KEY_PASSWORD)
                .remove(KEY_REMEMBER)
                .apply();
    }
}
