package com.example.medicareconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private ProgressBar progressBar;

    // SharedPreferences key
    private static final String PREFS_NAME = "MyPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        progressBar = findViewById(R.id.progressBar);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                showToast("Please fill all fields");
                return;
            }

            loginUser(email, password);
        });

        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class))
        );
    }

    private void loginUser(String email, String password) {
        progressBar.setVisibility(android.view.View.VISIBLE);
        btnLogin.setEnabled(false);

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {

                    if (auth.getCurrentUser() == null) {
                        showToast("User not found");
                        resetUI();
                        return;
                    }

                    String uid = auth.getCurrentUser().getUid();

                    db.collection("users").document(uid)
                            .get()
                            .addOnSuccessListener(document -> {

                                if (document == null || !document.exists()) {
                                    showToast("User data not found");
                                    resetUI();
                                    return;
                                }

                                String role = document.getString("role");

                                if (role == null || role.isEmpty()) {
                                    showToast("User role not found");
                                    resetUI();
                                    return;
                                }

                                role = role.toLowerCase();

                                Class<?> nextActivity;

                                switch (role) {
                                    case "patient":
                                        nextActivity = PatientDashboardActivity.class;
                                        break;
                                    case "doctor":
                                        nextActivity = DoctorDashboardActivity.class;
                                        break;
                                    case "admin":
                                        nextActivity = AdminDashboardActivity.class;
                                        break;
                                    default:
                                        showToast("Unknown user role");
                                        resetUI();
                                        return;
                                }

                                // ✅ Save login session in SharedPreferences
                                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                                SharedPreferences.Editor editor = prefs.edit();
                                editor.putBoolean("isLoggedIn", true);
                                editor.putString("userId", uid);
                                editor.putString("userRole", role); // ✅ KEY MATCHES SplashActivity
                                editor.putString("email", email);
                                editor.apply();

                                // Start dashboard
                                Intent intent = new Intent(LoginActivity.this, nextActivity);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);

                            })
                            .addOnFailureListener(e -> {
                                showToast("Failed to fetch user role");
                                resetUI();
                            });

                })
                .addOnFailureListener(e -> {
                    showToast(e.getMessage() != null ? e.getMessage() : "Login Failed");
                    resetUI();
                });
    }

    private void showToast(String message) {
        Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
    }

    private void resetUI() {
        progressBar.setVisibility(android.view.View.GONE);
        btnLogin.setEnabled(true);
    }
}