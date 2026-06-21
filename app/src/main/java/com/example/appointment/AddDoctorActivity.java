package com.example.appointment;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.cardview.widget.CardView;
import android.widget.EditText;

public class AddDoctorActivity extends AppCompatActivity {

    DatabaseHelper db;
    EditText etDoctorName, etSpecialization, etPhone;
    CardView btnSaveDoctor;
    ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_doctor);

        db              = new DatabaseHelper(this);
        etDoctorName    = findViewById(R.id.etDoctorName);
        etSpecialization= findViewById(R.id.etSpecialization);
        etPhone         = findViewById(R.id.etPhone);
        btnSaveDoctor   = findViewById(R.id.btnSaveDoctor);
        btnBack         = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        btnSaveDoctor.setOnClickListener(v -> saveDoctor());
    }

    private void saveDoctor() {
        String name  = etDoctorName.getText().toString().trim();
        String spec  = etSpecialization.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        // Validate required fields
        if (TextUtils.isEmpty(name)) {
            etDoctorName.setError("Doctor name is required");
            etDoctorName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(spec)) {
            etSpecialization.setError("Specialization is required");
            etSpecialization.requestFocus();
            return;
        }

        long result = db.addDoctor(name, spec, phone);

        if (result != -1) {
            Toast.makeText(this, "Dr. " + name + " added successfully!", Toast.LENGTH_SHORT).show();
            finish(); // go back to dashboard
        } else {
            Toast.makeText(this, "Error saving doctor. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}