package com.s92069003.automarketv1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.SearchView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class Homescreen extends AppCompatActivity {

    ImageView btn_notification;
    private RecyclerView recyclerView;
    private VehicleAdapter vehicleAdapter;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homescreen);

        btn_notification = findViewById(R.id.btn_notification);

        // Initialize database helper
        dbHelper = new DatabaseHelper(this);

        // Initialize RecyclerView
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load vehicles from database
        loadVehicles();

        // Set up bottom navigation
        setupBottomNavigation();

        // Set up search functionality
        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchVehicles(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.length() >= 3) {
                    searchVehicles(newText);
                } else if (newText.isEmpty()) {
                    loadVehicles();
                }
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload data when returning to this screen
        loadVehicles();
    }

    private void loadVehicles() {
        List<Vehicle> vehicleList = dbHelper.getAllVehicles();
        if (vehicleAdapter == null) {
            vehicleAdapter = new VehicleAdapter(this, vehicleList);
            recyclerView.setAdapter(vehicleAdapter);
        } else {
            vehicleAdapter.updateData(vehicleList);
        }
    }

    private void searchVehicles(String query) {
        List<Vehicle> searchResults = dbHelper.searchVehicles(query);
        vehicleAdapter.updateData(searchResults);
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        // Set the home item as selected
        bottomNav.setSelectedItemId(R.id.navigation_home);

        // Set the navigation item selected listener
        bottomNav.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.navigation_home) {
                // Already on home screen
                return true;
            } else if (id == R.id.navigation_add) {
                startActivity(new Intent(Homescreen.this, Addvehicles.class));
                return true;
            } else if (id == R.id.navigation_profile) {
                startActivity(new Intent(Homescreen.this, Profile.class));
                return true;
            }
            return false;
        });

        btn_notification.setOnClickListener(v -> {
            Intent intent = new Intent(Homescreen.this, Notifications.class);
            startActivity(intent);
        });
    }
}