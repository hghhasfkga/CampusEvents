/*
 * Projet       : CampusEvents - Gestion des événements universitaires
 * Fichier      : EventDetailActivity.java
 * Description  : Détail d'un événement (F3) et inscription avec AlertDialog.
 * Responsable(s) :
 * - Ait bouhou Hamza
 * - Belkoubbi Anas
 * - Ait seddik Imane
 * - El Fanaoui Mariya
 */

package com.example.campusevents;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import com.example.campusevents.data.EventRepository;
import com.example.campusevents.model.Event;
import com.example.campusevents.util.UiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Affiche toutes les informations d'un événement et gère l'inscription.
 */
public class EventDetailActivity extends BaseActivity {

    public static final String EXTRA_EVENT_ID = "extra_event_id";
    public static final String EXTRA_EVENT_TITLE = "extra_event_title";

    private EventRepository repository;
    private Event event;
    private TextView categoryView;
    private TextView titleView;
    private TextView typeView;
    private TextView dateView;
    private TextView timeView;
    private TextView locationView;
    private TextView seatsView;
    private TextView descriptionView;
    private MaterialButton registerButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);
        applySystemBarInsets(R.id.root);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(view -> finish());
        toolbar.inflateMenu(R.menu.menu_event_detail);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_share) {
                UiUtils.shareEvent(this, event);
                return true;
            }
            return false;
        });

        repository = EventRepository.getInstance();
        String eventId = getIntent().getStringExtra(EXTRA_EVENT_ID);
        event = repository.findEvent(eventId);
        if (event == null) {
            Toast.makeText(this, R.string.detail_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        categoryView = findViewById(R.id.text_detail_category);
        titleView = findViewById(R.id.text_detail_title);
        typeView = findViewById(R.id.text_detail_type);
        dateView = findViewById(R.id.text_detail_date);
        timeView = findViewById(R.id.text_detail_time);
        locationView = findViewById(R.id.text_detail_location);
        seatsView = findViewById(R.id.text_detail_seats);
        descriptionView = findViewById(R.id.text_detail_description);
        registerButton = findViewById(R.id.button_register);

        findViewById(R.id.button_back).setOnClickListener(view -> finish());
        findViewById(R.id.button_share).setOnClickListener(view -> UiUtils.shareEvent(this, event));
        registerButton.setOnClickListener(view -> onRegisterClicked());

        bindEvent();
    }

    private void bindEvent() {
        categoryView.setText(UiUtils.categoryLabel(this, event.getCategory()));
        ViewCompat.setBackgroundTintList(categoryView,
                android.content.res.ColorStateList.valueOf(
                        UiUtils.categoryColor(this, event.getCategory())));

        titleView.setText(event.getTitle());
        typeView.setText(UiUtils.typeLabel(this, event.getType()));
        dateView.setText(event.getDate());
        timeView.setText(event.getTime());
        locationView.setText(event.getLocation());
        descriptionView.setText(event.getDescription());

        int remaining = event.getRemainingSeats();
        seatsView.setText(getResources().getQuantityString(
                R.plurals.detail_seats_format, remaining, remaining, event.getSeats()));
        seatsView.setTextColor(ContextCompat.getColor(this,
                remaining > 0 ? R.color.text_primary : R.color.danger));

        updateRegisterButton();
    }

    private void updateRegisterButton() {
        if (repository.isRegistered(event.getId())) {
            registerButton.setText(R.string.action_registered);
            registerButton.setEnabled(false);
        } else if (event.isFull()) {
            registerButton.setText(R.string.seats_full);
            registerButton.setEnabled(false);
        } else {
            registerButton.setText(R.string.action_register);
            registerButton.setEnabled(true);
        }
    }

    private void onRegisterClicked() {
        if (repository.isRegistered(event.getId())) {
            Toast.makeText(this, R.string.toast_already_registered, Toast.LENGTH_SHORT).show();
            return;
        }
        if (event.isFull()) {
            Toast.makeText(this, R.string.toast_event_full, Toast.LENGTH_SHORT).show();
            return;
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_register_title)
                .setMessage(getString(R.string.dialog_register_message, event.getTitle()))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.dialog_register_confirm, (dialog, which) -> {
                    if (repository.register(event.getId())) {
                        Toast.makeText(this,
                                getString(R.string.toast_registered, event.getTitle()),
                                Toast.LENGTH_SHORT).show();
                        bindEvent();
                        Intent intent = new Intent(this, MyRegistrationsActivity.class);
                        intent.putExtra(EXTRA_EVENT_TITLE, event.getTitle());
                        startActivity(intent);
                    } else {
                        Toast.makeText(this, R.string.toast_event_full, Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Rafraîchit les places restantes et l'état du bouton après une
        // inscription ou une désinscription effectuée dans un autre écran.
        if (event != null && repository != null) {
            bindEvent();
        }
    }
}