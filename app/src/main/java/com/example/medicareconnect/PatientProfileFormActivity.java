package com.example.medicareconnect;

import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class PatientProfileFormActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_profile_form);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        progressBar = findViewById(R.id.progressBar);

        Button btnSubmit = findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {

        if (auth.getCurrentUser() == null) return;

        String uid = auth.getCurrentUser().getUid();

        String name = ((EditText) findViewById(R.id.etName))
                .getText().toString().trim();
        String dob = ((EditText) findViewById(R.id.etDob))
                .getText().toString().trim();
        String gender = ((EditText) findViewById(R.id.etGender))
                .getText().toString().trim();
        String blood = ((EditText) findViewById(R.id.etBlood))
                .getText().toString().trim();
        String phone = ((EditText) findViewById(R.id.etPhone))
                .getText().toString().trim();
        String address = ((EditText) findViewById(R.id.etAddress))
                .getText().toString().trim();

        String heightStr = ((EditText) findViewById(R.id.etHeight))
                .getText().toString().trim();
        String weightStr = ((EditText) findViewById(R.id.etWeight))
                .getText().toString().trim();

        Double height = null;
        Double weight = null;

        try {
            height = Double.parseDouble(heightStr);
            weight = Double.parseDouble(weightStr);
        } catch (Exception ignored) {
        }

        if (name.isEmpty() || blood.isEmpty() || phone.isEmpty()
                || height == null || weight == null) {

            Toast.makeText(this,
                    "Fill all required fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // BMI calculation
        double bmi = weight / ((height / 100) * (height / 100));

        Map<String, Object> data = new HashMap<>();
        data.put("fullName", name);
        data.put("dob", dob);
        data.put("gender", gender);
        data.put("bloodGroup", blood);
        data.put("phone", phone);
        data.put("address", address);
        data.put("height", height);
        data.put("weight", weight);
        data.put("bmi", bmi);

        progressBar.setVisibility(View.VISIBLE);

        db.collection("patients").document(uid)
                .set(data)
                .addOnSuccessListener(unused -> {

                    // 🔁 Firestore → SQLite (ContentProvider sync)
                    ContentValues values = new ContentValues();
                    values.put("name", name);
                    values.put("bloodGroup", blood);
                    values.put("phone", phone);

                    getContentResolver().insert(
                            Uri.parse("content://com.example.medicareconnect.provider/patients"),
                            values
                    );

                    progressBar.setVisibility(View.GONE);

                    startActivity(new Intent(
                            this,
                            PatientProfileViewActivity.class));

                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this,
                            "Save failed",
                            Toast.LENGTH_SHORT).show();
                });
    }
}
