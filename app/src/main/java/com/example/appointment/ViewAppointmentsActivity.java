package com.example.appointment;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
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
import android.widget.Toast;

import androidx.cardview.widget.CardView;

import java.util.ArrayList;

public class ViewAppointmentsActivity extends AppCompatActivity {

    DatabaseHelper db;
    ListView listView;
    LinearLayout layoutEmpty;
    ImageView btnBack;
    TextView tabAll, tabPending, tabApproved, tabRejected;

    ArrayList<AppointmentItem> appointments = new ArrayList<>();
    AppointmentAdapter adapter;
    String currentFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_appointments);

        db          = new DatabaseHelper(this);
        listView    = findViewById(R.id.listViewAppointments);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        btnBack     = findViewById(R.id.btnBack);

        tabAll      = findViewById(R.id.tabAll);
        tabPending  = findViewById(R.id.tabPending);
        tabApproved = findViewById(R.id.tabApproved);
        tabRejected = findViewById(R.id.tabRejected);

        btnBack.setOnClickListener(v -> finish());

        // Tab clicks
        tabAll.setOnClickListener(v      -> applyFilter("All"));
        tabPending.setOnClickListener(v  -> applyFilter("Pending"));
        tabApproved.setOnClickListener(v -> applyFilter("Approved"));
        tabRejected.setOnClickListener(v -> applyFilter("Rejected"));

        loadAppointments("All");
    }

    private void applyFilter(String filter) {
        currentFilter = filter;
        setActiveTab(filter);
        loadAppointments(filter);
    }

    private void setActiveTab(String active) {
        // Reset all tabs
        for (TextView tab : new TextView[]{tabAll, tabPending, tabApproved, tabRejected}) {
            tab.setTextColor(Color.parseColor("#5A8BB0"));
            tab.setBackgroundResource(R.drawable.bg_tab_inactive);
        }
        // Highlight selected
        TextView selected = active.equals("All")      ? tabAll
                : active.equals("Pending")  ? tabPending
                : active.equals("Approved") ? tabApproved
                :                             tabRejected;
        selected.setTextColor(Color.parseColor("#4FC3F7"));
        selected.setBackgroundResource(R.drawable.bg_tab_active);
    }

    private void loadAppointments(String filter) {
        appointments.clear();
        Cursor cursor = filter.equals("All")
                ? db.getAllAppointments()
                : db.getAppointmentsByStatus(filter);

        if (cursor.moveToFirst()) {
            do {
                int    id          = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPT_ID));
                String patientName = cursor.getString(cursor.getColumnIndexOrThrow("patient_name"));
                String doctorName  = cursor.getString(cursor.getColumnIndexOrThrow("doctor_name"));
                String date        = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPT_DATE));
                String time        = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPT_TIME));
                String status      = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPT_STATUS));
                appointments.add(new AppointmentItem(id, patientName, doctorName, date, time, status));
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter = new AppointmentAdapter();
        listView.setAdapter(adapter);
        toggleEmpty();
    }

    private void toggleEmpty() {
        boolean empty = appointments.isEmpty();
        listView.setVisibility(empty ? View.GONE : View.VISIBLE);
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void confirmAction(int appointmentId, String action) {
        new AlertDialog.Builder(this)
                .setTitle(action + " Appointment")
                .setMessage("Are you sure you want to " + action.toLowerCase() + " this appointment?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    String newStatus = action.equals("Approve") ? "Approved" : "Rejected";
                    db.updateAppointmentStatus(appointmentId, newStatus);
                    Toast.makeText(this, "Appointment " + newStatus, Toast.LENGTH_SHORT).show();
                    loadAppointments(currentFilter);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ── Data model ───────────────────────────────────────────
    static class AppointmentItem {
        int id;
        String patientName, doctorName, date, time, status;
        AppointmentItem(int id, String pName, String dName, String date, String time, String status) {
            this.id = id; this.patientName = pName; this.doctorName = dName;
            this.date = date; this.time = time; this.status = status;
        }
    }

    // ── Adapter ──────────────────────────────────────────────
    class AppointmentAdapter extends BaseAdapter {
        @Override public int getCount() { return appointments.size(); }
        @Override public Object getItem(int pos) { return appointments.get(pos); }
        @Override public long getItemId(int pos) { return appointments.get(pos).id; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.list_item_appointment, parent, false);
            }
            AppointmentItem appt = appointments.get(position);

            TextView tvDay         = convertView.findViewById(R.id.tvDay);
            TextView tvMonth       = convertView.findViewById(R.id.tvMonth);
            TextView tvPatient     = convertView.findViewById(R.id.tvPatientName);
            TextView tvDoctor      = convertView.findViewById(R.id.tvDoctorName);
            TextView tvTime        = convertView.findViewById(R.id.tvTime);
            TextView tvStatus      = convertView.findViewById(R.id.tvStatus);
            LinearLayout layoutAct = convertView.findViewById(R.id.layoutActions);
            CardView btnApprove    = convertView.findViewById(R.id.btnApprove);
            CardView btnReject     = convertView.findViewById(R.id.btnReject);

            // Parse date → "24 MAY"
            try {
                String[] parts = appt.date.split("-"); // expects YYYY-MM-DD
                tvDay.setText(parts[2]);
                String[] months = {"JAN","FEB","MAR","APR","MAY","JUN",
                        "JUL","AUG","SEP","OCT","NOV","DEC"};
                tvMonth.setText(months[Integer.parseInt(parts[1]) - 1]);
            } catch (Exception e) {
                tvDay.setText("--");
                tvMonth.setText("---");
            }

            tvPatient.setText(appt.patientName);
            tvDoctor.setText(appt.doctorName);
            tvTime.setText(appt.time);
            tvStatus.setText(appt.status);

            // Colour status badge
            switch (appt.status) {
                case "Approved":
                    tvStatus.setTextColor(Color.parseColor("#81C784"));
                    tvStatus.setBackgroundResource(R.drawable.bg_badge_approved);
                    break;
                case "Rejected":
                    tvStatus.setTextColor(Color.parseColor("#EF5350"));
                    tvStatus.setBackgroundResource(R.drawable.bg_badge_rejected);
                    break;
                default: // Pending
                    tvStatus.setTextColor(Color.parseColor("#FFB74D"));
                    tvStatus.setBackgroundResource(R.drawable.bg_badge_pending);
            }

            // Show action buttons only for Pending
            if (appt.status.equals("Pending")) {
                layoutAct.setVisibility(View.VISIBLE);
                btnApprove.setOnClickListener(v -> confirmAction(appt.id, "Approve"));
                btnReject.setOnClickListener(v  -> confirmAction(appt.id, "Reject"));
            } else {
                layoutAct.setVisibility(View.GONE);
            }

            return convertView;
        }
    }
}