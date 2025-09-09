package com.example.ccr;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class UserProfileActivity extends AppCompatActivity {

    private static final String TAG = "UserProfileActivity";

    private TextView tvName, tvEmail, tvPhone, tvAddress, tvAge, tvUsername;
    private Button btnEditProfile;
    private DatabaseHelper dbHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_user_profile);
        } catch (Exception e) {
            Log.e(TAG, "Error setting content view: " + e.getMessage());
            Toast.makeText(this, "Error loading profile layout", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        try {
            tvName = findViewById(R.id.tvName);
            tvEmail = findViewById(R.id.tvEmail);
            tvPhone = findViewById(R.id.tvPhone);
            tvAddress = findViewById(R.id.tvAddress);
            tvAge = findViewById(R.id.tvAge);
            tvUsername = findViewById(R.id.tvUsername);
            btnEditProfile = findViewById(R.id.btnEditProfile);
        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage());
            Toast.makeText(this, "Error initializing profile views", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Ensure TextViews are visible
        tvName.setVisibility(View.VISIBLE);
        tvEmail.setVisibility(View.VISIBLE);
        tvPhone.setVisibility(View.VISIBLE);
        tvAddress.setVisibility(View.VISIBLE);
        tvAge.setVisibility(View.VISIBLE);
        tvUsername.setVisibility(View.VISIBLE);

        try {
            dbHelper = new DatabaseHelper(this);
        } catch (Exception e) {
            Log.e(TAG, "Error initializing DatabaseHelper: " + e.getMessage());
            Toast.makeText(this, "Error accessing database", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        userEmail = sharedPreferences.getString("userEmail", null);

        if (userEmail != null && !userEmail.isEmpty()) {
            Log.d(TAG, "Loading user profile for email: " + userEmail);
            loadUserProfile(userEmail);
        } else {
            Log.e(TAG, "User email not found in SharedPreferences");
            Toast.makeText(this, "User email not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnEditProfile.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(UserProfileActivity.this, EditProfileActivity.class);
                intent.putExtra("email", userEmail);
                startActivity(intent);
            } catch (Exception e) {
                Log.e(TAG, "Error navigating to EditProfileActivity: " + e.getMessage());
                Toast.makeText(this, "Error navigating to edit profile", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadUserProfile(String email) {
        // Fetch user details from SharedPreferences as primary source
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        String name = sharedPreferences.getString("userName", "N/A");
        String phone = sharedPreferences.getString("userPhone", "N/A");
        String address = sharedPreferences.getString("userAddress", "N/A");
        String age = sharedPreferences.getString("userAge", "N/A");
        String username = sharedPreferences.getString("userUsername", "N/A");

        // Log SharedPreferences values for debugging
        Log.d(TAG, "SharedPreferences - Name: " + name + ", Phone: " + phone +
                ", Address: " + address + ", Age: " + age + ", Username: " + username +
                ", Email: " + email);

        // Fetch user details from the database to override SharedPreferences if available
        Cursor cursor = null;
        try {
            cursor = dbHelper.getUserDetails(email);
            if (cursor != null && cursor.moveToFirst()) {
                // Update only the fields available in the database
                name = cursor.getString(0) != null ? cursor.getString(0) : name;
                phone = cursor.getString(1) != null ? cursor.getString(1) : phone;
                // Check if additional columns exist (address, age, username)
                if (cursor.getColumnCount() > 2) {
                    address = cursor.getString(2) != null ? cursor.getString(2) : address;
                }
                if (cursor.getColumnCount() > 3) {
                    age = cursor.getString(3) != null ? cursor.getString(3) : age;
                }
                if (cursor.getColumnCount() > 4) {
                    username = cursor.getString(4) != null ? cursor.getString(4) : username;
                }
                Log.d(TAG, "Database - Name: " + name + ", Phone: " + phone +
                        ", Address: " + address + ", Age: " + age + ", Username: " + username);
            } else {
                Log.e(TAG, "No user details found for email: " + email);
                Toast.makeText(this, "User details not found, using saved preferences.", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading user details: " + e.getMessage());
            Toast.makeText(this, "Error retrieving user details, using saved preferences.", Toast.LENGTH_SHORT).show();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        // Update UI with retrieved or fallback values
        tvName.setText("Name: " + name);
        tvEmail.setText("Email: " + email);
        tvPhone.setText("Phone: " + phone);
        tvAddress.setText("Address: " + address);
        tvAge.setText("Age: " + age);
        tvUsername.setText("Username: " + username);
    }
}