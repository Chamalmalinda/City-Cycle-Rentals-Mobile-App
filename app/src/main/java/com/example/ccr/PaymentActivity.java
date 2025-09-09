package com.example.ccr;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

public class PaymentActivity extends AppCompatActivity {

    private TextView tvBikeDetails, tvTotalAmount, tvBankName, tvCardNumber, tvCVV;
    private EditText etBankName, etCardNumber, etCVV;
    private RadioGroup radioGroupPayment;
    private Button btnConfirmPayment;

    private String bikeModel, bikeId, pricing, duration, reservationTime;
    private double totalAmount;
    private LinearLayout layoutCardDetails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Initialize views
        tvBikeDetails = findViewById(R.id.tvBikeDetails);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        radioGroupPayment = findViewById(R.id.radioGroupPayment);
        btnConfirmPayment = findViewById(R.id.btnConfirmPayment);
        layoutCardDetails = findViewById(R.id.layoutCardDetails);
        etBankName = findViewById(R.id.etBankName);
        etCardNumber = findViewById(R.id.etCardNumber);
        etCVV = findViewById(R.id.etCVV);


        layoutCardDetails.setVisibility(View.GONE);


        Intent intent = getIntent();
        bikeModel = intent.getStringExtra("bikeModel");
        bikeId = intent.getStringExtra("bikeId");
        pricing = intent.getStringExtra("pricing");
        duration = intent.getStringExtra("duration");
        reservationTime = intent.getStringExtra("reservationTime");


        double pricePerHour = extractPrice(pricing);
        double rentalDuration = Double.parseDouble(duration);
        totalAmount = pricePerHour * rentalDuration;


        String summary = "🚲 Bike Model: " + bikeModel +
                "\n🔢 Bike ID: " + bikeId +
                "\n💰 Pricing: " + pricing +
                "\n⏳ Duration: " + duration + " hours" +
                "\n📅 Reservation Time: " + reservationTime;
        tvBikeDetails.setText(summary);
        tvTotalAmount.setText("Total Amount: LKR " + totalAmount);


        radioGroupPayment.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selectedRadioButton = findViewById(checkedId);
            if (selectedRadioButton != null) {
                String paymentMethod = selectedRadioButton.getText().toString();
                if (paymentMethod.equals("Credit Card") || paymentMethod.equals("Debit Card")) {
                    layoutCardDetails.setVisibility(View.VISIBLE);
                } else {
                    layoutCardDetails.setVisibility(View.GONE);
                }
            }
        });


        btnConfirmPayment.setOnClickListener(v -> confirmPayment());
    }

    private double extractPrice(String pricingText) {
        try {
            return Double.parseDouble(pricingText.replace("LKR ", "").replace("/hour", "").trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private void confirmPayment() {
        int selectedId = radioGroupPayment.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "⚠️ Please select a payment method!", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedRadioButton = findViewById(selectedId);
        String paymentMethod = selectedRadioButton.getText().toString();


        if (paymentMethod.equals("Credit Card") || paymentMethod.equals("Debit Card")) {
            String bankName = etBankName.getText().toString().trim();
            String cardNumber = etCardNumber.getText().toString().trim();
            String cvv = etCVV.getText().toString().trim();

            if (bankName.isEmpty() || cardNumber.isEmpty() || cvv.isEmpty()) {
                Toast.makeText(this, "⚠️ Please enter all card details!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (cardNumber.length() != 16 || !cardNumber.matches("\\d+")) {
                Toast.makeText(this, "⚠️ Invalid Card Number!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (cvv.length() != 3 || !cvv.matches("\\d+")) {
                Toast.makeText(this, "⚠️ Invalid CVV!", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Toast.makeText(this, "✅ Payment Successful via " + paymentMethod + "!", Toast.LENGTH_LONG).show();


        Intent intent = new Intent(PaymentActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
