package com.example.medicareconnect;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.core.view.GravityCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import android.view.View;

import java.util.Locale;

public class DoctorDashboardActivity extends AppCompatActivity {

    private boolean isMenuOpen = false;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private static final String PREFS_NAME = "MyPrefs";
    private static final int LOCATION_PERMISSION_CODE = 3001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dashboard);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // 🔐 SESSION CHECK
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
        String role = prefs.getString("userRole", "");

        if (!isLoggedIn || auth.getCurrentUser() == null || !role.equalsIgnoreCase("doctor")) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // ✅ Insets Fix
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // 🔹 Drawer Layout
        DrawerLayout drawerLayout = findViewById(R.id.drawerLayout);

        // 🔹 Views
        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        LinearLayout menuLayout = findViewById(R.id.menuLayout); // (kept as you asked)
        FloatingActionButton fabEmergency = findViewById(R.id.fabEmergency);



        // Toolbar setup
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // ☰ UPDATED Menu Toggle (Drawer Open)
        LinearLayout menuLocation = findViewById(R.id.menuLocation);

        menuLocation.setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            startActivity(new Intent(DoctorDashboardActivity.this, DoctorLocationActivity.class));
        });
        toolbar.setNavigationOnClickListener(v -> {
            drawerLayout.openDrawer(GravityCompat.START);
        });

        // 👤 Profile
        findViewById(R.id.menuProfile).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            checkDoctorProfile();
        });

        // 📅 Appointments
        findViewById(R.id.menuAppointments).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);

            Intent intent = new Intent(DoctorDashboardActivity.this,
                    DoctorAppointmentsActivity.class);

            startActivity(intent);
        });

        // 🔒 Logout
        findViewById(R.id.menuLogout).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            showLogoutConfirmation();
        });

        // 🚨 Emergency
        fabEmergency.setOnClickListener(v ->
                Toast.makeText(this, "Emergency Call...", Toast.LENGTH_SHORT).show());

        // Appointment panel controls


        // 📍 Start Location Tracking


        loadDoctorRatings();
    }

    // ---------------- MENU HELPERS ----------------

    private void closeMenu(LinearLayout menuLayout) {
        isMenuOpen = false;
        menuLayout.setVisibility(LinearLayout.GONE);
    }

    private void checkDoctorProfile() {

        if (auth.getCurrentUser() == null) return;

        String uid = auth.getCurrentUser().getUid();

        db.collection("doctors").document(uid)
                .get()
                .addOnSuccessListener(doc -> {

                    if (doc.exists() && doc.getString("fullName") != null) {

                        // ✅ Profile already filled
                        Intent intent = new Intent(
                                DoctorDashboardActivity.this,
                                DoctorProfileViewActivity.class
                        );
                        startActivity(intent);

                    } else {

                        // ❗ Profile not filled → Force form
                        Intent intent = new Intent(
                                DoctorDashboardActivity.this,
                                DoctorProfileFormActivity.class
                        );

                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                                Intent.FLAG_ACTIVITY_CLEAR_TASK);

                        startActivity(intent);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to load profile",
                                Toast.LENGTH_SHORT).show());
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    dialog.dismiss();
                    performLogout();
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void performLogout() {
        auth.signOut();

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().clear().apply();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // ---------------- RATINGS ----------------

    private void loadDoctorRatings() {
        if (auth.getCurrentUser() == null) return;

        String doctorId = auth.getCurrentUser().getUid();

        db.collection("doctors")
                .document(doctorId)
                .collection("ratings")
                .get()
                .addOnSuccessListener(docs -> {

                    double total = 0.0;
                    int count = docs.size();

                    for (QueryDocumentSnapshot doc : docs) {
                        Double rating = doc.getDouble("rating");
                        if (rating != null) total += rating;
                    }

                    double average = count == 0 ? 0.0 : total / count;

                    String formatted =
                            String.format(Locale.getDefault(), "%.1f", average);

                    Toast.makeText(this,
                            "Your Average Rating: " + formatted + " ⭐",
                            Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to load ratings",
                                Toast.LENGTH_SHORT).show());
    }

    // ---------------- LOCATION ----------------

    private void requestLocationPermission() {

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE
            );

        } else {
            startLocationTracking();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            startLocationTracking();

        } else {
            Toast.makeText(this,
                    "Location permission denied",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void startLocationTracking() {
        LocationHelper locationHelper = new LocationHelper(this, "doctor");
        locationHelper.startLocationUpdates();

        Toast.makeText(this,
                "Doctor location tracking started",
                Toast.LENGTH_SHORT).show();
    }
}