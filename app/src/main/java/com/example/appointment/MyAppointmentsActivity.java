package com.example.appointment;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import java.util.ArrayList;

public class MyAppointmentsActivity extends AppCompatActivity {

    DatabaseHelper db;
    int patientId;

    ListView listView;
    LinearLayout layoutEmpty;
    ImageView btnBack;
    CardView btnNewBooking, btnBookEmpty;
    TextView tabAll, tabPending, tabApproved, tabRejected;

    ArrayList<ApptItem> appointments = new ArrayList<>();
    ApptAdapter adapter;
    String currentFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_appointments);

        db        = new DatabaseHelper(this);
        patientId = getSharedPreferences("session", MODE_PRIVATE).getInt("userId", -1);

        bindViews();
        setListeners();
        loadAppointments("All");
    }

    private void bindViews() {
        listView      = findViewById(R.id.listMyAppointments);
        layoutEmpty   = findViewById(R.id.layoutEmpty);
        btnBack       = findViewById(R.id.btnBack);
        btnNewBooking = findViewById(R.id.btnNewBooking);
        btnBookEmpty  = findViewById(R.id.btnBookEmpty);
        tabAll        = findViewById(R.id.tabAll);
        tabPending    = findViewById(R.id.tabPending);
        tabApproved   = findViewById(R.id.tabApproved);
        tabRejected   = findViewById(R.id.tabRejected);
    }

    private void setListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnNewBooking.setOnClickListener(v -> goToBook());
        btnBookEmpty.setOnClickListener(v  -> goToBook());

        tabAll.setOnClickListener(v      -> applyFilter("All"));
        tabPending.setOnClickListener(v  -> applyFilter("Pending"));
        tabApproved.setOnClickListener(v -> applyFilter("Approved"));
        tabRejected.setOnClickListener(v -> applyFilter("Rejected"));
    }

    private void goToBook() {
        Intent i = new Intent(this, BookAppointmentActivity.class);
        i.putExtra("userId", patientId);
        startActivity(i);
    }

    private void applyFilter(String filter) {
        currentFilter = filter;
        setActiveTab(filter);
        loadAppointments(filter);
    }

    private void setActiveTab(String active) {
        for (TextView t : new TextView[]{tabAll, tabPending, tabApproved, tabRejected}) {
            t.setTextColor(Color.parseColor("#5A8BB0"));
            t.setBackgroundResource(R.drawable.bg_tab_inactive);
        }
        TextView sel = active.equals("All") ? tabAll
                : active.equals("Pending") ? tabPending
                : active.equals("Approved") ? tabApproved
                : tabRejected;
        sel.setTextColor(Color.parseColor("#4FC3F7"));
        sel.setBackgroundResource(R.drawable.bg_tab_active);
    }

    private void loadAppointments(String filter) {
        appointments.clear();

        Cursor cursor;
        if (filter.equals("All")) {
            cursor = db.getAppointmentsByPatient(patientId);
        } else {
            // Filter by both patient and status using a raw query
            cursor = db.getReadableDatabase().rawQuery(
                    "SELECT a.id, u.name AS patient_name, d.name AS doctor_name, " +
                            "a.date, a.time, a.status " +
                            "FROM appointments a " +
                            "JOIN users u ON a.patient_id = u.id " +
                            "JOIN doctors d ON a.doctor_id = d.id " +
                            "WHERE a.patient_id = ? AND a.status = ? " +
                            "ORDER BY a.date DESC",
                    new String[]{String.valueOf(patientId), filter}
            );
        }

        if (cursor.moveToFirst()) {
            do {
                appointments.add(new ApptItem(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("doctor_name")),
                        cursor.getString(cursor.getColumnIndexOrThrow("date")),
                        cursor.getString(cursor.getColumnIndexOrThrow("time")),
                        cursor.getString(cursor.getColumnIndexOrThrow("status"))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter = new ApptAdapter();
        listView.setAdapter(adapter);
        toggleEmpty();
    }

    private void toggleEmpty() {
        boolean empty = appointments.isEmpty();
        listView.setVisibility(empty ? View.GONE  : View.VISIBLE);
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAppointments(currentFilter);
    }

    // ── Data model ───────────────────────────────────────────
    static class ApptItem {
        int id;
        String doctorName, date, time, status;
        ApptItem(int id, String doc, String date, String time, String status) {
            this.id = id; this.doctorName = doc;
            this.date = date; this.time = time; this.status = status;
        }
    }

    // ── Adapter (reuses list_item_appointment layout, hides action buttons) ──
    class ApptAdapter extends BaseAdapter {
        @Override public int getCount() { return appointments.size(); }
        @Override public Object getItem(int pos) { return appointments.get(pos); }
        @Override public long getItemId(int pos) { return appointments.get(pos).id; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.list_item_appointment, parent, false);
            }
            ApptItem appt = appointments.get(position);

            TextView tvDay    = convertView.findViewById(R.id.tvDay);
            TextView tvMonth  = convertView.findViewById(R.id.tvMonth);
            TextView tvDoctor = convertView.findViewById(R.id.tvDoctorName);
            TextView tvPat    = convertView.findViewById(R.id.tvPatientName);
            TextView tvTime   = convertView.findViewById(R.id.tvTime);
            TextView tvStatus = convertView.findViewById(R.id.tvStatus);
            LinearLayout layoutActions = convertView.findViewById(R.id.layoutActions);

            // Patient label repurposed for doctor specialization context
            tvPat.setText("Appointment");
            tvDoctor.setText(appt.doctorName);
            tvTime.setText(appt.time);

            // Parse date
            try {
                String[] p = appt.date.split("-");
                tvDay.setText(p[2]);
                String[] months = {"JAN","FEB","MAR","APR","MAY","JUN",
                        "JUL","AUG","SEP","OCT","NOV","DEC"};
                tvMonth.setText(months[Integer.parseInt(p[1]) - 1]);
            } catch (Exception e) { tvDay.setText("--"); tvMonth.setText("---"); }

            tvStatus.setText(appt.status);
            switch (appt.status) {
                case "Approved":
                    tvStatus.setTextColor(Color.parseColor("#81C784"));
                    tvStatus.setBackgroundResource(R.drawable.bg_badge_approved);
                    break;
                case "Rejected":
                    tvStatus.setTextColor(Color.parseColor("#EF5350"));
                    tvStatus.setBackgroundResource(R.drawable.bg_badge_rejected);
                    break;
                default:
                    tvStatus.setTextColor(Color.parseColor("#FFB74D"));
                    tvStatus.setBackgroundResource(R.drawable.bg_badge_pending);
            }

            // Patients can't approve/reject — always hide action buttons
            layoutActions.setVisibility(View.GONE);

            return convertView;
        }
    }
}