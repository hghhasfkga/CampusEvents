/*
 * Projet       : CampusEvents - Gestion des événements universitaires
 * Fichier      : ProfileActivity.java
 * Description  : Profil utilisateur (F6) : informations, préférences et déconnexion.
 * Responsable(s) :
 * - Ait bouhou Hamza
 * - Belkoubbi Anas
 * - Ait seddik Imane
 * - El Fanaoui Mariya
 */

package com.example.campusevents;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;

import com.example.campusevents.data.SessionManager;
import com.example.campusevents.util.UiUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Affiche le nom, la filière et l'e-mail de l'étudiant connecté.
 * Les préférences de notification sont conservées dans les SharedPreferences.
 */
public class ProfileActivity extends BaseActivity {

    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        applySystemBarInsets(R.id.root);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(view -> finish());

        email = getIntent().getStringExtra(EventListActivity.EXTRA_EMAIL);
        if (email == null || email.isEmpty()) {
            email = SessionManager.getEmail(this);
        }
        String displayName = SessionManager.getDisplayName(this, email);

        TextView avatar = findViewById(R.id.text_avatar);
        TextView nameView = findViewById(R.id.text_profile_name);
        TextView programView = findViewById(R.id.text_profile_program);
        TextView emailView = findViewById(R.id.text_profile_email);
        CheckBox notifications = findViewById(R.id.check_notifications);

        avatar.setText(UiUtils.initials(displayName));
        nameView.setText(displayName);
        programView.setText(SessionManager.getAccountProgram(this, email));
        emailView.setText(email.isEmpty() ? getString(R.string.profile_email) : email);

        notifications.setChecked(SessionManager.areNotificationsEnabled(this));
        notifications.setOnCheckedChangeListener((buttonView, isChecked) ->
                SessionManager.setNotificationsEnabled(this, isChecked));

        findViewById(R.id.button_logout).setOnClickListener(view -> confirmLogout());
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_logout_title)
                .setMessage(R.string.dialog_logout_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.dialog_logout_confirm, (dialog, which) -> {
                    SessionManager.logout(this);
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .show();
    }
}
