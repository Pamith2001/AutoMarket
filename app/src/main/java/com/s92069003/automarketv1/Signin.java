package com.s92069003.automarketv1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.Executor;

public class Signin extends AppCompatActivity {

    // UI elements
    TextInputLayout log_username, log_password;
    Button log_signinBtn, signupBtn;

    // Database Helper
    private DatabaseHelper databaseHelper;

    // SharedPreferences for storing login session
    SharedPreferences sharedPreferences;
    private static final String SHARED_PREF_NAME = "user_session";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signin);

        databaseHelper = new DatabaseHelper(this);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences(SHARED_PREF_NAME, MODE_PRIVATE);

        log_username = findViewById(R.id.log_username);
        log_password = findViewById(R.id.log_password);
        log_signinBtn = findViewById(R.id.log_signinBtn);
        signupBtn = findViewById(R.id.signup);

        log_signinBtn.setOnClickListener(v -> loginUser());
        signupBtn.setOnClickListener(v -> startActivity(new Intent(Signin.this, Signup.class)));

        // Check if user is already logged in
        if (isUserLoggedIn()) {
            navigateToHome();
            return;
        }

        // Start biometric authentication
        authenticateUser();
    }

    private boolean isUserLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    private void authenticateUser() {
        BiometricManager biometricManager = BiometricManager.from(this);
        if (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                == BiometricManager.BIOMETRIC_SUCCESS) {

            Executor executor = ContextCompat.getMainExecutor(this);
            BiometricPrompt biometricPrompt = new BiometricPrompt(this, executor,
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            super.onAuthenticationSucceeded(result);
                            autoLogin();
                        }

                        @Override
                        public void onAuthenticationFailed() {
                            super.onAuthenticationFailed();
                            Toast.makeText(Signin.this, "Fingerprint not recognized", Toast.LENGTH_SHORT).show();
                        }
                    });

            BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Fingerprint Authentication")
                    .setSubtitle("Use fingerprint to sign in")
                    .setNegativeButtonText("Cancel")
                    .build();

            biometricPrompt.authenticate(promptInfo);
        }
    }

    private void autoLogin() {
        // Check if there's a saved username from previous login
        String savedUsername = sharedPreferences.getString(KEY_USERNAME, null);

        if (savedUsername != null) {
            // Get user data from database
            User user = databaseHelper.getUser(savedUsername);
            if (user != null) {
                log_username.getEditText().setText(user.getUsername());
                log_password.getEditText().setText(user.getPassword());
                loginUser();
            }
        } else {
            // Fallback to get last logged in user
            User user = databaseHelper.getLastLoggedInUser();
            if (user != null) {
                log_username.getEditText().setText(user.getUsername());
                log_password.getEditText().setText(user.getPassword());
                loginUser();
            }
        }
    }

    private void loginUser() {
        String username = log_username.getEditText().getText().toString().trim();
        String password = log_password.getEditText().getText().toString().trim();

        if (username.isEmpty()) {
            log_username.setError("Username is required");
            return;
        }
        if (password.isEmpty()) {
            log_password.setError("Password is required");
            return;
        }

        if (databaseHelper.checkUser(username, password)) {
            // Save login session to SharedPreferences
            saveLoginSession(username);

            Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();
            navigateToHome();
        } else {
            Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveLoginSession(String username) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_USERNAME, username);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    private void navigateToHome() {
        Intent intent = new Intent(Signin.this, Homescreen.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}