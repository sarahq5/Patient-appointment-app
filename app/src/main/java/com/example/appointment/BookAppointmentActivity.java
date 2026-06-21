package com.example.appointment;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.cardview.widget.CardView;
import java.util.ArrayList;
import java.util.Calendar;

public class BookAppointmentActivity extends AppCompatActivity {

    DatabaseHelper db;
    int patientId;

    Spinner spinnerDoctor;
    CardView cardPickDate, cardPickTime, cardSummary, btnBookNow;
    TextView tvSelectedDate, tvSelectedTime;
    TextView tvSumDoctor, tvSumDate, tvSumTime;
    ImageView btnBack;

    ArrayList<String> doctorNames = new ArrayList<>();
    ArrayList<Integer> doctorIds  = new ArrayList<>();

    String selectedDate = "";
    String selectedTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_appointment);

        db = new DatabaseHelper(this);

        // Get patient id from session
        SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
        patientId = prefs.getInt("userId", -1);

        bindViews();
        loadDoctors();
        setListeners();
    }

    private void bindViews() {
        spinnerDoctor  = findViewById(R.id.spinnerDoctor);
        cardPickDate   = findViewById(R.id.cardPickDate);
        cardPickTime   = findViewById(R.id.cardPickTime);
        cardSummary    = findViewById(R.id.cardSummary);
        btnBookNow     = findViewById(R.id.btnBookNow);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        tvSelectedTime = findViewById(R.id.tvSelectedTime);
        tvSumDoctor    = findViewById(R.id.tvSumDoctor);
        tvSumDate      = findViewById(R.id.tvSumDate);
        tvSumTime      = findViewById(R.id.tvSumTime);
        btnBack        = findViewById(R.id.btnBack);
    }

    private void loadDoctors() {
        doctorNames.clear();
        doctorIds.clear();

        doctorNames.add("— Select a doctor —");
        doctorIds.add(-1);

        Cursor cursor = db.getAllDoctors();
        if (cursor.moveToFirst()) {
            do {
                int    id   = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DOC_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DOC_NAME));
                String spec = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DOC_SPEC));
                doctorIds.add(id);
                doctorNames.add(name + " (" + spec + ")");
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                doctorNames
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDoctor.setAdapter(adapter);
    }

    private void setListeners() {

        btnBack.setOnClickListener(v -> finish());

        // Date Picker
        cardPickDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, year, month, day) -> {
                        selectedDate = String.format("%04d-%02d-%02d", year, month + 1, day);
                        String display = String.format("%02d/%02d/%04d", day, month + 1, year);
                        tvSelectedDate.setText(display);
                        tvSelectedDate.setTextColor(0xFFFFFFFF);
                        updateSummary();
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
            );
            dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            dialog.show();
        });

        // Time Picker
        cardPickTime.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(
                    this,
                    (view, hour, minute) -> {
                        String amPm = hour >= 12 ? "PM" : "AM";
                        int hour12  = hour > 12 ? hour - 12 : (hour == 0 ? 12 : hour);
                        selectedTime = String.format("%02d:%02d %s", hour12, minute, amPm);
                        tvSelectedTime.setText(selectedTime);
                        tvSelectedTime.setTextColor(0xFFFFFFFF);
                        updateSummary();
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    false
            ).show();
        });

        // Book Now
        btnBookNow.setOnClickListener(v -> bookAppointment());
    }

    private void updateSummary() {
        int pos = spinnerDoctor.getSelectedItemPosition();
        tvSumDoctor.setText(pos > 0 ? doctorNames.get(pos) : "—");
        tvSumDate.setText(selectedDate.isEmpty() ? "—" : tvSelectedDate.getText());
        tvSumTime.setText(selectedTime.isEmpty() ? "—" : selectedTime);

        if (pos > 0 || !selectedDate.isEmpty() || !selectedTime.isEmpty()) {
            cardSummary.setVisibility(View.VISIBLE);
        }
    }

    private void bookAppointment() {

        int doctorPos = spinnerDoctor.getSelectedItemPosition();
        if (doctorPos == 0) {
            Toast.makeText(this, "Please select a doctor.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please pick a date.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedTime.isEmpty()) {
            Toast.makeText(this, "Please pick a time.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (patientId == -1) {
            Toast.makeText(this, "Session error. Please login again.", Toast.LENGTH_SHORT).show();
            return;
        }

        int  doctorId = doctorIds.get(doctorPos);

        // Correct call: bookAppointment(int patientId, int doctorId, String date, String time)
        long result = db.bookAppointment(patientId, doctorId, selectedDate, selectedTime);

        if (result != -1) {
            Toast.makeText(this, "Appointment booked! Awaiting approval.", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Booking failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}