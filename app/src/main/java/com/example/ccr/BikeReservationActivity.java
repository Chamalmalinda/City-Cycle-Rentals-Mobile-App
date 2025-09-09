package com.example.ccr;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.HashMap;

public class BikeReservationActivity extends AppCompatActivity {

    private static final String TAG = "BikeReservationActivity";

    private Spinner spinnerBikeModels;
    private TextView tvBikeID, tvPricing, tvReservationTime, tvReservationDate;
    private EditText etTimeDuration;
    private Button btnSetTime, btnSetDate, btnReserveBike;

    private String selectedTime = "Not Reserved";
    private String selectedDate = "Not Set";

    private HashMap<String, String[]> bikeDetailsMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bike_reservation_activity);

        // Initialize UI components
        spinnerBikeModels = findViewById(R.id.spinnerBikeModels);
        tvBikeID = findViewById(R.id.tvBikeID);
        tvPricing = findViewById(R.id.tvPricing);
        tvReservationTime = findViewById(R.id.tvReservationTime);
        tvReservationDate = findViewById(R.id.tvReservationDate);
        etTimeDuration = findViewById(R.id.etTimeDuration);
        btnSetTime = findViewById(R.id.btnSetTime);
        btnSetDate = findViewById(R.id.btnSetDate);
        btnReserveBike = findViewById(R.id.btnReserveBike);

        // Load bike data
        loadBikeData();

        // Set click listeners
        btnSetTime.setOnClickListener(v -> showTimePicker());
        btnSetDate.setOnClickListener(v -> showDatePicker());

        spinnerBikeModels.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateBikeDetails();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // No action needed
            }
        });

        btnReserveBike.setOnClickListener(v -> reserveBike());
    }

    private void loadBikeData() {
        bikeDetailsMap = new HashMap<>();
        bikeDetailsMap.put("Mountain Bike", new String[]{"MTB-123", "LKR 1800/hour"});
        bikeDetailsMap.put("City Bike", new String[]{"CITY-456", "LKR 1100/hour"});
        bikeDetailsMap.put("Electric Bike", new String[]{"ELEC-789", "LKR 2500/hour"});
        bikeDetailsMap.put("Road Bike", new String[]{"ROAD-234", "LKR 2000/hour"});
        bikeDetailsMap.put("Hybrid Bike", new String[]{"HYBRID-567", "LKR 1500/hour"});
        bikeDetailsMap.put("Folding Bike", new String[]{"FOLD-890", "LKR 1300/hour"});

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, bikeDetailsMap.keySet().toArray(new String[0]));
        spinnerBikeModels.setAdapter(adapter);
        updateBikeDetails();
    }

    private void updateBikeDetails() {
        String selectedBike = spinnerBikeModels.getSelectedItem().toString();
        if (bikeDetailsMap.containsKey(selectedBike)) {
            String[] details = bikeDetailsMap.get(selectedBike);
            tvBikeID.setText(details[0]);
            tvPricing.setText(details[1]);
        }
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, selectedHour, selectedMinute) -> {
                    selectedTime = selectedHour + ":" + String.format("%02d", selectedMinute);
                    tvReservationTime.setText("Reservation Time: " + selectedTime);
                }, hour, minute, true);
        timePickerDialog.show();
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    tvReservationDate.setText("Reservation Date: " + selectedDate);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void reserveBike() {
        String bikeModel = spinnerBikeModels.getSelectedItem().toString();
        String bikeId = tvBikeID.getText().toString().trim();
        String pricing = tvPricing.getText().toString().trim();
        String duration = etTimeDuration.getText().toString().trim();

        // Validate inputs
        if (bikeId.isEmpty() || pricing.isEmpty() || selectedTime.equals("Not Reserved") || selectedDate.equals("Not Set") || duration.isEmpty()) {
            Toast.makeText(this, "Please complete all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double rentalDuration = Double.parseDouble(duration);
            if (rentalDuration <= 0) {
                Toast.makeText(this, "Enter a valid rental duration", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid duration format", Toast.LENGTH_SHORT).show();
            return;
        }

        String reservationTime = selectedDate + " " + selectedTime;
        saveReservationHistory(bikeModel, bikeId, pricing, reservationTime, duration);

        Toast.makeText(this, "Reservation Successful!", Toast.LENGTH_LONG).show();

        // Navigate to PaymentActivity
        Intent intent = new Intent(BikeReservationActivity.this, PaymentActivity.class);
        intent.putExtra("bikeModel", bikeModel);
        intent.putExtra("bikeId", bikeId);
        intent.putExtra("pricing", pricing);
        intent.putExtra("duration", duration);
        intent.putExtra("reservationTime", reservationTime);

        try {
            Log.d(TAG, "Attempting to start PaymentActivity with bikeModel: " + bikeModel);
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error starting PaymentActivity: " + e.getMessage());
            Toast.makeText(this, "Error navigating to payment page: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void saveReservationHistory(String bikeModel, String bikeId, String pricing, String reservationTime, String duration) {
        SharedPreferences sharedPreferences = getSharedPreferences("RentalHistory", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String key = "Reservation_" + System.currentTimeMillis();
        editor.putString(key + "_bikeModel", bikeModel);
        editor.putString(key + "_bikeId", bikeId);
        editor.putString(key + "_pricing", pricing);
        editor.putString(key + "_reservationTime", reservationTime);
        editor.putString(key + "_duration", duration + " hours");
        editor.apply();
        Log.d(TAG, "Reservation saved: " + key);
    }
}