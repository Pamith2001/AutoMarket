package com.s92069003.automarketv1;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;

public class VehicleDetailActivity extends AppCompatActivity {

    private ImageView vehicleImageView;
    private TextView brandTextView, modelTextView, vehicleTypeTextView, fuelTypeTextView;
    private TextView gearTypeTextView, priceTextView, yearTextView, locationTextView;
    private EditText brandEditText, modelEditText, vehicleTypeEditText, fuelTypeEditText;
    private EditText gearTypeEditText, priceEditText, yearEditText, locationEditText;
    private TextView placeholderText;
    private Button callButton, locationButton, editButton, updateButton, deleteButton;
    private ImageButton backButton;
    private DatabaseHelper dbHelper;
    private Vehicle vehicle;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_detail);

        // Initialize database helper
        dbHelper = new DatabaseHelper(this);

        // Initialize views
        initializeViews();

        // Set up back button
        backButton.setOnClickListener(v -> finish());

        // Get vehicle ID from intent
        int vehicleId = getIntent().getIntExtra("vehicle_id", -1);
        if (vehicleId == -1) {
            Toast.makeText(this, "Error: Vehicle not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load vehicle details
        loadVehicleDetails(vehicleId);

        // Set button listeners
        setupButtonListeners();
    }

    private void initializeViews() {
        vehicleImageView = findViewById(R.id.vehicleImageView);
        placeholderText = findViewById(R.id.placeholderText);

        // TextViews
        brandTextView = findViewById(R.id.brandTextView);
        modelTextView = findViewById(R.id.modelTextView);
        vehicleTypeTextView = findViewById(R.id.vehicleTypeTextView);
        fuelTypeTextView = findViewById(R.id.fuelTypeTextView);
        gearTypeTextView = findViewById(R.id.gearTypeTextView);
        priceTextView = findViewById(R.id.priceTextView);
        yearTextView = findViewById(R.id.yearTextView);
        locationTextView = findViewById(R.id.locationTextView);

        // EditTexts
        brandEditText = findViewById(R.id.brandEditText);
        modelEditText = findViewById(R.id.modelEditText);
        vehicleTypeEditText = findViewById(R.id.vehicleTypeEditText);
        fuelTypeEditText = findViewById(R.id.fuelTypeEditText);
        gearTypeEditText = findViewById(R.id.gearTypeEditText);
        priceEditText = findViewById(R.id.priceEditText);
        yearEditText = findViewById(R.id.yearEditText);
        locationEditText = findViewById(R.id.locationEditText);

        // Buttons
        callButton = findViewById(R.id.callButton);
        locationButton = findViewById(R.id.locationButton);
        editButton = findViewById(R.id.editButton);
        updateButton = findViewById(R.id.updateButton);
        deleteButton = findViewById(R.id.deleteButton);
        backButton = findViewById(R.id.backButton);
    }

    private void loadVehicleDetails(int vehicleId) {
        vehicle = dbHelper.getVehicle(vehicleId);

        if (vehicle == null) {
            Toast.makeText(this, "Vehicle not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set data to TextViews
        brandTextView.setText(vehicle.getBrand());
        modelTextView.setText(vehicle.getModel());
        vehicleTypeTextView.setText(vehicle.getVehicleType());
        fuelTypeTextView.setText(vehicle.getFuelType());
        gearTypeTextView.setText(vehicle.getGearType());
        priceTextView.setText(String.format("Price: $%.2f", vehicle.getPrice()));
        yearTextView.setText(String.format("Year: %d", vehicle.getYear()));
        locationTextView.setText(String.format("Location: %s", vehicle.getLocation()));

        // Set data to EditTexts (for editing)
        brandEditText.setText(vehicle.getBrand());
        modelEditText.setText(vehicle.getModel());
        vehicleTypeEditText.setText(vehicle.getVehicleType());
        fuelTypeEditText.setText(vehicle.getFuelType());
        gearTypeEditText.setText(vehicle.getGearType());
        priceEditText.setText(String.valueOf(vehicle.getPrice()));
        yearEditText.setText(String.valueOf(vehicle.getYear()));
        locationEditText.setText(vehicle.getLocation());

        // Set image if available
        if (vehicle.getImagePath() != null && !vehicle.getImagePath().isEmpty()) {
            File imageFile = new File(vehicle.getImagePath());
            if (imageFile.exists()) {
                vehicleImageView.setImageURI(Uri.fromFile(imageFile));
                placeholderText.setVisibility(View.GONE);
            }
        }
    }

    private void setupButtonListeners() {
        // Call button click listener
        callButton.setOnClickListener(v -> {
            if (vehicle.getContactNumber() != null && !vehicle.getContactNumber().isEmpty()) {
                Intent callIntent = new Intent(Intent.ACTION_DIAL);
                callIntent.setData(Uri.parse("tel:" + vehicle.getContactNumber()));
                startActivity(callIntent);
            } else {
                Toast.makeText(this, "No contact number available", Toast.LENGTH_SHORT).show();
            }
        });

        // Location button click listener
        locationButton.setOnClickListener(v -> {
            if (vehicle.getLocation() != null && !vehicle.getLocation().isEmpty()) {
                Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(vehicle.getLocation()));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");

                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    Uri locationUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" +
                            Uri.encode(vehicle.getLocation()));
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, locationUri);
                    startActivity(browserIntent);
                }
            } else {
                Toast.makeText(this, "No location available", Toast.LENGTH_SHORT).show();
            }
        });

        // Edit button click listener
        editButton.setOnClickListener(v -> toggleEditMode(true));

        // Update button click listener
        updateButton.setOnClickListener(v -> updateVehicle());

        // Delete button click listener
        deleteButton.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void toggleEditMode(boolean editMode) {
        isEditMode = editMode;

        if (editMode) {
            // Show EditTexts, hide TextViews
            hideTextViews();
            showEditTexts();

            // Show Update button, hide Edit button
            editButton.setVisibility(View.GONE);
            updateButton.setVisibility(View.VISIBLE);
        } else {
            // Show TextViews, hide EditTexts
            showTextViews();
            hideEditTexts();

            // Show Edit button, hide Update button
            editButton.setVisibility(View.VISIBLE);
            updateButton.setVisibility(View.GONE);
        }
    }

    private void hideTextViews() {
        brandTextView.setVisibility(View.GONE);
        modelTextView.setVisibility(View.GONE);
        vehicleTypeTextView.setVisibility(View.GONE);
        fuelTypeTextView.setVisibility(View.GONE);
        gearTypeTextView.setVisibility(View.GONE);
        priceTextView.setVisibility(View.GONE);
        yearTextView.setVisibility(View.GONE);
        locationTextView.setVisibility(View.GONE);
    }

    private void showTextViews() {
        brandTextView.setVisibility(View.VISIBLE);
        modelTextView.setVisibility(View.VISIBLE);
        vehicleTypeTextView.setVisibility(View.VISIBLE);
        fuelTypeTextView.setVisibility(View.VISIBLE);
        gearTypeTextView.setVisibility(View.VISIBLE);
        priceTextView.setVisibility(View.VISIBLE);
        yearTextView.setVisibility(View.VISIBLE);
        locationTextView.setVisibility(View.VISIBLE);
    }

    private void hideEditTexts() {
        brandEditText.setVisibility(View.GONE);
        modelEditText.setVisibility(View.GONE);
        vehicleTypeEditText.setVisibility(View.GONE);
        fuelTypeEditText.setVisibility(View.GONE);
        gearTypeEditText.setVisibility(View.GONE);
        priceEditText.setVisibility(View.GONE);
        yearEditText.setVisibility(View.GONE);
        locationEditText.setVisibility(View.GONE);
    }

    private void showEditTexts() {
        brandEditText.setVisibility(View.VISIBLE);
        modelEditText.setVisibility(View.VISIBLE);
        vehicleTypeEditText.setVisibility(View.VISIBLE);
        fuelTypeEditText.setVisibility(View.VISIBLE);
        gearTypeEditText.setVisibility(View.VISIBLE);
        priceEditText.setVisibility(View.VISIBLE);
        yearEditText.setVisibility(View.VISIBLE);
        locationEditText.setVisibility(View.VISIBLE);
    }

    private void updateVehicle() {
        try {
            // Get values from EditTexts
            String brand = brandEditText.getText().toString().trim();
            String model = modelEditText.getText().toString().trim();
            String vehicleType = vehicleTypeEditText.getText().toString().trim();
            String fuelType = fuelTypeEditText.getText().toString().trim();
            String gearType = gearTypeEditText.getText().toString().trim();
            String priceStr = priceEditText.getText().toString().trim();
            String yearStr = yearEditText.getText().toString().trim();
            String location = locationEditText.getText().toString().trim();

            // Validate inputs
            if (brand.isEmpty() || model.isEmpty() || priceStr.isEmpty() || yearStr.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            double price = Double.parseDouble(priceStr);
            int year = Integer.parseInt(yearStr);

            // Update vehicle object
            vehicle.setBrand(brand);
            vehicle.setModel(model);
            vehicle.setVehicleType(vehicleType);
            vehicle.setFuelType(fuelType);
            vehicle.setGearType(gearType);
            vehicle.setPrice(price);
            vehicle.setYear(year);
            vehicle.setLocation(location);

            // Update in database
            boolean success = dbHelper.updateVehicle(vehicle);

            if (success) {
                // Update TextViews with new data
                updateTextViews();

                // Exit edit mode
                toggleEditMode(false);

                Toast.makeText(this, "Vehicle updated successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to update vehicle", Toast.LENGTH_SHORT).show();
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers for price and year", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error updating vehicle: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateTextViews() {
        brandTextView.setText(vehicle.getBrand());
        modelTextView.setText(vehicle.getModel());
        vehicleTypeTextView.setText(vehicle.getVehicleType());
        fuelTypeTextView.setText(vehicle.getFuelType());
        gearTypeTextView.setText(vehicle.getGearType());
        priceTextView.setText(String.format("Price: $%.2f", vehicle.getPrice()));
        yearTextView.setText(String.format("Year: %d", vehicle.getYear()));
        locationTextView.setText(String.format("Location: %s", vehicle.getLocation()));
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Vehicle")
                .setMessage("Are you sure you want to delete this vehicle? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteVehicle())
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void deleteVehicle() {
        boolean success = dbHelper.deleteVehicle(vehicle.getId());

        if (success) {
            Toast.makeText(this, "Vehicle deleted successfully", Toast.LENGTH_SHORT).show();

            // Set result to notify calling activity that vehicle was deleted
            setResult(RESULT_OK);

            // Close this activity
            finish();
        } else {
            Toast.makeText(this, "Failed to delete vehicle", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        if (isEditMode) {
            // If in edit mode, show confirmation dialog
            new AlertDialog.Builder(this)
                    .setTitle("Discard Changes")
                    .setMessage("You have unsaved changes. Are you sure you want to go back?")
                    .setPositiveButton("Discard", (dialog, which) -> {
                        toggleEditMode(false);
                        super.onBackPressed();
                    })
                    .setNegativeButton("Continue Editing", null)
                    .show();
        } else {
            super.onBackPressed();
        }
    }
}