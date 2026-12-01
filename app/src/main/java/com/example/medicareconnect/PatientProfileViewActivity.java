package com.example.medicareconnect;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class PatientProfileViewActivity extends AppCompatActivity {

    private ProgressBar progressBar;

    private TextView tvName, tvDob, tvGender, tvBlood,
            tvPhone, tvAddress, tvHeight, tvWeight, tvBMI;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_profile_view);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        ImageView btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);

        tvName = findViewById(R.id.tvName);
        tvDob = findViewById(R.id.tvDob);
        tvGender = findViewById(R.id.tvGender);
        tvBlood = findViewById(R.id.tvBlood);
        tvPhone = findViewById(R.id.tvPhone);
        tvAddress = findViewById(R.id.tvAddress);
        tvHeight = findViewById(R.id.tvHeight);
        tvWeight = findViewById(R.id.tvWeight);
        tvBMI = findViewById(R.id.tvBMI);

        // 🔙 Back arrow
        btnBack.setOnClickListener(v -> finish());

        loadProfile();
    }

    private void loadProfile() {

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this,
                    "User not logged in",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        progressBar.setVisibility(View.VISIBLE);

        db.collection("patients")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    progressBar.setVisibility(View.GONE);

                    if (!documentSnapshot.exists()) {
                        Toast.makeText(this,
                                "Profile not found",
                                Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    tvName.setText("Name : " +
                            safeString(documentSnapshot.getString("fullName")));

                    tvDob.setText("DOB : " +
                            safeString(documentSnapshot.getString("dob")));

                    tvGender.setText("Gender : " +
                            safeString(documentSnapshot.getString("gender")));

                    tvBlood.setText("Blood Group : " +
                            safeString(documentSnapshot.getString("bloodGroup")));

                    tvPhone.setText("Phone : " +
                            safeString(documentSnapshot.getString("phone")));

                    tvAddress.setText("Address : " +
                            safeString(documentSnapshot.getString("address")));

                    Double height = documentSnapshot.getDouble("height");
                    Double weight = documentSnapshot.getDouble("weight");
                    Double bmi = documentSnapshot.getDouble("bmi");

                    tvHeight.setText("Height : " +
                            (height != null ? height + " cm" : "-"));

                    tvWeight.setText("Weight : " +
                            (weight != null ? weight + " kg" : "-"));

                    tvBMI.setText("BMI : " +
                            (bmi != null ? bmi : "-"));
                })
                .addOnFailureListener(e -> {

                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(this,
                            "Failed to load profile",
                            Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    // ✅ Helper to avoid null text
    private String safeString(String value) {
        return value != null ? value : "-";
    }
}
