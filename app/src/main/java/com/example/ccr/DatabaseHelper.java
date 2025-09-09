package com.example.ccr;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CityCycleDB";
    private static final int DATABASE_VERSION = 6; // Incremented from 5 to 6 for schema update

    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_EMAIL = "email";
    private static final String COLUMN_USER_PASSWORD = "password";
    private static final String COLUMN_USER_NAME = "name";
    private static final String COLUMN_USER_PHONE = "phone";
    private static final String COLUMN_USER_ADDRESS = "address"; // New field
    private static final String COLUMN_USER_AGE = "age"; // New field
    private static final String COLUMN_USER_USERNAME = "username"; // New field

    private static final String TABLE_RESERVATIONS = "reservations";
    private static final String COLUMN_USER_EMAIL_FK = "user_email"; // Foreign Key
    private static final String COLUMN_BIKE_MODEL = "bike_model";
    private static final String COLUMN_BIKE_ID = "bike_id";
    private static final String COLUMN_PRICING = "pricing";
    private static final String COLUMN_RESERVATION_TIME = "reservation_time";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_EMAIL + " TEXT UNIQUE, " +
                COLUMN_USER_PASSWORD + " TEXT, " +
                COLUMN_USER_NAME + " TEXT, " +
                COLUMN_USER_PHONE + " TEXT, " +
                COLUMN_USER_ADDRESS + " TEXT, " +
                COLUMN_USER_AGE + " TEXT, " +
                COLUMN_USER_USERNAME + " TEXT)";
        db.execSQL(createUsersTable);

        String createReservationsTable = "CREATE TABLE " + TABLE_RESERVATIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_EMAIL_FK + " TEXT, " +
                COLUMN_BIKE_MODEL + " TEXT, " +
                COLUMN_BIKE_ID + " TEXT, " +
                COLUMN_PRICING + " TEXT, " +
                COLUMN_RESERVATION_TIME + " TEXT, " +
                "FOREIGN KEY (" + COLUMN_USER_EMAIL_FK + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_EMAIL + "))";
        db.execSQL(createReservationsTable);
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USERS, null,
                COLUMN_USER_EMAIL + "=? AND " + COLUMN_USER_PASSWORD + "=?",
                new String[]{email, password}, null, null, null);

        boolean userExists = cursor.getCount() > 0; // If the cursor has any rows, user exists
        cursor.close();
        db.close();
        return userExists;
    }

    public boolean addUser(String email, String password, String name, String phone, String address, String age, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_USER_EMAIL, email);  // Email
        values.put(COLUMN_USER_PASSWORD, password);  // Password
        values.put(COLUMN_USER_NAME, name);  // Name
        values.put(COLUMN_USER_PHONE, phone);  // Phone
        values.put(COLUMN_USER_ADDRESS, address);  // Address
        values.put(COLUMN_USER_AGE, age);  // Age
        values.put(COLUMN_USER_USERNAME, username);  // Username

        long result = db.insert(TABLE_USERS, null, values);
        db.close();

        return result != -1;
    }

    public boolean addReservation(String userEmail, String bikeModel, String bikeId, String pricing, String reservationTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_USER_EMAIL_FK, userEmail);  // User email (foreign key)
        values.put(COLUMN_BIKE_MODEL, bikeModel);  // Bike model
        values.put(COLUMN_BIKE_ID, bikeId);  // Bike ID
        values.put(COLUMN_PRICING, pricing);  // Pricing
        values.put(COLUMN_RESERVATION_TIME, reservationTime);  // Reservation time

        long result = db.insert(TABLE_RESERVATIONS, null, values);
        db.close();

        return result != -1;
    }

    public Cursor getUserRentalHistory(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery("SELECT bike_model, bike_id, pricing, reservation_time FROM reservations WHERE user_email = ? ORDER BY reservation_time DESC", new String[]{userEmail});
    }

    public Cursor getUserDetails(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT name, phone FROM users WHERE email = ?";
        return db.rawQuery(query, new String[]{email});
    }

    public Cursor getLatestReservation(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM reservations WHERE userEmail = ? ORDER BY id DESC LIMIT 1", new String[]{userEmail});
    }

    public boolean addRentalHistory(String userEmail, String bikeModel, String bikeId, String pricing, String reservationTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("userEmail", userEmail);
        values.put("bikeModel", bikeModel);
        values.put("bikeId", bikeId);
        values.put("pricing", pricing);
        values.put("reservationTime", reservationTime);

        long result = db.insert("rental_history", null, values);

        if (result == -1) {
            Log.e("DatabaseError", "Failed to insert rental history for user: " + userEmail);
            return false;
        } else {
            Log.d("DatabaseSuccess", "Rental history saved for user: " + userEmail);
            return true;
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVATIONS);
        onCreate(db);
    }

    public boolean endRental(String userEmail, String bikeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("rental_status", "Completed");

        int rowsAffected = db.update("rentals", values, "user_email=? AND bike_id=?", new String[]{userEmail, bikeId});
        return rowsAffected > 0;
    }
}