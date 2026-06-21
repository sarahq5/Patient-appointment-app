package com.example.appointment;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.cardview.widget.CardView;

public class PatientDashboardActivity extends AppCompatActivity {

    DatabaseHelper db;
    int userId;
    String userName;

    TextView tvPatientName, tvAvatarInitial, tvNextAppt, tvNextStatus;
    CardView cardBook, cardMyAppt, cardProfile, cardLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_dashboard);

        db = new DatabaseHelper(this);

        // Retrieve session
        SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
        userId   = prefs.getInt("userId", -1);
        userName = prefs.getString("name", "Patient");

        bindViews();
        populateHeader();
        loadNextAppointment();
        setListeners();
    }

    private void bindViews() {
        tvPatientName   = findViewById(R.id.tvPatientName);
        tvAvatarInitial = findViewById(R.id.tvAvatarInitial);
        tvNextAppt      = findViewById(R.id.tvNextAppt);
        tvNextStatus    = findViewById(R.id.tvNextStatus);
        cardBook        = findViewById(R.id.cardBook);
        cardMyAppt      = findViewById(R.id.cardMyAppt);
        cardProfile     = findViewById(R.id.cardProfile);
        cardLogout      = findViewById(R.id.cardLogout);
    }

    private void populateHeader() {
        tvPatientName.setText(userName);
        tvAvatarInitial.setText(userName.substring(0, 1).toUpperCase());
    }

    private void loadNextAppointment() {
        // Find the most recent Pending or Approved appointment
        Cursor cursor = db.getAppointmentsByPatient(userId);
        boolean found = false;
        if (cursor.moveToFirst()) {
            do {
                String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPT_STATUS));
                if (status.equals("Pending") || status.equals("Approved")) {
                    String doctor = cursor.getString(cursor.getColumnIndexOrThrow("doctor_name"));
                    String date   = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPT_DATE));
                    String time   = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPT_TIME));
                    tvNextAppt.setText(doctor + "  ·  " + date + "  " + time);
                    tvNextStatus.setVisibility(View.VISIBLE);
                    tvNextStatus.setText(status);
                    found = true;
                    break;
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        if (!found) {
            tvNextAppt.setText("No upcoming appointments");
            tvNextStatus.setVisibility(View.GONE);
        }
    }

    private void setListeners() {
        cardBook.setOnClickListener(v -> {
            Intent i = new Intent(this, BookAppointmentActivity.class);
            i.putExtra("userId", userId);
            startActivity(i);
        });

        cardMyAppt.setOnClickListener(v -> {
            Intent i = new Intent(this, MyAppointmentsActivity.class);
            i.putExtra("userId", userId);
            startActivity(i);
        });

        cardProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, EditProfileActivity.class));
        });

        cardLogout.setOnClickListener(v -> {
            getSharedPreferences("session", MODE_PRIVATE).edit().clear().apply();
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
        userName = prefs.getString("name", "Patient");
        tvPatientName.setText(userName);
        tvAvatarInitial.setText(userName.substring(0, 1).toUpperCase());
        loadNextAppointment(); // refresh after returning from booking
    }
}