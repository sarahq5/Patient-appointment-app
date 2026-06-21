package com.example.appointment;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // ── DB info ──────────────────────────────────────────────
    private static final String DB_NAME    = "appointment.db";
    private static final int    DB_VERSION = 1;

    // ── Table: users ─────────────────────────────────────────
    public static final String TABLE_USERS     = "users";
    public static final String COL_USER_ID     = "id";
    public static final String COL_USER_NAME   = "name";
    public static final String COL_USER_EMAIL  = "email";
    public static final String COL_USER_PASS   = "password";
    public static final String COL_USER_ROLE   = "role";   // "admin" | "patient"

    // ── Table: doctors ───────────────────────────────────────
    public static final String TABLE_DOCTORS   = "doctors";
    public static final String COL_DOC_ID      = "id";
    public static final String COL_DOC_NAME    = "name";
    public static final String COL_DOC_SPEC    = "specialization";
    public static final String COL_DOC_PHONE   = "phone";

    // ── Table: appointments ──────────────────────────────────
    public static final String TABLE_APPT      = "appointments";
    public static final String COL_APPT_ID     = "id";
    public static final String COL_APPT_PAT_ID = "patient_id";
    public static final String COL_APPT_DOC_ID = "doctor_id";
    public static final String COL_APPT_DATE   = "date";
    public static final String COL_APPT_TIME   = "time";
    public static final String COL_APPT_STATUS = "status";  // "Pending"|"Approved"|"Rejected"

    // ── CREATE statements ────────────────────────────────────
    private static final String CREATE_USERS =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    COL_USER_ID    + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_USER_NAME  + " TEXT NOT NULL, " +
                    COL_USER_EMAIL + " TEXT UNIQUE NOT NULL, " +
                    COL_USER_PASS  + " TEXT NOT NULL, " +
                    COL_USER_ROLE  + " TEXT NOT NULL DEFAULT 'patient'" +
                    ");";

    private static final String CREATE_DOCTORS =
            "CREATE TABLE " + TABLE_DOCTORS + " (" +
                    COL_DOC_ID    + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_DOC_NAME  + " TEXT NOT NULL, " +
                    COL_DOC_SPEC  + " TEXT NOT NULL, " +
                    COL_DOC_PHONE + " TEXT" +
                    ");";

    private static final String CREATE_APPT =
            "CREATE TABLE " + TABLE_APPT + " (" +
                    COL_APPT_ID     + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_APPT_PAT_ID + " INTEGER NOT NULL, " +
                    COL_APPT_DOC_ID + " INTEGER NOT NULL, " +
                    COL_APPT_DATE   + " TEXT NOT NULL, " +
                    COL_APPT_TIME   + " TEXT NOT NULL, " +
                    COL_APPT_STATUS + " TEXT NOT NULL DEFAULT 'Pending', " +
                    "FOREIGN KEY(" + COL_APPT_PAT_ID + ") REFERENCES " + TABLE_USERS  + "(" + COL_USER_ID  + "), " +
                    "FOREIGN KEY(" + COL_APPT_DOC_ID + ") REFERENCES " + TABLE_DOCTORS + "(" + COL_DOC_ID + ")" +
                    ");";

    // ────────────────────────────────────────────────────────
    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USERS);
        db.execSQL(CREATE_DOCTORS);
        db.execSQL(CREATE_APPT);

        // Seed default admin account
        ContentValues admin = new ContentValues();
        admin.put(COL_USER_NAME,  "Admin");
        admin.put(COL_USER_EMAIL, "admin@appointment.com");
        admin.put(COL_USER_PASS,  "admin123");
        admin.put(COL_USER_ROLE,  "admin");
        db.insert(TABLE_USERS, null, admin);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DOCTORS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ══════════════════════════════════════════════════════════
    //  USER METHODS
    // ══════════════════════════════════════════════════════════

    /** Register a new patient. Returns row id, or -1 on failure. */
    public long registerUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_NAME,  name);
        cv.put(COL_USER_EMAIL, email);
        cv.put(COL_USER_PASS,  password);
        cv.put(COL_USER_ROLE,  "patient");
        return db.insert(TABLE_USERS, null, cv);
    }

    /**
     * Validate login.
     * @return Cursor with 1 row (id, name, email, role) if valid, else empty.
     */
    public Cursor loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT " + COL_USER_ID + ", " + COL_USER_NAME + ", " +
                        COL_USER_EMAIL + ", " + COL_USER_ROLE +
                        " FROM " + TABLE_USERS +
                        " WHERE " + COL_USER_EMAIL + " = ? AND " + COL_USER_PASS + " = ?",
                new String[]{email, password}
        );
    }

    /** All patients (role = patient). */
    public Cursor getAllPatients() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_USERS +
                        " WHERE " + COL_USER_ROLE + " = 'patient'" +
                        " ORDER BY " + COL_USER_NAME + " ASC",
                null
        );
    }

    // ══════════════════════════════════════════════════════════
    //  DOCTOR METHODS
    // ══════════════════════════════════════════════════════════

    /** Add a new doctor. Returns row id. */
    public long addDoctor(String name, String specialization, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_DOC_NAME,  name);
        cv.put(COL_DOC_SPEC,  specialization);
        cv.put(COL_DOC_PHONE, phone);
        return db.insert(TABLE_DOCTORS, null, cv);
    }

    /** All doctors ordered by name. */
    public Cursor getAllDoctors() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_DOCTORS + " ORDER BY " + COL_DOC_NAME + " ASC",
                null
        );
    }

    // ══════════════════════════════════════════════════════════
    //  APPOINTMENT METHODS
    // ══════════════════════════════════════════════════════════

    /** Book a new appointment. Status defaults to Pending. */
    public long bookAppointment(int patientId, int doctorId, String date, String time) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_APPT_PAT_ID, patientId);
        cv.put(COL_APPT_DOC_ID, doctorId);
        cv.put(COL_APPT_DATE,   date);
        cv.put(COL_APPT_TIME,   time);
        cv.put(COL_APPT_STATUS, "Pending");
        return db.insert(TABLE_APPT, null, cv);
    }

    /**
     * All appointments joined with patient name and doctor name.
     * Returns: appt.id, patient name, doctor name, date, time, status
     */
    public Cursor getAllAppointments() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT a." + COL_APPT_ID + ", " +
                        "u." + COL_USER_NAME  + " AS patient_name, " +
                        "d." + COL_DOC_NAME   + " AS doctor_name, " +
                        "a." + COL_APPT_DATE  + ", " +
                        "a." + COL_APPT_TIME  + ", " +
                        "a." + COL_APPT_STATUS +
                        " FROM " + TABLE_APPT + " a" +
                        " JOIN " + TABLE_USERS   + " u ON a." + COL_APPT_PAT_ID + " = u." + COL_USER_ID +
                        " JOIN " + TABLE_DOCTORS + " d ON a." + COL_APPT_DOC_ID + " = d." + COL_DOC_ID +
                        " ORDER BY a." + COL_APPT_DATE + " DESC",
                null
        );
    }

    /**
     * Appointments for one patient only.
     */
    public Cursor getAppointmentsByPatient(int patientId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT a." + COL_APPT_ID + ", " +
                        "u." + COL_USER_NAME  + " AS patient_name, " +
                        "d." + COL_DOC_NAME   + " AS doctor_name, " +
                        "a." + COL_APPT_DATE  + ", " +
                        "a." + COL_APPT_TIME  + ", " +
                        "a." + COL_APPT_STATUS +
                        " FROM " + TABLE_APPT + " a" +
                        " JOIN " + TABLE_USERS   + " u ON a." + COL_APPT_PAT_ID + " = u." + COL_USER_ID +
                        " JOIN " + TABLE_DOCTORS + " d ON a." + COL_APPT_DOC_ID + " = d." + COL_DOC_ID +
                        " WHERE a." + COL_APPT_PAT_ID + " = ?" +
                        " ORDER BY a." + COL_APPT_DATE + " DESC",
                new String[]{String.valueOf(patientId)}
        );
    }

    /**
     * Appointments filtered by status ("Pending" / "Approved" / "Rejected").
     */
    public Cursor getAppointmentsByStatus(String status) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT a." + COL_APPT_ID + ", " +
                        "u." + COL_USER_NAME  + " AS patient_name, " +
                        "d." + COL_DOC_NAME   + " AS doctor_name, " +
                        "a." + COL_APPT_DATE  + ", " +
                        "a." + COL_APPT_TIME  + ", " +
                        "a." + COL_APPT_STATUS +
                        " FROM " + TABLE_APPT + " a" +
                        " JOIN " + TABLE_USERS   + " u ON a." + COL_APPT_PAT_ID + " = u." + COL_USER_ID +
                        " JOIN " + TABLE_DOCTORS + " d ON a." + COL_APPT_DOC_ID + " = d." + COL_DOC_ID +
                        " WHERE a." + COL_APPT_STATUS + " = ?" +
                        " ORDER BY a." + COL_APPT_DATE + " DESC",
                new String[]{status}
        );
    }

    /** Update appointment status. */
    public int updateAppointmentStatus(int appointmentId, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_APPT_STATUS, newStatus);
        return db.update(TABLE_APPT, cv,
                COL_APPT_ID + " = ?",
                new String[]{String.valueOf(appointmentId)}
        );
    }
}