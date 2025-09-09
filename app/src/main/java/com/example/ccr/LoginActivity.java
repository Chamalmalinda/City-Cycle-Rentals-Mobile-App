package com.example.ccr;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnRegister;
    private TextView tvForgotPassword;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);


        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);


        dbHelper = new DatabaseHelper(this);


        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            try {

                if (dbHelper.checkUser(email, password)) {
                    Log.d("LoginActivity", "Login successful for email: " + email);
                    Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();


                    Intent intent = new Intent(this, MainActivity.class);  // Replace with MainActivity if needed
                    intent.putExtra("email", email); // Pass the email to MainActivity
                    startActivity(intent);
                    finish();
                } else {
                    Log.d("LoginActivity", "Invalid credentials for email: " + email);
                    Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Log.e("LoginActivity", "Error during login: ", e);
                Toast.makeText(this, "Error occurred. Please try again later.", Toast.LENGTH_SHORT).show();
            }
        });


        btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });


        tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(this, "Forgot Password clicked", Toast.LENGTH_SHORT).show());
    }
}
