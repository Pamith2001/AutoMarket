package com.s92069003.automarketv1;

public class Vehicle {
    private int id;
    private String brand;
    private String model;
    private String vehicleType;
    private String fuelType;
    private String gearType;
    private double price;
    private int year;
    private String location;
    private String contactNumber;
    private String imagePath;

    // Empty constructor
    public Vehicle() {
    }

    // Constructor with id
    public Vehicle(int id, String brand, String model, String vehicleType, String fuelType, String gearType,
                   double price, int year, String location, String contactNumber, String imagePath) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.vehicleType = vehicleType;
        this.fuelType = fuelType;
        this.gearType = gearType;
        this.price = price;
        this.year = year;
        this.location = location;
        this.contactNumber = contactNumber;
        this.imagePath = imagePath;
    }

    // Constructor without id
    public Vehicle(String brand, String model, String vehicleType, String fuelType, String gearType,
                   double price, int year, String location, String contactNumber, String imagePath) {
        this.brand = brand;
        this.model = model;
        this.vehicleType = vehicleType;
        this.fuelType = fuelType;
        this.gearType = gearType;
        this.price = price;
        this.year = year;
        this.location = location;
        this.contactNumber = contactNumber;
        this.imagePath = imagePath;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public String getGearType() {
        return gearType;
    }

    public void setGearType(String gearType) {
        this.gearType = gearType;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}