package com.example.ccr;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashMap;

public class PricingPageActivity extends AppCompatActivity {

    private TextView tvPricing;
    private Spinner spinnerBikeModels;
    private Button btnReserve;


    private HashMap<String, String> bikeDetailsMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pricing_page);


        tvPricing = findViewById(R.id.tvPricing);
        spinnerBikeModels = findViewById(R.id.spinnerBikeModels);
        btnReserve = findViewById(R.id.btnReserve);


        bikeDetailsMap.put("Mountain Bike", "LKR 1800/hour");
        bikeDetailsMap.put("City Bike", "LKR 1100/hour");
        bikeDetailsMap.put("Electric Bike", "LKR 2500/hour");
        bikeDetailsMap.put("Road Bike", "LKR 2000/hour");
        bikeDetailsMap.put("Hybrid Bike", "LKR 1500/hour");
        bikeDetailsMap.put("Folding Bike", "LKR 1300/hour");



        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, bikeDetailsMap.keySet().toArray(new String[0]));
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBikeModels.setAdapter(adapter);


        String defaultBikeModel = (String) spinnerBikeModels.getSelectedItem();
        tvPricing.setText(bikeDetailsMap.get(defaultBikeModel));


        spinnerBikeModels.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedBikeModel = (String) spinnerBikeModels.getSelectedItem();
                String selectedBikePrice = bikeDetailsMap.get(selectedBikeModel);
                tvPricing.setText(selectedBikePrice);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        btnReserve.setOnClickListener(v -> {

            String selectedBikeModel = (String) spinnerBikeModels.getSelectedItem();
            String selectedBikePrice = bikeDetailsMap.get(selectedBikeModel);


            Intent intent = new Intent(PricingPageActivity.this, BikeReservationActivity.class);
            intent.putExtra("selectedBikeModel", selectedBikeModel);
            intent.putExtra("selectedBikePrice", selectedBikePrice);
            startActivity(intent);
        });
    }
}
