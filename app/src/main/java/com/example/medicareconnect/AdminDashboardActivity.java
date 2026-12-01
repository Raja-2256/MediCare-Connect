package com.example.medicareconnect;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboardActivity extends AppCompatActivity {

    private boolean isMenuOpen = false;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        auth = FirebaseAuth.getInstance();

        // 🔐 Safety check
        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        LinearLayout menuLayout = findViewById(R.id.menuLayout);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // ☰ Menu toggle
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isMenuOpen = !isMenuOpen;
                menuLayout.setVisibility(isMenuOpen ? View.VISIBLE : View.GONE);
            }
        });

        // Menu options
        findViewById(R.id.menuUsers).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AdminDashboardActivity.this,
                        "Manage Users", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.menuDoctors).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AdminDashboardActivity.this,
                        "Manage Doctors", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.menuReports).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AdminDashboardActivity.this,
                        "Reports", Toast.LENGTH_SHORT).show();
            }
        });

        // 🚪 Logout
        findViewById(R.id.menuLogout).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeMenu(menuLayout);
                showLogoutConfirmation();
            }
        });
    }

    // ---------------- HELPERS ----------------

    private void closeMenu(LinearLayout menuLayout) {
        isMenuOpen = false;
        menuLayout.setVisibility(View.GONE);
    }

    private void showLogoutConfirmation() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Logout");
        builder.setMessage("Are you sure you want to logout?");

        // Yes → Perform logout
        builder.setPositiveButton("Yes", (dialog, which) -> {
            dialog.dismiss();
            performLogout();
        });

        // No → Cancel
        builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());

        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    private void performLogout() {

        // Firebase sign out
        auth.signOut();

        // Navigate to LoginActivity
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
