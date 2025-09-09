package com.example.ccr;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Map;

public class RentalHistoryActivity extends AppCompatActivity {

    private static final String TAG = "RentalHistoryActivity";
    private LinearLayout llRentalHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rental_history);

        llRentalHistory = findViewById(R.id.llRentalHistory);

        loadRentalHistory();
    }

    private void loadRentalHistory() {
        SharedPreferences sharedPreferences = getSharedPreferences("RentalHistory", MODE_PRIVATE);
        Map<String, ?> allReservations = sharedPreferences.getAll();

        // Log all SharedPreferences keys for debugging
        Log.d(TAG, "RentalHistory SharedPreferences keys: " + allReservations.keySet().toString());

        llRentalHistory.removeAllViews();

        if (allReservations.isEmpty()) {
            TextView noHistoryText = new TextView(this);
            noHistoryText.setText("No rental history available.");
            noHistoryText.setTextSize(18);
            llRentalHistory.addView(noHistoryText);
        } else {
            for (Map.Entry<String, ?> entry : allReservations.entrySet()) {
                if (entry.getKey().endsWith("_bikeModel")) {
                    String key = entry.getKey();
                    String bikeModel = (String) entry.getValue();
                    String bikeId = sharedPreferences.getString(key.replace("_bikeModel", "_bikeId"), "N/A");
                    String pricing = sharedPreferences.getString(key.replace("_bikeModel", "_pricing"), "N/A");
                    String reservationTime = sharedPreferences.getString(key.replace("_bikeModel", "_reservationTime"), "N/A");
                    String duration = sharedPreferences.getString(key.replace("_bikeModel", "_duration"), "Not Specified");

                    String reservationText = "Bike Model: " + bikeModel +
                            "\nBike ID: " + bikeId +
                            "\nPricing: " + pricing +
                            "\nReservation Time: " + reservationTime +
                            "\nDuration: " + duration + "\n\n";

                    TextView reservationView = new TextView(this);
                    reservationView.setText(reservationText);
                    reservationView.setTextSize(16);
                    reservationView.setPadding(0, 10, 0, 10);
                    llRentalHistory.addView(reservationView);

                    // Log the displayed entry
                    Log.d(TAG, "Displayed rental: " + reservationText);
                }
            }
        }
    }

    // Method to clear all rental history
    public void clearRentalHistory() {
        SharedPreferences sharedPreferences = getSharedPreferences("RentalHistory", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
        Log.d(TAG, "RentalHistory SharedPreferences cleared");
    }
}