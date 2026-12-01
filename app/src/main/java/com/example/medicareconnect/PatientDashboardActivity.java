package com.example.medicareconnect;

import android.Manifest; // ✅ ADDED
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.*;
import android.view.View;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.annotation.NonNull; // ✅ ADDED
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.navigation.NavigationView;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.core.view.GravityCompat;


public class PatientDashboardActivity extends AppCompatActivity {

    private boolean isMenuOpen = false;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private LinearLayout menuLayout;
    private LinearLayout layoutAppointments;
    private ImageView btnCloseAppointments;
    private Button btnBookAppointment;
    private Button btnViewAppointment;
    private Button btnRateDoctors;

    private TextView txtName, txtRegNo, txtTitle;
    private ImageView imgProfile;
    private ImageView imgHeaderProfile;

    private LocationHelper locationHelper; // ✅ for tracking

    private static final String PREFS_NAME = "MyPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_dashboard);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        imgHeaderProfile = findViewById(R.id.imgHeaderProfile);
        txtName = findViewById(R.id.txtName);
        txtRegNo = findViewById(R.id.txtRegNo);
        txtTitle = findViewById(R.id.txtTitle);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

        if (!isLoggedIn || auth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // ✅ Location + Notification
        requestLocationPermission();
        requestNotificationPermission();
        startNotificationService();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {
                    androidx.core.graphics.Insets bars =
                            insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return insets;
                });

        // ✅ Drawer + Toolbar Setup
        DrawerLayout drawerLayout = findViewById(R.id.drawerLayout);
        MaterialToolbar toolbar = findViewById(R.id.topAppBar);

        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new DoctorInfoFragment())
                    .commit();
        }

// ✅ PROFESSIONAL WAY
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.open_drawer,
                R.string.close_drawer
        );

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new DoctorInfoFragment())
                    .commit();
        }


        // ✅ Views
        btnCloseAppointments = findViewById(R.id.btnCloseAppointments);
        btnBookAppointment = findViewById(R.id.btnBookAppointment);
        btnViewAppointment = findViewById(R.id.btnViewAppointment);
        btnRateDoctors = findViewById(R.id.btnRateDoctors);
        imgProfile = findViewById(R.id.imgProfile);

        // ✅ Drawer Menu Clicks
        findViewById(R.id.menuProfile).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            checkPatientProfile();
        });



        findViewById(R.id.menuLogout).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            showLogoutConfirmation();
        });
        findViewById(R.id.menuAppointments).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            startActivity(new Intent(this, AppointmentDashboardActivity.class));
        });
        findViewById(R.id.menuDoctorInfo).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            startActivity(new Intent(this, DoctorInformationActivity.class));
        });
        findViewById(R.id.menuHospitalInfo).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            startActivity(new Intent(this, HospitalInfoActivity.class));
        });

        // ✅ Emergency FAB
        FloatingActionButton fabEmergency = findViewById(R.id.fabEmergency);
        fabEmergency.setOnClickListener(v -> showEmergencyPatientInfo());

        // ✅ Appointment Panel


        // ✅ Load Header
        loadPatientHeader();
    }

    // ---------------- LOCATION ----------------

    private void requestLocationPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                        2001
                );

            } else {
                startLocationTracking();
            }

        } else {
            startLocationTracking();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 2001) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(this,
                        "Location permission granted",
                        Toast.LENGTH_SHORT).show();

                startLocationTracking();

            } else {

                Toast.makeText(this,
                        "Location permission denied",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }
    // PatientDashboardActivity.java
    public void openFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit();
    }
    @Override
    public void onBackPressed() {
        DrawerLayout drawerLayout = findViewById(R.id.drawerLayout);

        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        } else {
            super.onBackPressed();
        }
    }
    private void startLocationTracking() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this,
                    "User not logged in",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        locationHelper = new LocationHelper(this, "patient");
        locationHelper.startLocationUpdates();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (locationHelper != null) {
            locationHelper.stopLocationUpdates();
        }
    }

    // ---------------- NOTIFICATIONS ----------------

    private void startNotificationService() {
        Intent intent = new Intent(this, DynamicNotificationService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        1001
                );
            }
        }
    }

    // ---------------- OTHER FEATURES (UNCHANGED) ----------------

    private void closeMenu() {
        isMenuOpen = false;
        menuLayout.setVisibility(LinearLayout.GONE);
    }

    private void loadPatientHeader() {

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String email = prefs.getString("email", "Patient");

        txtName.setText(email);
        txtTitle.setText("Medicare Connect");
        txtRegNo.setText("Reg No: 23BIT0383");

        imgHeaderProfile.setImageResource(R.drawable.ic_profile);
    }

    private void checkPatientProfile() {

        if (auth.getCurrentUser() == null) return;

        String uid = auth.getCurrentUser().getUid();

        db.collection("patients")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {

                    if (doc.exists() && doc.contains("fullName")) {

                        // ✅ Profile already filled
                        startActivity(new Intent(
                                PatientDashboardActivity.this,
                                PatientProfileViewActivity.class));

                    } else {

                        // ❌ Profile not filled properly
                        startActivity(new Intent(
                                PatientDashboardActivity.this,
                                PatientProfileFormActivity.class));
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
                .setPositiveButton("Yes", (d, which) -> {
                    d.dismiss();
                    performLogout();
                })
                .setNegativeButton("No", (d, which) -> d.dismiss())
                .show();
    }

    private void performLogout() {

        auth.signOut();

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().clear().apply();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }

    private void showEmergencyPatientInfo() {

        Cursor cursor = getContentResolver().query(
                Uri.parse("content://com.example.medicareconnect.provider/patients"),
                null, null, null, null
        );

        if (cursor != null) {
            if (cursor.moveToFirst()) {

                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String blood = cursor.getString(cursor.getColumnIndexOrThrow("bloodGroup"));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));

                Toast.makeText(this,
                        "🚑 Emergency Details\nName: " + name +
                                "\nBlood: " + blood +
                                "\nPhone: " + phone,
                        Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this,
                        "No local patient data available",
                        Toast.LENGTH_SHORT).show();
            }
            cursor.close();
        }
    }
}