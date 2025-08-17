package com.s92069003.automarketv1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class Signup extends AppCompatActivity {

    TextInputEditText inputUsername, inputEmail, inputPhone, inputLocation;
    Button signinBtn, signupBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Initialize fields
        inputUsername = findViewById(R.id.signup_username);
        inputEmail = findViewById(R.id.signup_email);
        inputPhone = findViewById(R.id.signup_phone);
        inputLocation = findViewById(R.id.signup_location);
        signupBtn = findViewById(R.id.signup_button);
        signinBtn = findViewById(R.id.reg_signinBtn);

        signinBtn.setOnClickListener(v -> startActivity(new Intent(Signup.this, Signin.class)));

        // On click
        signupBtn.setOnClickListener(v -> {
            String username = inputUsername.getText().toString().trim();
            String email = inputEmail.getText().toString().trim();
            String phone = inputPhone.getText().toString().trim();
            String location = inputLocation.getText().toString().trim();

            // Basic validation
            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(email)
                    || TextUtils.isEmpty(phone) || TextUtils.isEmpty(location)) {
                Toast.makeText(Signup.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save data to SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("user_profile", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("username", username);
            editor.putString("email", email);
            editor.putString("phone", phone);
            editor.putString("location", location);
            editor.apply();

            Toast.makeText(Signup.this, "Signup Successful", Toast.LENGTH_SHORT).show();

            // Redirect to Home or Profile
            Intent intent = new Intent(Signup.this, Homescreen.class);
            startActivity(intent);
            finish();
        });
    }
}
