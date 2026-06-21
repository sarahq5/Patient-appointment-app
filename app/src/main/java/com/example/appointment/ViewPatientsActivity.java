package com.example.appointment;

import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;

public class ViewPatientsActivity extends AppCompatActivity {

    DatabaseHelper db;
    ListView listView;
    LinearLayout layoutEmpty;
    TextView tvPatientCount;
    EditText etSearch;
    ImageView btnBack;

    ArrayList<PatientItem> allPatients = new ArrayList<>();
    ArrayList<PatientItem> filteredPatients = new ArrayList<>();
    PatientAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_patients);

        db             = new DatabaseHelper(this);
        listView       = findViewById(R.id.listViewPatients);
        layoutEmpty    = findViewById(R.id.layoutEmpty);
        tvPatientCount = findViewById(R.id.tvPatientCount);
        etSearch       = findViewById(R.id.etSearch);
        btnBack        = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        loadPatients();

        // Live search
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterPatients(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void loadPatients() {
        allPatients.clear();
        Cursor cursor = db.getAllPatients();
        if (cursor.moveToFirst()) {
            do {
                int    id    = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID));
                String name  = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_NAME));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_EMAIL));
                allPatients.add(new PatientItem(id, name, email));
            } while (cursor.moveToNext());
        }
        cursor.close();

        filteredPatients.clear();
        filteredPatients.addAll(allPatients);

        tvPatientCount.setText(allPatients.size() + " total");

        adapter = new PatientAdapter();
        listView.setAdapter(adapter);
        toggleEmpty();
    }

    private void filterPatients(String query) {
        filteredPatients.clear();
        for (PatientItem p : allPatients) {
            if (p.name.toLowerCase().contains(query.toLowerCase()) ||
                    p.email.toLowerCase().contains(query.toLowerCase())) {
                filteredPatients.add(p);
            }
        }
        adapter.notifyDataSetChanged();
        toggleEmpty();
    }

    private void toggleEmpty() {
        if (filteredPatients.isEmpty()) {
            listView.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            listView.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
        }
    }

    // ── Data model ───────────────────────────────────────────
    static class PatientItem {
        int id; String name, email;
        PatientItem(int id, String name, String email) {
            this.id = id; this.name = name; this.email = email;
        }
    }

    // ── Adapter ──────────────────────────────────────────────
    class PatientAdapter extends BaseAdapter {
        @Override public int getCount() { return filteredPatients.size(); }
        @Override public Object getItem(int pos) { return filteredPatients.get(pos); }
        @Override public long getItemId(int pos) { return filteredPatients.get(pos).id; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.list_item_patient, parent, false);
            }
            PatientItem p = filteredPatients.get(position);

            TextView tvInitial = convertView.findViewById(R.id.tvInitial);
            TextView tvName    = convertView.findViewById(R.id.tvPatientName);
            TextView tvEmail   = convertView.findViewById(R.id.tvPatientEmail);

            tvName.setText(p.name);
            tvEmail.setText(p.email);
            // Show first letter as avatar initial
            tvInitial.setText(p.name.substring(0, 1).toUpperCase());

            return convertView;
        }
    }
}