package com.s92069003.automarketv1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;

public class Profile extends AppCompatActivity {

    Button prof_signoutBtn;
    ImageView btn_notification;

    // Text input fields
    TextInputEditText usernameEditText, emailEditText, phoneEditText, locationEditText;

    // Database helper
    DatabaseHelper databaseHelper;

    // SharedPreferences for storing login session
    SharedPreferences sharedPreferences;
    private static final String SHARED_PREF_NAME = "user_session";
    private static final String KEY_USERNAME = "username";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        // Initialize database helper
        databaseHelper = new DatabaseHelper(this);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences(SHARED_PREF_NAME, MODE_PRIVATE);

        // Initialize buttons
        btn_notification = findViewById(R.id.btn_notification);
        prof_signoutBtn = findViewById(R.id.prof_signoutBtn);

        // Initialize text input fields
        usernameEditText = findViewById(R.id.usernameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        locationEditText = findViewById(R.id.locationEditText);

        // Load user data
        loadUserData();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        // Set the profile item as selected
        bottomNav.setSelectedItemId(R.id.navigation_profile);

        // Set the navigation item selected listener
        bottomNav.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.navigation_profile) {
                return true;
            } else if (id == R.id.navigation_add) {
                startActivity(new Intent(Profile.this, Addvehicles.class));
                return true;
            } else if (id == R.id.navigation_home) {
                startActivity(new Intent(Profile.this, Homescreen.class));
                return true;
            }
            return false;
        });

        // Set click listener for notification button
        btn_notification.setOnClickListener(v -> {
            Intent intent = new Intent(Profile.this, Notifications.class);
            startActivity(intent);
        });

        // Set click listener for sign-out button
        prof_signoutBtn.setOnClickListener(v -> {
            signOutUser();
        });
    }

    private void loadUserData() {
        // Get the logged-in username from SharedPreferences
        String loggedInUsername = sharedPreferences.getString(KEY_USERNAME, null);

        if (loggedInUsername != null) {
            // Get user data from database
            User user = databaseHelper.getUser(loggedInUsername);

            if (user != null) {
                // Display user data in the text fields
                usernameEditText.setText(user.getUsername());
                emailEditText.setText(user.getEmail());
                phoneEditText.setText(user.getPhone());
                locationEditText.setText(user.getLocation());

                // Make fields non-editable (display only)
                usernameEditText.setEnabled(false);
                emailEditText.setEnabled(false);
                phoneEditText.setEnabled(false);
                locationEditText.setEnabled(false);

            } else {
                Toast.makeText(this, "Failed to load user data", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show();
            // Redirect to login screen
            redirectToLogin();
        }
    }

    private void signOutUser() {
        // Clear SharedPreferences
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        Toast.makeText(this, "Signed out successfully", Toast.LENGTH_SHORT).show();

        // Redirect to login screen
        redirectToLogin();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(Profile.this, Signin.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}