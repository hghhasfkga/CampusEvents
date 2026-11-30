/*
 * Projet       : CampusEvents - Gestion des événements universitaires
 * Fichier      : EventListActivity.java
 * Description  : Consultation des événements (F2) : ListView, filtrage, menus et cycle de vie.
 * Responsable(s) :
 * - Ait bouhou Hamza
 * - Belkoubbi Anas
 * - Ait seddik Imane
 * - El Fanaoui Mariya
 */

package com.example.campusevents;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.PopupMenu;

import com.example.campusevents.adapter.EventAdapter;
import com.example.campusevents.data.EventRepository;
import com.example.campusevents.data.SessionManager;
import com.example.campusevents.model.Event;
import com.example.campusevents.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Liste principale : affichage des événements, filtrage par catégorie,
 * menu d'options, menu contextuel et accès aux autres écrans.
 */
public class EventListActivity extends BaseActivity {

    public static final String EXTRA_EMAIL = "extra_email";
    public static final String EXTRA_DISPLAY_NAME = "extra_display_name";

    private static final String STATE_CATEGORY = "state_category";
    private static final String TAG = "EventListActivity";

    private final ActivityResultLauncher<Intent> addEventLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    refreshEvents();
                    String title = result.getData().getStringExtra(AddEventActivity.EXTRA_EVENT_TITLE);
                    if (title != null) {
                        Toast.makeText(this, getString(R.string.toast_event_added, title),
                                Toast.LENGTH_SHORT).show();
                    }
                }
            });

    private EventRepository repository;
    private EventAdapter adapter;
    private ListView eventList;
    private Spinner categorySpinner;
    private View emptyState;
    private String displayName;
    private int selectedCategory = 0;
    private String[] categoryKeys;
    private String[] categoryLabels;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate()");
        setContentView(R.layout.activity_event_list);
        applySystemBarInsets(R.id.root);

        repository = EventRepository.getInstance();

        String email = getIntent().getStringExtra(EXTRA_EMAIL);
        if (email == null || email.isEmpty()) {
            email = SessionManager.getEmail(this);
        }
        if (email == null || email.isEmpty()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        displayName = getIntent().getStringExtra(EXTRA_DISPLAY_NAME);
        if (displayName == null) {
            displayName = SessionManager.getDisplayName(this, email);
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        updateSubtitle();

        eventList = findViewById(R.id.list_events);
        categorySpinner = findViewById(R.id.spinner_category);
        emptyState = findViewById(R.id.empty_state);

        if (savedInstanceState != null) {
            selectedCategory = savedInstanceState.getInt(STATE_CATEGORY, 0);
        }

        setupCategoryFilter();
        setupEventList();
        setupAddButton();

        categorySpinner.setSelection(selectedCategory);
        refreshEvents();
    }

    private void setupCategoryFilter() {
        String[] repositoryCategories = EventRepository.getCategories();
        categoryKeys = new String[repositoryCategories.length + 1];
        categoryLabels = new String[repositoryCategories.length + 1];
        categoryKeys[0] = null;
        categoryLabels[0] = getString(R.string.category_all);
        for (int i = 0; i < repositoryCategories.length; i++) {
            categoryKeys[i + 1] = repositoryCategories[i];
            categoryLabels[i + 1] = UiUtils.categoryLabel(this, repositoryCategories[i]);
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, R.layout.spinner_item, categoryLabels);
        spinnerAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        categorySpinner.setAdapter(spinnerAdapter);
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCategory = position;
                refreshEvents();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Aucun filtre sélectionné : on conserve la liste complète.
            }
        });
    }

    private void setupEventList() {
        adapter = new EventAdapter(this, new ArrayList<>());
        eventList.setAdapter(adapter);
        eventList.setOnItemClickListener((parent, view, position, id) -> {
            Event event = adapter.getItem(position);
            if (event != null) {
                openDetail(event);
            }
        });
        eventList.setOnItemLongClickListener((parent, view, position, id) -> {
            Event event = adapter.getItem(position);
            if (event != null) {
                showItemMenu(view, event);
                return true;
            }
            return false;
        });
    }

    private void setupAddButton() {
        findViewById(R.id.fab_add_event).setOnClickListener(view -> openAddEvent());
    }

    private void refreshEvents() {
        if (adapter == null) {
            return;
        }
        String key = selectedCategory <= 0 ? null : categoryKeys[selectedCategory];
        List<Event> events = repository.getEventsByCategory(key);
        adapter.clear();
        adapter.addAll(events);
        adapter.notifyDataSetChanged();
        boolean empty = events.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void updateSubtitle() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setSubtitle(
                    getString(R.string.toolbar_subtitle, displayName));
        }
    }

    private void openDetail(Event event) {
        Intent intent = new Intent(this, EventDetailActivity.class);
        intent.putExtra(EventDetailActivity.EXTRA_EVENT_ID, event.getId());
        intent.putExtra(EventDetailActivity.EXTRA_EVENT_TITLE, event.getTitle());
        startActivity(intent);
    }

    private void openAddEvent() {
        addEventLauncher.launch(new Intent(this, AddEventActivity.class));
    }

    private void showItemMenu(View anchor, Event event) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        popupMenu.inflate(R.menu.menu_event_item);
        popupMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_view) {
                openDetail(event);
                return true;
            }
            if (itemId == R.id.action_share) {
                UiUtils.shareEvent(this, event);
                return true;
            }
            return false;
        });
        popupMenu.show();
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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_event_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_add) {
            openAddEvent();
            return true;
        }
        if (itemId == R.id.action_registrations) {
            startActivity(new Intent(this, MyRegistrationsActivity.class));
            return true;
        }
        if (itemId == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        if (itemId == R.id.action_logout) {
            confirmLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_CATEGORY, selectedCategory);
        Log.d(TAG, "onSaveInstanceState() catégorie=" + selectedCategory);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart()");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume()");
        updateSubtitle();
        refreshEvents();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause()");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop()");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart()");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy()");
    }
}
