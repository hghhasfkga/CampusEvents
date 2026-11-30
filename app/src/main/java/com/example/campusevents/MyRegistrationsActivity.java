/*
 * Projet       : CampusEvents - Gestion des événements universitaires
 * Fichier      : MyRegistrationsActivity.java
 * Description  : Liste des inscriptions (F5) avec désinscription via AlertDialog.
 * Responsable(s) :
 * - Ait bouhou Hamza
 * - Belkoubbi Anas
 * - Ait seddik Imane
 * - El Fanaoui Mariya
 */

package com.example.campusevents;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;

import com.example.campusevents.adapter.RegistrationAdapter;
import com.example.campusevents.data.EventRepository;
import com.example.campusevents.model.Event;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Présente les événements auxquels l'utilisateur est inscrit et permet de se désinscrire.
 */
public class MyRegistrationsActivity extends BaseActivity
        implements RegistrationAdapter.OnMenuClickListener {

    private EventRepository repository;
    private RegistrationAdapter adapter;
    private ListView registrationList;
    private View emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_registrations);
        applySystemBarInsets(R.id.root);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(view -> finish());

        repository = EventRepository.getInstance();
        registrationList = findViewById(R.id.list_registrations);
        emptyView = findViewById(R.id.empty_registrations);

        adapter = new RegistrationAdapter(this, new ArrayList<>(), this);
        registrationList.setAdapter(adapter);
        registrationList.setOnItemClickListener((parent, view, position, id) -> {
            Event event = adapter.getItem(position);
            if (event != null) {
                openDetail(event);
            }
        });

        String incomingTitle = getIntent().getStringExtra(EventDetailActivity.EXTRA_EVENT_TITLE);
        if (incomingTitle != null) {
            Toast.makeText(this, getString(R.string.toast_registered, incomingTitle),
                    Toast.LENGTH_SHORT).show();
        }

        updateSubtitle(0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshRegistrations();
    }

    private void refreshRegistrations() {
        List<Event> events = repository.getRegisteredEvents();
        adapter.clear();
        adapter.addAll(events);
        adapter.notifyDataSetChanged();
        emptyView.setVisibility(events.isEmpty() ? View.VISIBLE : View.GONE);
        updateSubtitle(events.size());
    }

    private void updateSubtitle(int count) {
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setSubtitle(getResources().getQuantityString(
                R.plurals.registrations_subtitle, count, count));
    }

    private void openDetail(Event event) {
        Intent intent = new Intent(this, EventDetailActivity.class);
        intent.putExtra(EventDetailActivity.EXTRA_EVENT_ID, event.getId());
        intent.putExtra(EventDetailActivity.EXTRA_EVENT_TITLE, event.getTitle());
        startActivity(intent);
    }

    @Override
    public void onMenuClick(View anchor, Event event) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        popupMenu.inflate(R.menu.menu_registration_item);
        popupMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_view) {
                openDetail(event);
                return true;
            }
            if (itemId == R.id.action_unregister) {
                confirmUnregister(event);
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    private void confirmUnregister(Event event) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_unregister_title)
                .setMessage(getString(R.string.dialog_unregister_message, event.getTitle()))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.dialog_unregister_confirm, (dialog, which) -> {
                    if (repository.unregister(event.getId())) {
                        Toast.makeText(this, R.string.toast_unregistered, Toast.LENGTH_SHORT).show();
                        refreshRegistrations();
                    }
                })
                .show();
    }
}
