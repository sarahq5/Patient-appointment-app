package com.example.appointment;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.cardview.widget.CardView;

public class AdminDashboardActivity extends AppCompatActivity {

    DatabaseHelper db;
    TextView tvTotalPatients, tvTotalAppointments, tvTotalDoctors, tvSeeAll;
    CardView cardViewPatients, cardViewAppointments, cardAddDoctor;
    View navDashboard, navPatients, navAppointments, navLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        db = new DatabaseHelper(this);

        tvTotalPatients      = findViewById(R.id.tvTotalPatients);
        tvTotalAppointments  = findViewById(R.id.tvTotalAppointments);
        tvTotalDoctors       = findViewById(R.id.tvTotalDoctors);
        tvSeeAll             = findViewById(R.id.tvSeeAll);

        cardViewPatients     = findViewById(R.id.cardViewPatients);
        cardViewAppointments = findViewById(R.id.cardViewAppointments);
        cardAddDoctor        = findViewById(R.id.cardAddDoctor);

        navDashboard    = findViewById(R.id.navDashboard);
        navPatients     = findViewById(R.id.navPatients);
        navAppointments = findViewById(R.id.navAppointments);
        navLogout       = findViewById(R.id.navLogout);

        loadStats();

        cardViewPatients.setOnClickListener(v ->
                startActivity(new Intent(this, ViewPatientsActivity.class))
        );

        cardViewAppointments.setOnClickListener(v ->
                startActivity(new Intent(this, ViewAppointmentsActivity.class))
        );

        cardAddDoctor.setOnClickListener(v ->
                startActivity(new Intent(this, AddDoctorActivity.class))
        );

        tvSeeAll.setOnClickListener(v ->
                startActivity(new Intent(this, ViewAppointmentsActivity.class))
        );

        navDashboard.setOnClickListener(v ->
                Toast.makeText(this, "You are on Dashboard", Toast.LENGTH_SHORT).show()
        );

        navPatients.setOnClickListener(v ->
                startActivity(new Intent(this, ViewPatientsActivity.class))
        );

        navAppointments.setOnClickListener(v ->
                startActivity(new Intent(this, ViewAppointmentsActivity.class))
        );

        // ── LOGOUT ──────────────────────────────────────────
        navLogout.setOnClickListener(v -> {
            getSharedPreferences("session", MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();
            Intent intent = new Intent(AdminDashboardActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadStats() {
        Cursor patientCursor = db.getAllPatients();
        tvTotalPatients.setText(String.valueOf(patientCursor.getCount()));
        patientCursor.close();

        Cursor apptCursor = db.getAllAppointments();
        tvTotalAppointments.setText(String.valueOf(apptCursor.getCount()));
        apptCursor.close();

        Cursor doctorCursor = db.getAllDoctors();
        tvTotalDoctors.setText(String.valueOf(doctorCursor.getCount()));
        doctorCursor.close();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }
}