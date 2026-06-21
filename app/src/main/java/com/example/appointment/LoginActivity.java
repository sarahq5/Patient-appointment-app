package com.example.appointment;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.cardview.widget.CardView;

public class LoginActivity extends AppCompatActivity {

    DatabaseHelper db;

    // Tabs
    TextView tabLogin, tabRegister;
    LinearLayout layoutLogin, layoutRegister;

    // Role selector
    TextView roleAdmin, rolePatient;
    String selectedRole = "patient"; // default

    // Login fields
    EditText etLoginEmail, etLoginPassword;
    ImageView ivTogglePass;
    CardView btnLogin;
    boolean passVisible = false;

    // Register fields
    EditText etRegName, etRegEmail, etRegPassword, etRegConfirm;
    CardView btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);

        // Auto-login if session exists
        SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
        if (prefs.contains("userId")) {
            routeUser(prefs.getString("role", "patient"), prefs.getInt("userId", -1));
            return;
        }

        bindViews();
        setListeners();
        // Check if opened from Register link
        if (getIntent().getBooleanExtra("showRegister", false)) {
            showForm(false); // show register tab
        }
    }

    private void bindViews() {
        tabLogin    = findViewById(R.id.tabLogin);
        tabRegister = findViewById(R.id.tabRegister);
        layoutLogin = findViewById(R.id.layoutLogin);
        layoutRegister = findViewById(R.id.layoutRegister);

        roleAdmin   = findViewById(R.id.roleAdmin);
        rolePatient = findViewById(R.id.rolePatient);

        etLoginEmail    = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        ivTogglePass    = findViewById(R.id.ivTogglePass);
        btnLogin        = findViewById(R.id.btnLogin);

        etRegName    = findViewById(R.id.etRegName);
        etRegEmail   = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        etRegConfirm = findViewById(R.id.etRegConfirm);
        btnRegister  = findViewById(R.id.btnRegister);
    }

    private void setListeners() {
        // ── Form tab switch ──────────────────────────────────
        tabLogin.setOnClickListener(v -> showForm(true));
        tabRegister.setOnClickListener(v -> showForm(false));

        // ── Role selector ────────────────────────────────────
        roleAdmin.setOnClickListener(v -> selectRole("admin"));
        rolePatient.setOnClickListener(v -> selectRole("patient"));

        // ── Toggle password visibility ───────────────────────
        ivTogglePass.setOnClickListener(v -> {
            passVisible = !passVisible;
            if (passVisible) {
                etLoginPassword.setInputType(
                        android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                ivTogglePass.setColorFilter(Color.parseColor("#4FC3F7"));
            } else {
                etLoginPassword.setInputType(
                        android.text.InputType.TYPE_CLASS_TEXT |
                                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
                ivTogglePass.setColorFilter(Color.parseColor("#2A4A7F"));
            }
            etLoginPassword.setSelection(etLoginPassword.getText().length());
        });

        // ── Login ────────────────────────────────────────────
        btnLogin.setOnClickListener(v -> attemptLogin());

        // ── Register ─────────────────────────────────────────
        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    // ── Show Login or Register form ──────────────────────────
    private void showForm(boolean showLogin) {
        layoutLogin.setVisibility(showLogin    ? View.VISIBLE : View.GONE);
        layoutRegister.setVisibility(showLogin ? View.GONE    : View.VISIBLE);

        tabLogin.setTextColor(showLogin
                ? Color.parseColor("#FFFFFF") : Color.parseColor("#5A8BB0"));
        tabLogin.setBackgroundResource(showLogin
                ? R.drawable.bg_tab_selected : 0);

        tabRegister.setTextColor(showLogin
                ? Color.parseColor("#5A8BB0") : Color.parseColor("#FFFFFF"));
        tabRegister.setBackgroundResource(showLogin
                ? 0 : R.drawable.bg_tab_selected);
    }

    // ── Role toggle ──────────────────────────────────────────
    private void selectRole(String role) {
        selectedRole = role;
        if (role.equals("admin")) {
            roleAdmin.setTextColor(Color.parseColor("#4FC3F7"));
            roleAdmin.setTextColor(Color.WHITE);
            roleAdmin.setBackgroundResource(R.drawable.bg_tab_active);
            rolePatient.setTextColor(Color.parseColor("#5A8BB0"));
            rolePatient.setBackgroundResource(R.drawable.bg_tab_inactive);
        } else {
            rolePatient.setTextColor(Color.WHITE);
            rolePatient.setBackgroundResource(R.drawable.bg_tab_active);
            roleAdmin.setTextColor(Color.parseColor("#5A8BB0"));
            roleAdmin.setBackgroundResource(R.drawable.bg_tab_inactive);
        }
    }

    // ── LOGIN logic ──────────────────────────────────────────
    private void attemptLogin() {
        String email = etLoginEmail.getText().toString().trim();
        String pass  = etLoginPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etLoginEmail.setError("Enter email"); etLoginEmail.requestFocus(); return;
        }
        if (TextUtils.isEmpty(pass)) {
            etLoginPassword.setError("Enter password"); etLoginPassword.requestFocus(); return;
        }

        Cursor cursor = db.loginUser(email, pass);
        if (cursor.moveToFirst()) {
            int    userId   = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID));
            String dbRole   = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ROLE));
            String userName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_NAME));
            cursor.close();

            // Role mismatch check
            if (!dbRole.equals(selectedRole)) {
                Toast.makeText(this,
                        "This account is registered as " + dbRole + ". Please select the correct role.",
                        Toast.LENGTH_LONG).show();
                return;
            }

            // Save session
            getSharedPreferences("session", MODE_PRIVATE).edit()
                    .putInt("userId", userId)
                    .putString("role", dbRole)
                    .putString("name", userName)
                    .apply();

            Toast.makeText(this, "Welcome, " + userName + "!", Toast.LENGTH_SHORT).show();
            routeUser(dbRole, userId);
        } else {
            cursor.close();
            Toast.makeText(this, "Invalid email or password.", Toast.LENGTH_SHORT).show();
        }
    }

    // ── REGISTER logic ───────────────────────────────────────
    private void attemptRegister() {
        String name    = etRegName.getText().toString().trim();
        String email   = etRegEmail.getText().toString().trim();
        String pass    = etRegPassword.getText().toString().trim();
        String confirm = etRegConfirm.getText().toString().trim();

        if (TextUtils.isEmpty(name))  { etRegName.setError("Required"); etRegName.requestFocus(); return; }
        if (TextUtils.isEmpty(email)) { etRegEmail.setError("Required"); etRegEmail.requestFocus(); return; }
        if (pass.length() < 6)        { etRegPassword.setError("Min 6 characters"); etRegPassword.requestFocus(); return; }
        if (!pass.equals(confirm))    { etRegConfirm.setError("Passwords do not match"); etRegConfirm.requestFocus(); return; }

        long result = db.registerUser(name, email, pass);
        if (result != -1) {
            Toast.makeText(this, "Account created! Please login.", Toast.LENGTH_SHORT).show();
            showForm(true);
            etLoginEmail.setText(email);
        } else {
            Toast.makeText(this, "Email already registered.", Toast.LENGTH_SHORT).show();
        }
    }

    // ── Route to correct dashboard ───────────────────────────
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