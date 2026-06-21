package com.example.appointment;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import androidx.cardview.widget.CardView;

public class MainActivity extends AppCompatActivity {

    CardView cardAdmin, cardPatient, btnGetStarted;
    TextView tvRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Auto-login if session exists
        SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
        if (prefs.contains("userId")) {
            String role   = prefs.getString("role", "patient");
            int    userId = prefs.getInt("userId", -1);
            routeUser(role, userId);
            return;
        }

        bindViews();
        setListeners();
    }

    private void bindViews() {
        cardAdmin    = findViewById(R.id.cardAdmin);
        cardPatient  = findViewById(R.id.cardPatient);
        btnGetStarted = findViewById(R.id.btnLogin);
        tvRegister   = findViewById(R.id.tvRegister);
    }

    private void setListeners() {

        // Both role cards and Get Started go to LoginActivity
        cardAdmin.setOnClickListener(v -> goToLogin());
        cardPatient.setOnClickListener(v -> goToLogin());
        btnGetStarted.setOnClickListener(v -> goToLogin());

        // Register link also goes to LoginActivity (Register tab)
        tvRegister.setOnClickListener(v -> {
            Intent i = new Intent(this, LoginActivity.class);
            i.putExtra("showRegister", true);
            startActivity(i);
        });
    }

    private void goToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
    }

    private void routeUser(String role, int userId) {
        Intent intent;
        if (role.equals("admin")) {
            intent = new Intent(this, AdminDashboardActivity.class);
        } else {
            intent = new Intent(this, PatientDashboardActivity.class);
            intent.putExtra("userId", userId);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}