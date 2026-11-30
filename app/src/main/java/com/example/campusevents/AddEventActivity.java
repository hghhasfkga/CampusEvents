/*
 * Projet       : CampusEvents - Gestion des événements universitaires
 * Fichier      : AddEventActivity.java
 * Description  : Formulaire de création d'un événement (F4) avec DatePickerDialog et TimePickerDialog.
 * Responsable(s) :
 * - Ait bouhou Hamza
 * - Belkoubbi Anas
 * - Ait seddik Imane
 * - El Fanaoui Mariya
 */

package com.example.campusevents;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.example.campusevents.data.EventRepository;
import com.example.campusevents.model.Event;
import com.example.campusevents.util.UiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Permet à l'organisateur de saisir un nouvel événement puis de revenir à la liste.
 */
public class AddEventActivity extends BaseActivity {

    public static final String EXTRA_EVENT_TITLE = "extra_event_title";
    public static final String EXTRA_EVENT_DATE = "extra_event_date";
    public static final String EXTRA_EVENT_TIME = "extra_event_time";
    public static final String EXTRA_EVENT_LOCATION = "extra_event_location";
    public static final String EXTRA_EVENT_CATEGORY = "extra_event_category";

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("d MMMM yyyy", Locale.FRENCH);

    private TextInputLayout titleLayout;
    private TextInputLayout locationLayout;
    private TextInputLayout descriptionLayout;
    private TextInputLayout seatsLayout;
    private TextInputEditText titleInput;
    private TextInputEditText locationInput;
    private TextInputEditText descriptionInput;
    private TextInputEditText seatsInput;
    private Spinner categorySpinner;
    private RadioButton onlineRadio;
    private MaterialButton dateButton;
    private MaterialButton timeButton;

    private String[] categoryKeys;
    private Calendar selectedDate;
    private Calendar selectedTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);
        applySystemBarInsets(R.id.root);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(view -> finish());

        titleLayout = findViewById(R.id.layout_event_title);
        locationLayout = findViewById(R.id.layout_location);
        descriptionLayout = findViewById(R.id.layout_description);
        seatsLayout = findViewById(R.id.layout_seats);
        titleInput = findViewById(R.id.input_event_title);
        locationInput = findViewById(R.id.input_location);
        descriptionInput = findViewById(R.id.input_description);
        seatsInput = findViewById(R.id.input_seats);
        categorySpinner = findViewById(R.id.spinner_event_category);
        onlineRadio = findViewById(R.id.radio_online);
        dateButton = findViewById(R.id.button_pick_date);
        timeButton = findViewById(R.id.button_pick_time);

        setupCategorySpinner();

        dateButton.setOnClickListener(view -> showDatePicker());
        timeButton.setOnClickListener(view -> showTimePicker());
        findViewById(R.id.button_save).setOnClickListener(view -> saveEvent());
    }

    private void setupCategorySpinner() {
        categoryKeys = EventRepository.getCategories();
        String[] labels = new String[categoryKeys.length];
        for (int i = 0; i < categoryKeys.length; i++) {
            labels[i] = UiUtils.categoryLabel(this, categoryKeys[i]);
        }
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, R.layout.spinner_item, labels);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
    }

    private void showDatePicker() {
        Calendar today = Calendar.getInstance();
        int year = selectedDate != null ? selectedDate.get(Calendar.YEAR) : today.get(Calendar.YEAR);
        int month = selectedDate != null ? selectedDate.get(Calendar.MONTH) : today.get(Calendar.MONTH);
        int day = selectedDate != null
                ? selectedDate.get(Calendar.DAY_OF_MONTH)
                : today.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(this, (view, pickedYear, pickedMonth, pickedDay) -> {
            selectedDate = Calendar.getInstance();
            selectedDate.set(pickedYear, pickedMonth, pickedDay);
            dateButton.setText(dateFormat.format(selectedDate.getTime()));
        }, year, month, day);
        dialog.show();
    }

    private void showTimePicker() {
        int hour = selectedTime != null ? selectedTime.get(Calendar.HOUR_OF_DAY) : 9;
        int minute = selectedTime != null ? selectedTime.get(Calendar.MINUTE) : 0;

        TimePickerDialog dialog = new TimePickerDialog(this, (view, pickedHour, pickedMinute) -> {
            selectedTime = Calendar.getInstance();
            selectedTime.set(Calendar.HOUR_OF_DAY, pickedHour);
            selectedTime.set(Calendar.MINUTE, pickedMinute);
            timeButton.setText(String.format(Locale.FRENCH, "%02d:%02d", pickedHour, pickedMinute));
        }, hour, minute, true);
        dialog.show();
    }

    private void saveEvent() {
        titleLayout.setError(null);
        locationLayout.setError(null);
        descriptionLayout.setError(null);
        seatsLayout.setError(null);

        String title = textOf(titleInput);
        String location = textOf(locationInput);
        String description = textOf(descriptionInput);
        String seatsText = textOf(seatsInput);

        boolean valid = true;

        if (title.isEmpty()) {
            titleLayout.setError(getString(R.string.error_title_required));
            valid = false;
        }
        if (location.isEmpty()) {
            locationLayout.setError(getString(R.string.error_location_required));
            valid = false;
        }
        if (description.isEmpty()) {
            descriptionLayout.setError(getString(R.string.error_description_required));
            valid = false;
        }

        int seats = -1;
        if (!seatsText.isEmpty()) {
            try {
                seats = Integer.parseInt(seatsText);
            } catch (NumberFormatException ignored) {
                seats = -1;
            }
        }
        if (seats <= 0 || seats > 10000) {
            seatsLayout.setError(getString(R.string.error_seats_invalid));
            valid = false;
        }

        if (selectedDate == null) {
            Toast.makeText(this, R.string.error_date_required, Toast.LENGTH_SHORT).show();
            valid = false;
        }
        if (selectedTime == null) {
            Toast.makeText(this, R.string.error_time_required, Toast.LENGTH_SHORT).show();
            valid = false;
        }

        if (!valid) {
            return;
        }

        String category = categoryKeys[categorySpinner.getSelectedItemPosition()];
        String type = onlineRadio.isChecked() ? Event.TYPE_ONLINE : Event.TYPE_ONSITE;
        String dateLabel = dateFormat.format(selectedDate.getTime());
        String timeLabel = String.format(Locale.FRENCH, "%02d:%02d",
                selectedTime.get(Calendar.HOUR_OF_DAY), selectedTime.get(Calendar.MINUTE));

        Event created = EventRepository.getInstance().addEvent(
                title, category, type, dateLabel, timeLabel, location, description, seats);

        Intent result = new Intent();
        result.putExtra(EXTRA_EVENT_TITLE, created.getTitle());
        result.putExtra(EXTRA_EVENT_DATE, created.getDate());
        result.putExtra(EXTRA_EVENT_TIME, created.getTime());
        result.putExtra(EXTRA_EVENT_LOCATION, created.getLocation());
        result.putExtra(EXTRA_EVENT_CATEGORY, created.getCategory());
        setResult(RESULT_OK, result);
        finish();
    }

    private String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
