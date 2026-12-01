package com.example.medicareconnect;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        Spinner spinnerRole = findViewById(R.id.spinnerRole);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvLoginLink = findViewById(R.id.tvLoginLink);

        RadioGroup radioGroupGender = findViewById(R.id.radioGroupGender);
        LinearLayout layoutFeatures = findViewById(R.id.layoutFeatures);
        CheckBox check1 = findViewById(R.id.checkOption1);
        CheckBox check2 = findViewById(R.id.checkOption2);

        // 🔥 CHANGED: ListView → LinearLayout
        LinearLayout listContainer = findViewById(R.id.listContainer);

        // 🔹 Dynamic Titles
        TextView tvCheckTitle = new TextView(this);
        tvCheckTitle.setTextSize(16);
        tvCheckTitle.setPadding(0,10,0,5);

        TextView tvListTitle = new TextView(this);
        tvListTitle.setTextSize(16);
        tvListTitle.setPadding(0,15,0,5);

        layoutFeatures.addView(tvCheckTitle,0);
        layoutFeatures.addView(tvListTitle,3);

        // Spinner setup
        String[] roles = {"Patient", "Doctor", "Admin"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                roles
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);

        // Role based UI
        spinnerRole.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String role = spinnerRole.getSelectedItem().toString();

                // 🔥 IMPORTANT: clear old items
                listContainer.removeAllViews();

                if (role.equals("Patient")) {

                    layoutFeatures.setVisibility(View.VISIBLE);

                    tvCheckTitle.setText("Medical Conditions");
                    check1.setText("Diabetes");
                    check2.setText("Blood Pressure");

                    tvListTitle.setText("Preferred Visit Time");

                    String[] patientSlots = {
                            "Morning (8AM - 12PM)",
                            "Afternoon (12PM - 4PM)",
                            "Evening (4PM - 8PM)",
                            "Weekend Only"
                    };

                    for (String item : patientSlots) {
                        CheckBox cb = new CheckBox(RegisterActivity.this);
                        cb.setText(item);
                        listContainer.addView(cb);
                    }

                } else if (role.equals("Doctor")) {

                    layoutFeatures.setVisibility(View.VISIBLE);

                    tvCheckTitle.setText("Professional Availability");
                    check1.setText("Available for Emergency");
                    check2.setText("Online Consultation Available");

                    tvListTitle.setText("Completed Courses / Qualifications");

                    String[] doctorCourses = {
                            "MBBS",
                            "MD (General Medicine)",
                            "MS (General Surgery)",
                            "DM (Cardiology)",
                            "MCh (Neurosurgery)",
                            "Diploma in Pediatrics",
                            "Fellowship in ICU Care"
                    };

                    for (String item : doctorCourses) {
                        CheckBox cb = new CheckBox(RegisterActivity.this);
                        cb.setText(item);
                        listContainer.addView(cb);
                    }

                } else {
                    layoutFeatures.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnRegister.setOnClickListener(v -> {

            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String roleSelected = spinnerRole.getSelectedItem().toString().toLowerCase();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            final String gender;
            int selectedGenderId = radioGroupGender.getCheckedRadioButtonId();
            if (selectedGenderId != -1) {
                RadioButton selectedRadio = findViewById(selectedGenderId);
                gender = selectedRadio.getText().toString();
            } else {
                gender = "";
            }

            String tempCheck = "";
            if (check1.isChecked()) tempCheck += check1.getText().toString() + ", ";
            if (check2.isChecked()) tempCheck += check2.getText().toString() + ", ";
            final String checkValues = tempCheck;

            // 🔥 UPDATED: get from dynamic checkboxes
            String tempList = "";
            for (int i = 0; i < listContainer.getChildCount(); i++) {
                CheckBox cb = (CheckBox) listContainer.getChildAt(i);
                if (cb.isChecked()) {
                    tempList += cb.getText().toString() + ", ";
                }
            }
            final String selectedListItems = tempList;

            auth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> {

                        String uid = auth.getCurrentUser().getUid();

                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("email", email);
                        userMap.put("role", roleSelected);
                        userMap.put("gender", gender);
                        userMap.put("checkOptions", checkValues);
                        userMap.put("listSelections", selectedListItems);
                        userMap.put("createdAt", System.currentTimeMillis());

                        db.collection("users")
                                .document(uid)
                                .set(userMap)
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(
                                            this,
                                            "Registered as " + roleSelected,
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    startActivity(new Intent(this, LoginActivity.class));
                                    finish();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(
                                                this,
                                                "Firestore error: " + e.getMessage(),
                                                Toast.LENGTH_LONG
                                        ).show()
                                );
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(
                                    this,
                                    e.getMessage() != null ? e.getMessage() : "Registration failed",
                                    Toast.LENGTH_LONG
                            ).show()
                    );
        });

        tvLoginLink.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}