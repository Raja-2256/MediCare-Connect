package com.example.medicareconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "MyPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Delay for 2 seconds to show splash screen
        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            // Load login session from SharedPreferences
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
            String role = prefs.getString("userRole", ""); // ✅ CORRECT KEY

            // Safety check with Firebase Auth as well
            if (isLoggedIn && FirebaseAuth.getInstance().getCurrentUser() != null) {

                Intent intent;

                // Navigate to appropriate dashboard based on role
                switch (role.toLowerCase()) {
                    case "patient":
                        intent = new Intent(SplashActivity.this, PatientDashboardActivity.class);
                        break;
                    case "doctor":
                        intent = new Intent(SplashActivity.this, DoctorDashboardActivity.class);
                        break;
                    case "admin":
                        intent = new Intent(SplashActivity.this, AdminDashboardActivity.class);
                        break;
                    default:
                        intent = new Intent(SplashActivity.this, LoginActivity.class);
                        break;
                }

                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);

            } else {
                // Not logged in → go to LoginActivity
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }

        }, 2000); // 2 seconds splash delay
    }
}