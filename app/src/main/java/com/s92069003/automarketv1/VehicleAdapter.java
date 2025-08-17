package com.s92069003.automarketv1;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;

public class VehicleAdapter extends RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder> {

    private final List<Vehicle> vehicleList;
    private final Context context;

    public VehicleAdapter(Context context, List<Vehicle> vehicleList) {
        this.context = context;
        this.vehicleList = vehicleList;
    }

    @NonNull
    @Override
    public VehicleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.vehicle_list_item, parent, false);
        return new VehicleViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull VehicleViewHolder holder, int position) {
        Vehicle vehicle = vehicleList.get(position);

        // Set data to views
        holder.modelTextView.setText(vehicle.getModel());
        holder.priceTextView.setText(String.format("%s", vehicle.getPrice()));
        holder.yearTextView.setText(String.format("%d", vehicle.getYear()));
        holder.locationTextView.setText(vehicle.getLocation());
        holder.fuelTypeTextView.setText(vehicle.getFuelType());

        // Set image if available
        if (vehicle.getImagePath() != null && !vehicle.getImagePath().isEmpty()) {
            File imageFile = new File(vehicle.getImagePath());
            if (imageFile.exists()) {
                holder.vehicleImageView.setImageURI(Uri.fromFile(imageFile));
            }
        }

        // Set click listener for the item
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, VehicleDetailActivity.class);
            intent.putExtra("vehicle_id", vehicle.getId());
            context.startActivity(intent);
        });

        // Set click listener for the call button
        holder.callButton.setOnClickListener(v -> {
            // Implement phone call functionality
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + vehicle.getContactNumber()));
            context.startActivity(callIntent);
        });
    }

    @Override
    public int getItemCount() {
        return vehicleList.size();
    }

    // ViewHolder class
    public static class VehicleViewHolder extends RecyclerView.ViewHolder {
        public ImageView vehicleImageView;
        public TextView modelTextView, priceTextView, yearTextView, locationTextView, fuelTypeTextView;
        public Button callButton;

        public VehicleViewHolder(View view) {
            super(view);
            vehicleImageView = view.findViewById(R.id.vehicleImageView);
            modelTextView = view.findViewById(R.id.modelTextView);
            priceTextView = view.findViewById(R.id.priceTextView);
            yearTextView = view.findViewById(R.id.yearTextView);
            locationTextView = view.findViewById(R.id.locationTextView);
            fuelTypeTextView = view.findViewById(R.id.fuelTypeTextView);
            callButton = view.findViewById(R.id.callButton);
        }
    }

    // Method to update data
    public void updateData(List<Vehicle> newVehicleList) {
        this.vehicleList.clear();
        this.vehicleList.addAll(newVehicleList);
        notifyDataSetChanged();
    }
}