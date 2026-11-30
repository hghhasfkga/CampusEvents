/*
 * Projet       : CampusEvents - Gestion des événements universitaires
 * Fichier      : LoginActivity.java
 * Description  : Interface d'authentification (F1) avec vérification des champs.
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
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.example.campusevents.data.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Écran de connexion : saisie de l'e-mail et du mot de passe, option
 * « Se souvenir de moi », puis navigation vers la liste des événements.
 */
public class LoginActivity extends BaseActivity {

    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;
    private CheckBox rememberCheck;

    private final ActivityResultLauncher<Intent> signUpLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String email = result.getData().getStringExtra(SignUpActivity.EXTRA_EMAIL);
                    if (email != null) {
                        emailLayout.setError(null);
                        passwordLayout.setError(null);
                        emailInput.setText(email);
                        passwordInput.setText("");
                        passwordInput.requestFocus();
                        Toast.makeText(this, R.string.toast_account_created,
                                Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        applySystemBarInsets(R.id.root);

        emailLayout = findViewById(R.id.layout_email);
        passwordLayout = findViewById(R.id.layout_password);
        emailInput = findViewById(R.id.input_email);
        passwordInput = findViewById(R.id.input_password);
        rememberCheck = findViewById(R.id.check_remember);

        prefillFields();

        findViewById(R.id.button_login).setOnClickListener(view -> attemptLogin());
        findViewById(R.id.button_signup).setOnClickListener(view ->
                signUpLauncher.launch(new Intent(this, SignUpActivity.class)));
        passwordInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });
    }

    private void prefillFields() {
        String savedEmail = SessionManager.getEmail(this);
        boolean remembered = SessionManager.isRemembered(this);
        rememberCheck.setChecked(remembered);
        if (!savedEmail.isEmpty()) {
            emailInput.setText(savedEmail);
        }
        if (remembered) {
            passwordInput.setText(SessionManager.getRememberedPassword(this));
        }
    }

    private void attemptLogin() {
        emailLayout.setError(null);
        passwordLayout.setError(null);

        String email = textOf(emailInput);
        String password = textOf(passwordInput);
        boolean valid = true;
        boolean emailValid = false;

        if (email.isEmpty()) {
            emailLayout.setError(getString(R.string.error_email_required));
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.error_email_invalid));
            valid = false;
        } else {
            emailValid = true;
        }

        if (password.isEmpty()) {
            passwordLayout.setError(getString(R.string.error_password_required));
            valid = false;
        } else if (password.length() < 4) {
            passwordLayout.setError(getString(R.string.error_password_short));
            valid = false;
        } else if (emailValid && !SessionManager.validateCredentials(this, email, password)) {
            passwordLayout.setError(getString(R.string.error_invalid_credentials));
            valid = false;
        }

        if (!valid) {
            return;
        }

        boolean remember = rememberCheck.isChecked();
        SessionManager.saveLogin(this, email, password, remember);

        String displayName = SessionManager.getDisplayName(this, email);
        Toast.makeText(this, getString(R.string.toast_welcome, displayName), Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, EventListActivity.class);
        intent.putExtra(EventListActivity.EXTRA_EMAIL, email);
        intent.putExtra(EventListActivity.EXTRA_DISPLAY_NAME, displayName);
        startActivity(intent);
        finish();
    }

    private String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
