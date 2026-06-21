package com.example.appointment;

import androidx.appcompat.app.AppCompatActivity;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.cardview.widget.CardView;

public class EditProfileActivity extends AppCompatActivity {

    DatabaseHelper db;
    int userId;

    TextView tvAvatarInitial, tvEmail;
    EditText etName, etNewPassword;
    CardView btnSaveProfile;
    ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        db = new DatabaseHelper(this);

        SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
        userId = prefs.getInt("userId", -1);

        tvAvatarInitial = findViewById(R.id.tvAvatarInitial);
        tvEmail         = findViewById(R.id.tvEmail);
        etName          = findViewById(R.id.etName);
        etNewPassword   = findViewById(R.id.etNewPassword);
        btnSaveProfile  = findViewById(R.id.btnSaveProfile);
        btnBack         = findViewById(R.id.btnBack);

        loadCurrentData();

        btnBack.setOnClickListener(v -> finish());
        btnSaveProfile.setOnClickListener(v -> saveProfile());
    }

    private void loadCurrentData() {
        Cursor cursor = db.getReadableDatabase().rawQuery(
                "SELECT name, email FROM users WHERE id = ?",
                new String[]{String.valueOf(userId)}
        );
        if (cursor.moveToFirst()) {
            String name  = cursor.getString(0);
            String email = cursor.getString(1);
            etName.setText(name);
            tvEmail.setText(email);
            tvAvatarInitial.setText(name.substring(0, 1).toUpperCase());
        }
        cursor.close();
    }

    private void saveProfile() {
        String newName = etName.getText().toString().trim();
        String newPass = etNewPassword.getText().toString().trim();

        if (TextUtils.isEmpty(newName)) {
            etName.setError("Name cannot be empty");
            etName.requestFocus();
            return;
        }

        SQLiteDatabase sqlDb = db.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", newName);

        // Only update password if user typed something
        if (!TextUtils.isEmpty(newPass)) {
            if (newPass.length() < 6) {
                etNewPassword.setError("Min 6 characters");
                etNewPassword.requestFocus();
                return;
            }
            cv.put("password", newPass);
        }

        int rows = sqlDb.update("users", cv, "id = ?",
                new String[]{String.valueOf(userId)});

        if (rows > 0) {
            // Update session name
            getSharedPreferences("session", MODE_PRIVATE)
                    .edit()
                    .putString("name", newName)
                    .apply();
            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update failed. Try again.", Toast.LENGTH_SHORT).show();
        }
    }
}