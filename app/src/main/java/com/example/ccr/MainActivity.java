package com.example.ccr;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private Button btnUserProfile, btnBikeLocation, btnRentalHistory, btnPricing, btnLogout;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        dbHelper = new DatabaseHelper(this);


        btnUserProfile = findViewById(R.id.btnUserProfile);
        btnBikeLocation = findViewById(R.id.btnBikeReservation);
        btnRentalHistory = findViewById(R.id.btnRentalHistory);
        btnPricing = findViewById(R.id.btnPricing);
        btnLogout = findViewById(R.id.btnLogout);


        btnUserProfile.setOnClickListener(v -> openUserProfile());
        btnBikeLocation.setOnClickListener(v -> openBikeReservation());
        btnRentalHistory.setOnClickListener(v -> fetchRentalHistory());
        btnPricing.setOnClickListener(v -> openPricingPage());
        btnLogout.setOnClickListener(v -> logoutUser());
    }

    private void openUserProfile() {

        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userEmail = sharedPreferences.getString("userEmail", null);

        if (userEmail != null) {
            Intent intent = new Intent(MainActivity.this, UserProfileActivity.class);
            intent.putExtra("userEmail", userEmail);  // Pass user email to UserProfileActivity
            startActivity(intent);
        } else {
            Toast.makeText(MainActivity.this, "User not logged in", Toast.LENGTH_SHORT).show();
        }
    }

    private void openBikeReservation() {
        startActivity(new Intent(MainActivity.this, BikeReservationActivity.class));
    }

    private void fetchRentalHistory() {
        String userEmail = getUserEmail();
        if (userEmail == null || userEmail.isEmpty()) {
            Log.d("MainActivity", "User email not found.");
            Toast.makeText(MainActivity.this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> rentalHistory = new ArrayList<>();


        Cursor rentalHistoryCursor = dbHelper.getUserRentalHistory(userEmail);
        if (rentalHistoryCursor != null) {
            if (rentalHistoryCursor.getCount() > 0) {
                while (rentalHistoryCursor.moveToNext()) {
                    @SuppressLint("Range") String bikeModel = rentalHistoryCursor.getString(rentalHistoryCursor.getColumnIndex("bike_model"));
                    @SuppressLint("Range") String bikeId = rentalHistoryCursor.getString(rentalHistoryCursor.getColumnIndex("bike_id"));
                    @SuppressLint("Range") String pricing = rentalHistoryCursor.getString(rentalHistoryCursor.getColumnIndex("pricing"));
                    @SuppressLint("Range") String reservationTime = rentalHistoryCursor.getString(rentalHistoryCursor.getColumnIndex("reservation_time"));

                    rentalHistory.add("🚲 Bike Model: " + bikeModel +
                            "\n🔢 Bike ID: " + bikeId +
                            "\n💰 Pricing: " + pricing +
                            "\n📅 Reservation Time: " + reservationTime);
                }
            }
            rentalHistoryCursor.close();
        }


        SharedPreferences sharedPreferences = getSharedPreferences("RentalHistory", MODE_PRIVATE);
        Map<String, ?> allEntries = sharedPreferences.getAll();
        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            String key = entry.getKey();
            if (key.contains("_bikeModel")) {
                String reservationKey = key.split("_bikeModel")[0];

                String bikeModel = sharedPreferences.getString(reservationKey + "_bikeModel", "N/A");
                String bikeId = sharedPreferences.getString(reservationKey + "_bikeId", "N/A");
                String pricing = sharedPreferences.getString(reservationKey + "_pricing", "N/A");
                String reservationTime = sharedPreferences.getString(reservationKey + "_reservationTime", "N/A");
                String duration = sharedPreferences.getString(reservationKey + "_duration", "N/A");

                rentalHistory.add("🚲 Bike Model: " + bikeModel +
                        "\n🔢 Bike ID: " + bikeId +
                        "\n💰 Pricing: " + pricing +
                        "\n⏳ Duration: " + duration +
                        "\n📅 Reservation Time: " + reservationTime);
            }
        }

        if (!rentalHistory.isEmpty()) {
            Log.d("MainActivity", "Rental History: " + rentalHistory);
            Intent intent = new Intent(MainActivity.this, RentalHistoryActivity.class);
            intent.putStringArrayListExtra("rentalHistory", new ArrayList<>(rentalHistory));
            startActivity(intent);
        } else {
            Log.d("MainActivity", "No rental history found.");
            Toast.makeText(MainActivity.this, "No rental history found", Toast.LENGTH_SHORT).show();
        }
    }

    private void openPricingPage() {
        startActivity(new Intent(MainActivity.this, PricingPageActivity.class));
    }

    private void logoutUser() {
        // Clear session data
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        sharedPreferences.edit().clear().apply(); // Clear user session
        Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }

    private String getUserEmail() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        return sharedPreferences.getString("userEmail", null);  // Get email from SharedPreferences
    }
}
