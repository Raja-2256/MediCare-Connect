package com.example.medicareconnect;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class DoctorProfileViewActivity extends AppCompatActivity {

    private ProgressBar progressBar;

    private TextView tvName;
    private TextView tvEmail;
    private TextView tvPhone;
    private TextView tvSpecialization;
    private TextView tvExperience;

    private FirebaseAuth auth = FirebaseAuth.getInstance();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_profile_view);

        progressBar = findViewById(R.id.progressBar);
        ImageView btnBack = findViewById(R.id.btnBack);

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvSpecialization = findViewById(R.id.tvSpecialization);
        tvExperience = findViewById(R.id.tvExperience);

        btnBack.setOnClickListener(v -> finish());

        loadProfile();
    }

    private void loadProfile() {

        if (auth.getCurrentUser() == null) {
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        progressBar.setVisibility(View.VISIBLE);

        db.collection("doctors")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    progressBar.setVisibility(View.GONE);

                    if (!documentSnapshot.exists()) {
                        Toast.makeText(
                                DoctorProfileViewActivity.this,
                                "Profile not found",
                                Toast.LENGTH_SHORT
                        ).show();
                        finish();
                        return;
                    }

                    String name = documentSnapshot.getString("fullName");
                    String email = documentSnapshot.getString("email");
                    String phone = documentSnapshot.getString("phone");
                    String specialization = documentSnapshot.getString("specialization");
                    Long experience = documentSnapshot.getLong("experience");

                    tvName.setText("Name: " + (name != null ? name : "-"));
                    tvEmail.setText("Email: " + (email != null ? email : "-"));
                    tvPhone.setText("Phone: " + (phone != null ? phone : "-"));
                    tvSpecialization.setText("Specialization: " +
                            (specialization != null ? specialization : "-"));
                    tvExperience.setText("Experience: " +
                            (experience != null ? experience : "-") + " years");

                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(
                            DoctorProfileViewActivity.this,
                            "Failed to load profile",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }
}
