package com.s92069003.automarketv1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    // Database Version
    private static final int DATABASE_VERSION = 1;

    // Database Name
    private static final String DATABASE_NAME = "autoMarket.db";

    // Vehicles table name
    private static final String TABLE_VEHICLES = "vehicles";

    // Vehicles Table Columns names
    private static final String KEY_ID = "id";
    private static final String KEY_BRAND = "brand";
    private static final String KEY_MODEL = "model";
    private static final String KEY_VEHICLE_TYPE = "vehicle_type";
    private static final String KEY_FUEL_TYPE = "fuel_type";
    private static final String KEY_GEAR_TYPE = "gear_type";
    private static final String KEY_PRICE = "price";
    private static final String KEY_YEAR = "year";
    private static final String KEY_LOCATION = "location";
    private static final String KEY_CONTACT_NUMBER = "contact_number";
    private static final String KEY_IMAGE_PATH = "image_path";

    // Users table name
    private static final String TABLE_USERS = "users";

    // Users Table Columns names
    private static final String KEY_USER_ID = "id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_USER_LOCATION = "location";
    private static final String KEY_PASSWORD = "password";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Creating Tables
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_VEHICLES_TABLE = "CREATE TABLE " + TABLE_VEHICLES + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_BRAND + " TEXT NOT NULL,"
                + KEY_MODEL + " TEXT NOT NULL,"
                + KEY_VEHICLE_TYPE + " TEXT,"
                + KEY_FUEL_TYPE + " TEXT,"
                + KEY_GEAR_TYPE + " TEXT,"
                + KEY_PRICE + " REAL NOT NULL,"
                + KEY_YEAR + " INTEGER NOT NULL,"
                + KEY_LOCATION + " TEXT,"
                + KEY_CONTACT_NUMBER + " TEXT,"
                + KEY_IMAGE_PATH + " TEXT"
                + ")";
        db.execSQL(CREATE_VEHICLES_TABLE);

        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + KEY_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_USERNAME + " TEXT UNIQUE NOT NULL,"
                + KEY_EMAIL + " TEXT UNIQUE NOT NULL,"
                + KEY_PHONE + " TEXT,"
                + KEY_USER_LOCATION + " TEXT,"
                + KEY_PASSWORD + " TEXT NOT NULL"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // Create indexes for better performance
        db.execSQL("CREATE INDEX idx_vehicle_brand ON " + TABLE_VEHICLES + "(" + KEY_BRAND + ")");
        db.execSQL("CREATE INDEX idx_vehicle_model ON " + TABLE_VEHICLES + "(" + KEY_MODEL + ")");
        db.execSQL("CREATE INDEX idx_vehicle_price ON " + TABLE_VEHICLES + "(" + KEY_PRICE + ")");
        db.execSQL("CREATE INDEX idx_vehicle_year ON " + TABLE_VEHICLES + "(" + KEY_YEAR + ")");
        db.execSQL("CREATE INDEX idx_username ON " + TABLE_USERS + "(" + KEY_USERNAME + ")");
    }

    // Upgrading database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VEHICLES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        // Create tables again
        onCreate(db);
    }

    // ==================== VEHICLE CRUD OPERATIONS ====================

    // Adding new vehicle
    public long addVehicle(Vehicle vehicle) {
        SQLiteDatabase db = this.getWritableDatabase();
        long result = -1;

        try {
            ContentValues values = new ContentValues();
            values.put(KEY_BRAND, vehicle.getBrand());
            values.put(KEY_MODEL, vehicle.getModel());
            values.put(KEY_VEHICLE_TYPE, vehicle.getVehicleType());
            values.put(KEY_FUEL_TYPE, vehicle.getFuelType());
            values.put(KEY_GEAR_TYPE, vehicle.getGearType());
            values.put(KEY_PRICE, vehicle.getPrice());
            values.put(KEY_YEAR, vehicle.getYear());
            values.put(KEY_LOCATION, vehicle.getLocation());
            values.put(KEY_CONTACT_NUMBER, vehicle.getContactNumber());
            values.put(KEY_IMAGE_PATH, vehicle.getImagePath());

            // Inserting Row
            result = db.insert(TABLE_VEHICLES, null, values);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    // Getting single vehicle by ID
    public Vehicle getVehicle(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Vehicle vehicle = null;
        Cursor cursor = null;

        try {
            cursor = db.query(TABLE_VEHICLES,
                    new String[] { KEY_ID, KEY_BRAND, KEY_MODEL, KEY_VEHICLE_TYPE,
                            KEY_FUEL_TYPE, KEY_GEAR_TYPE, KEY_PRICE, KEY_YEAR,
                            KEY_LOCATION, KEY_CONTACT_NUMBER, KEY_IMAGE_PATH },
                    KEY_ID + "=?",
                    new String[] { String.valueOf(id) },
                    null, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                vehicle = new Vehicle(
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_BRAND)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_MODEL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_VEHICLE_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_FUEL_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_GEAR_TYPE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_PRICE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_YEAR)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_LOCATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONTACT_NUMBER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE_PATH))
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return vehicle;
    }

    // Getting All Vehicles
    public List<Vehicle> getAllVehicles() {
        List<Vehicle> vehicleList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            String selectQuery = "SELECT * FROM " + TABLE_VEHICLES + " ORDER BY " + KEY_ID + " DESC";
            cursor = db.rawQuery(selectQuery, null);

            if (cursor.moveToFirst()) {
                do {
                    Vehicle vehicle = new Vehicle();
                    vehicle.setId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)));
                    vehicle.setBrand(cursor.getString(cursor.getColumnIndexOrThrow(KEY_BRAND)));
                    vehicle.setModel(cursor.getString(cursor.getColumnIndexOrThrow(KEY_MODEL)));
                    vehicle.setVehicleType(cursor.getString(cursor.getColumnIndexOrThrow(KEY_VEHICLE_TYPE)));
                    vehicle.setFuelType(cursor.getString(cursor.getColumnIndexOrThrow(KEY_FUEL_TYPE)));
                    vehicle.setGearType(cursor.getString(cursor.getColumnIndexOrThrow(KEY_GEAR_TYPE)));
                    vehicle.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_PRICE)));
                    vehicle.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_YEAR)));
                    vehicle.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(KEY_LOCATION)));
                    vehicle.setContactNumber(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONTACT_NUMBER)));
                    vehicle.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE_PATH)));

                    vehicleList.add(vehicle);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return vehicleList;
    }

    // FIXED: Updating single vehicle - returns boolean for success/failure
    public boolean updateVehicle(Vehicle vehicle) {
        SQLiteDatabase db = this.getWritableDatabase();
        boolean result = false;

        try {
            ContentValues values = new ContentValues();
            values.put(KEY_BRAND, vehicle.getBrand());
            values.put(KEY_MODEL, vehicle.getModel());
            values.put(KEY_VEHICLE_TYPE, vehicle.getVehicleType());
            values.put(KEY_FUEL_TYPE, vehicle.getFuelType());
            values.put(KEY_GEAR_TYPE, vehicle.getGearType());
            values.put(KEY_PRICE, vehicle.getPrice());
            values.put(KEY_YEAR, vehicle.getYear());
            values.put(KEY_LOCATION, vehicle.getLocation());
            values.put(KEY_CONTACT_NUMBER, vehicle.getContactNumber());
            values.put(KEY_IMAGE_PATH, vehicle.getImagePath());

            // updating row
            int updateResult = db.update(TABLE_VEHICLES, values, KEY_ID + " = ?",
                    new String[] { String.valueOf(vehicle.getId()) });

            result = updateResult > 0; // Returns true if update was successful
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    // FIXED: Deleting single vehicle by ID - returns boolean for success/failure
    public boolean deleteVehicle(int vehicleId) {
        SQLiteDatabase db = this.getWritableDatabase();
        boolean result = false;

        try {
            int deleteResult = db.delete(TABLE_VEHICLES, KEY_ID + " = ?",
                    new String[] { String.valueOf(vehicleId) });
            result = deleteResult > 0; // Returns true if deletion was successful
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    // Alternative: Deleting single vehicle by Vehicle object
    public boolean deleteVehicle(Vehicle vehicle) {
        return deleteVehicle(vehicle.getId());
    }

    // Getting vehicles count
    public int getVehiclesCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        int count = 0;

        try {
            String countQuery = "SELECT COUNT(*) FROM " + TABLE_VEHICLES;
            cursor = db.rawQuery(countQuery, null);

            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return count;
    }

    // Check if vehicle exists
    public boolean vehicleExists(int vehicleId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        boolean exists = false;

        try {
            cursor = db.query(TABLE_VEHICLES, new String[] { KEY_ID },
                    KEY_ID + "=?", new String[] { String.valueOf(vehicleId) },
                    null, null, null, null);
            exists = (cursor.getCount() > 0);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return exists;
    }

    // FIXED: Search vehicles by brand or model - prevents SQL injection
    public List<Vehicle> searchVehicles(String query) {
        List<Vehicle> vehicleList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            String searchQuery = "SELECT * FROM " + TABLE_VEHICLES +
                    " WHERE " + KEY_BRAND + " LIKE ? OR " + KEY_MODEL + " LIKE ?" +
                    " ORDER BY " + KEY_ID + " DESC";

            String searchPattern = "%" + query + "%";
            cursor = db.rawQuery(searchQuery, new String[]{searchPattern, searchPattern});

            if (cursor.moveToFirst()) {
                do {
                    Vehicle vehicle = new Vehicle();
                    vehicle.setId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)));
                    vehicle.setBrand(cursor.getString(cursor.getColumnIndexOrThrow(KEY_BRAND)));
                    vehicle.setModel(cursor.getString(cursor.getColumnIndexOrThrow(KEY_MODEL)));
                    vehicle.setVehicleType(cursor.getString(cursor.getColumnIndexOrThrow(KEY_VEHICLE_TYPE)));
                    vehicle.setFuelType(cursor.getString(cursor.getColumnIndexOrThrow(KEY_FUEL_TYPE)));
                    vehicle.setGearType(cursor.getString(cursor.getColumnIndexOrThrow(KEY_GEAR_TYPE)));
                    vehicle.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_PRICE)));
                    vehicle.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_YEAR)));
                    vehicle.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(KEY_LOCATION)));
                    vehicle.setContactNumber(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONTACT_NUMBER)));
                    vehicle.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE_PATH)));

                    vehicleList.add(vehicle);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return vehicleList;
    }

    // Filter vehicles by multiple criteria
    public List<Vehicle> filterVehicles(String vehicleType, String fuelType, String gearType,
                                        double minPrice, double maxPrice, int minYear, int maxYear) {
        List<Vehicle> vehicleList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            StringBuilder queryBuilder = new StringBuilder("SELECT * FROM " + TABLE_VEHICLES + " WHERE 1=1");
            List<String> selectionArgs = new ArrayList<>();

            if (vehicleType != null && !vehicleType.isEmpty()) {
                queryBuilder.append(" AND ").append(KEY_VEHICLE_TYPE).append(" = ?");
                selectionArgs.add(vehicleType);
            }

            if (fuelType != null && !fuelType.isEmpty()) {
                queryBuilder.append(" AND ").append(KEY_FUEL_TYPE).append(" = ?");
                selectionArgs.add(fuelType);
            }

            if (gearType != null && !gearType.isEmpty()) {
                queryBuilder.append(" AND ").append(KEY_GEAR_TYPE).append(" = ?");
                selectionArgs.add(gearType);
            }

            if (minPrice > 0) {
                queryBuilder.append(" AND ").append(KEY_PRICE).append(" >= ?");
                selectionArgs.add(String.valueOf(minPrice));
            }

            if (maxPrice > 0) {
                queryBuilder.append(" AND ").append(KEY_PRICE).append(" <= ?");
                selectionArgs.add(String.valueOf(maxPrice));
            }

            if (minYear > 0) {
                queryBuilder.append(" AND ").append(KEY_YEAR).append(" >= ?");
                selectionArgs.add(String.valueOf(minYear));
            }

            if (maxYear > 0) {
                queryBuilder.append(" AND ").append(KEY_YEAR).append(" <= ?");
                selectionArgs.add(String.valueOf(maxYear));
            }

            queryBuilder.append(" ORDER BY ").append(KEY_ID).append(" DESC");

            cursor = db.rawQuery(queryBuilder.toString(), selectionArgs.toArray(new String[0]));

            if (cursor.moveToFirst()) {
                do {
                    Vehicle vehicle = new Vehicle();
                    vehicle.setId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)));
                    vehicle.setBrand(cursor.getString(cursor.getColumnIndexOrThrow(KEY_BRAND)));
                    vehicle.setModel(cursor.getString(cursor.getColumnIndexOrThrow(KEY_MODEL)));
                    vehicle.setVehicleType(cursor.getString(cursor.getColumnIndexOrThrow(KEY_VEHICLE_TYPE)));
                    vehicle.setFuelType(cursor.getString(cursor.getColumnIndexOrThrow(KEY_FUEL_TYPE)));
                    vehicle.setGearType(cursor.getString(cursor.getColumnIndexOrThrow(KEY_GEAR_TYPE)));
                    vehicle.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_PRICE)));
                    vehicle.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_YEAR)));
                    vehicle.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(KEY_LOCATION)));
                    vehicle.setContactNumber(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONTACT_NUMBER)));
                    vehicle.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE_PATH)));

                    vehicleList.add(vehicle);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return vehicleList;
    }

    // ==================== USER CRUD OPERATIONS ====================

    // Adding new user
    public long addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        long result = -1;

        try {
            ContentValues values = new ContentValues();
            values.put(KEY_USERNAME, user.getUsername());
            values.put(KEY_EMAIL, user.getEmail());
            values.put(KEY_PHONE, user.getPhone());
            values.put(KEY_USER_LOCATION, user.getLocation());
            values.put(KEY_PASSWORD, user.getPassword());

            result = db.insert(TABLE_USERS, null, values);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    // Getting single user by username
    public User getUser(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        User user = null;
        Cursor cursor = null;

        try {
            cursor = db.query(TABLE_USERS, new String[] { KEY_USER_ID,
                            KEY_USERNAME, KEY_EMAIL, KEY_PHONE, KEY_USER_LOCATION, KEY_PASSWORD },
                    KEY_USERNAME + "=?", new String[] { username }, null, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                user = new User(
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_USERNAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_PHONE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_LOCATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_PASSWORD))
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return user;
    }

    // Get the last logged-in user
    public User getLastLoggedInUser() {
        SQLiteDatabase db = this.getReadableDatabase();
        User user = null;
        Cursor cursor = null;

        try {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " ORDER BY " + KEY_USER_ID + " DESC LIMIT 1", null);

            if (cursor != null && cursor.moveToFirst()) {
                user = new User(
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_USERNAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_PHONE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_LOCATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_PASSWORD))
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return user;
    }

    // Check if username exists
    public boolean checkUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        boolean exists = false;

        try {
            cursor = db.query(TABLE_USERS, new String[] { KEY_USER_ID },
                    KEY_USERNAME + "=?", new String[] { username }, null, null, null, null);
            exists = (cursor.getCount() > 0);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return exists;
    }

    // Check if email exists
    public boolean checkEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        boolean exists = false;

        try {
            cursor = db.query(TABLE_USERS, new String[] { KEY_USER_ID },
                    KEY_EMAIL + "=?", new String[] { email }, null, null, null, null);
            exists = (cursor.getCount() > 0);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return exists;
    }

    // Verify user login
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        boolean isValid = false;

        try {
            cursor = db.query(TABLE_USERS, new String[] { KEY_USER_ID },
                    KEY_USERNAME + "=? AND " + KEY_PASSWORD + "=?",
                    new String[] { username, password }, null, null, null, null);
            isValid = (cursor.getCount() > 0);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return isValid;
    }

    // Update user information
    public boolean updateUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        boolean result = false;

        try {
            ContentValues values = new ContentValues();
            values.put(KEY_USERNAME, user.getUsername());
            values.put(KEY_EMAIL, user.getEmail());
            values.put(KEY_PHONE, user.getPhone());
            values.put(KEY_USER_LOCATION, user.getLocation());
            values.put(KEY_PASSWORD, user.getPassword());

            int updateResult = db.update(TABLE_USERS, values, KEY_USER_ID + " = ?",
                    new String[] { String.valueOf(user.getId()) });

            result = updateResult > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    // Delete user
    public boolean deleteUser(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        boolean result = false;

        try {
            int deleteResult = db.delete(TABLE_USERS, KEY_USER_ID + " = ?",
                    new String[] { String.valueOf(userId) });
            result = deleteResult > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
}