package com.s92069003.automarketv1;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Addvehicles extends AppCompatActivity {

    ImageView btn_notification;

    private EditText brandEditText, modelEditText, vehicleTypeEditText, fuelTypeEditText,
            gearTypeEditText, priceEditText, yearEditText, locationEditText, contactNumberEditText;
    private Button locationButton, updateButton;
    private FrameLayout imageContainer;
    private ImageView vehicleImageView;
    private Uri selectedImageUri;
    private DatabaseHelper dbHelper;

    // ActivityResultLauncher for image selection
    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    vehicleImageView.setImageURI(selectedImageUri);
                    vehicleImageView.setVisibility(View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_addvehicles);

        btn_notification = findViewById(R.id.btn_notification);

        // Initialize database helper
        dbHelper = new DatabaseHelper(this);

        // Initialize UI components
        initializeViews();
        setupBottomNavigation();
        setupButtonListeners();

        // Set click listener for notification button
        btn_notification.setOnClickListener(v -> {
            Intent intent = new Intent(Addvehicles.this, Notifications.class);
            startActivity(intent);
        });
    }

    private void initializeViews() {
        // EditText fields
        brandEditText = findViewById(R.id.brandtext);
        modelEditText = findViewById(R.id.modeltext);
        vehicleTypeEditText = findViewById(R.id.vehicletypetext);
        fuelTypeEditText = findViewById(R.id.fueltypetext);
        gearTypeEditText = findViewById(R.id.geartypetext);
        priceEditText = findViewById(R.id.priceEditText);
        yearEditText = findViewById(R.id.yearEditText);
        locationEditText = findViewById(R.id.locationEditText);
        contactNumberEditText = findViewById(R.id.contactNumberEditText);

        // Buttons
        locationButton = findViewById(R.id.locationButton);
        updateButton = findViewById(R.id.updateButton);

        // Image container
        imageContainer = findViewById(R.id.imageContainer);
        vehicleImageView = findViewById(R.id.vehicleImageView);
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        // Set the appropriate item as selected
        bottomNav.setSelectedItemId(R.id.navigation_add);

        // Set the navigation item selected listener
        bottomNav.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.navigation_add) {
                // Already on Add Vehicle screen
                return true;
            } else if (id == R.id.navigation_home) {
                startActivity(new Intent(Addvehicles.this, Homescreen.class));
                return true;
            } else if (id == R.id.navigation_profile) {
                startActivity(new Intent(Addvehicles.this, Profile.class));
                return true;
            }
            return false;
        });
    }

    private void setupButtonListeners() {
        // Image selection click listener
        imageContainer.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickImageLauncher.launch(intent);
        });

        // Location button click listener
        locationButton.setOnClickListener(v -> {
            // This could launch a map interface or get current location
            // For now, just show a toast
            Toast.makeText(this, "Location functionality to be implemented", Toast.LENGTH_SHORT).show();
        });

        // Update (Save) button click listener
        updateButton.setOnClickListener(v -> {
            saveVehicleData();
        });
    }

    private void saveVehicleData() {
        // Validate inputs
        if (!validateInputs()) {
            return;
        }

        try {
            // Get values from form
            String brand = brandEditText.getText().toString().trim();
            String model = modelEditText.getText().toString().trim();
            String vehicleType = vehicleTypeEditText.getText().toString().trim();
            String fuelType = fuelTypeEditText.getText().toString().trim();
            String gearType = gearTypeEditText.getText().toString().trim();
            double price = Double.parseDouble(priceEditText.getText().toString().trim());
            int year = Integer.parseInt(yearEditText.getText().toString().trim());
            String location = locationEditText.getText().toString().trim();
            String contactNumber = contactNumberEditText.getText().toString().trim();

            // Save image if selected
            String imagePath = "";
            if (selectedImageUri != null) {
                imagePath = saveImageToInternalStorage(selectedImageUri);
            }

            // Create Vehicle object
            Vehicle vehicle = new Vehicle(
                    brand, model, vehicleType, fuelType, gearType,
                    price, year, location, contactNumber, imagePath
            );

            // Save to database
            long id = dbHelper.addVehicle(vehicle);

            if (id > 0) {
                Toast.makeText(this, "Vehicle added successfully!", Toast.LENGTH_SHORT).show();
                clearForm();

                // Optionally navigate to home screen
                startActivity(new Intent(Addvehicles.this, Homescreen.class));
            } else {
                Toast.makeText(this, "Failed to add vehicle", Toast.LENGTH_SHORT).show();
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid number values", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateInputs() {
        if (brandEditText.getText().toString().trim().isEmpty()) {
            brandEditText.setError("Brand is required");
            return false;
        }

        if (modelEditText.getText().toString().trim().isEmpty()) {
            modelEditText.setError("Model is required");
            return false;
        }

        if (priceEditText.getText().toString().trim().isEmpty()) {
            priceEditText.setError("Price is required");
            return false;
        }

        if (yearEditText.getText().toString().trim().isEmpty()) {
            yearEditText.setError("Year is required");
            return false;
        }

        // Add more validations as needed

        return true;
    }

    private String saveImageToInternalStorage(Uri imageUri) {
        try {
            // Create a file to save the image
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "vehicle_" + timeStamp + ".jpg";
            File storageDir = getFilesDir();
            File imageFile = new File(storageDir, fileName);

            // Copy the image data to the file
            try (InputStream inputStream = getContentResolver().openInputStream(imageUri);
                 OutputStream outputStream = new FileOutputStream(imageFile)) {

                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }

            return imageFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
            return "";
        }
    }

    private void clearForm() {
        brandEditText.setText("");
        modelEditText.setText("");
        vehicleTypeEditText.setText("");
        fuelTypeEditText.setText("");
        gearTypeEditText.setText("");
        priceEditText.setText("");
        yearEditText.setText("");
        locationEditText.setText("");
        contactNumberEditText.setText("");
        vehicleImageView.setImageDrawable(null);
        vehicleImageView.setVisibility(View.GONE);
        selectedImageUri = null;
    }
}