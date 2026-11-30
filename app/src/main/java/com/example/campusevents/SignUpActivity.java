/*
 * Projet       : CampusEvents - Gestion des événements universitaires
 * Fichier      : SignUpActivity.java
 * Description  : Création de compte (complément F1) avec validation des champs.
 * Responsable(s) :
 * - Ait bouhou Hamza
 * - Belkoubbi Anas
 * - Ait seddik Imane
 * - El Fanaoui Mariya
 */

package com.example.campusevents;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.example.campusevents.data.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Formulaire d'inscription : nom complet, e-mail, filière (Spinner),
 * mot de passe et confirmation. Le compte est conservé dans les
 * SharedPreferences, puis l'e-mail est renvoyé à l'écran de connexion.
 */
public class SignUpActivity extends BaseActivity {

    public static final String EXTRA_EMAIL = "extra_signup_email";

    private TextInputLayout nameLayout;
    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout confirmLayout;
    private TextInputEditText nameInput;
    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;
    private TextInputEditText confirmInput;
    private Spinner programSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
        applySystemBarInsets(R.id.root);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_signup);
        toolbar.setNavigationOnClickListener(view -> finish());

        nameLayout = findViewById(R.id.layout_name);
        emailLayout = findViewById(R.id.layout_signup_email);
        passwordLayout = findViewById(R.id.layout_signup_password);
        confirmLayout = findViewById(R.id.layout_confirm_password);
        nameInput = findViewById(R.id.input_name);
        emailInput = findViewById(R.id.input_signup_email);
        passwordInput = findViewById(R.id.input_signup_password);
        confirmInput = findViewById(R.id.input_confirm_password);
        programSpinner = findViewById(R.id.spinner_program);

        setupProgramSpinner();

        findViewById(R.id.button_signup).setOnClickListener(view -> attemptSignUp());
        findViewById(R.id.link_login).setOnClickListener(view -> finish());
        confirmInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptSignUp();
                return true;
            }
            return false;
        });
    }

    private void setupProgramSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.signup_programs, R.layout.spinner_item);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        programSpinner.setAdapter(adapter);
    }

    private void attemptSignUp() {
        nameLayout.setError(null);
        emailLayout.setError(null);
        passwordLayout.setError(null);
        confirmLayout.setError(null);

        String name = textOf(nameInput);
        String email = textOf(emailInput);
        String password = textOf(passwordInput);
        String confirm = textOf(confirmInput);
        boolean valid = true;

        if (name.length() < 2) {
            nameLayout.setError(getString(R.string.error_name_required));
            valid = false;
        }

        if (email.isEmpty()) {
            emailLayout.setError(getString(R.string.error_email_required));
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.error_email_invalid));
            valid = false;
        } else if (SessionManager.hasAccount(this, email)) {
            emailLayout.setError(getString(R.string.error_email_exists));
            valid = false;
        }

        if (password.isEmpty()) {
            passwordLayout.setError(getString(R.string.error_password_required));
            valid = false;
        } else if (password.length() < 4) {
            passwordLayout.setError(getString(R.string.error_password_short));
            valid = false;
        }

        if (confirm.isEmpty()) {
            confirmLayout.setError(getString(R.string.error_confirm_required));
            valid = false;
        } else if (!confirm.equals(password)) {
            confirmLayout.setError(getString(R.string.error_password_mismatch));
            valid = false;
        }

        if (!valid) {
            return;
        }

        Object selected = programSpinner.getSelectedItem();
        String program = selected == null
                ? getString(R.string.label_program)
                : selected.toString();

        if (!SessionManager.registerAccount(this, name, email, password, program)) {
            emailLayout.setError(getString(R.string.error_email_exists));
            return;
        }

        Intent result = new Intent();
        result.putExtra(EXTRA_EMAIL, email);
        setResult(RESULT_OK, result);
        finish();
    }

    private String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
