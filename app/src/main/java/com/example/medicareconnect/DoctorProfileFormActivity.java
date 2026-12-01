package com.example.medicareconnect;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class DoctorProfileFormActivity extends AppCompatActivity {

    private FirebaseAuth auth = FirebaseAuth.getInstance();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_profile_form);

        progressBar = findViewById(R.id.progressBar);

        Button btnSubmit = findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfile();
            }
        });
    }

    private void saveProfile() {

        if (auth.getCurrentUser() == null) {
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        String name = ((EditText) findViewById(R.id.etName))
                .getText().toString().trim();

        String email = ((EditText) findViewById(R.id.etEmail))
                .getText().toString().trim();

        String phone = ((EditText) findViewById(R.id.etPhone))
                .getText().toString().trim();

        String specialization = ((EditText) findViewById(R.id.etSpecialization))
                .getText().toString().trim();

        String experienceStr = ((EditText) findViewById(R.id.etExperience))
                .getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()
                || specialization.isEmpty() || experienceStr.isEmpty()) {

            Toast.makeText(this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Integer experience = null;
        try {
            experience = Integer.parseInt(experienceStr);
        } catch (NumberFormatException e) {
            // ignore
        }

        if (experience == null || experience < 0) {
            Toast.makeText(this,
                    "Invalid experience",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("fullName", name);
        data.put("email", email);
        data.put("phone", phone);
        data.put("specialization", specialization);
        data.put("experience", experience);

        progressBar.setVisibility(View.VISIBLE);

        db.collection("doctors")
                .document(uid)
                .set(data)
                .addOnSuccessListener(unused -> {
                    progressBar.setVisibility(View.GONE);

                    Intent intent = new Intent(
                            DoctorProfileFormActivity.this,
                            DoctorProfileViewActivity.class
                    );
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_NEW_TASK);

                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(
                            DoctorProfileFormActivity.this,
                            "Failed to save profile",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }
}
