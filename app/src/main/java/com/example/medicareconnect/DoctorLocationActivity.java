package com.example.medicareconnect;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DoctorLocationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_location);

        Button btnStartLocation = findViewById(R.id.btnStartLocation);
        Button btnViewPatientMap = findViewById(R.id.btnViewPatientMap);

        btnStartLocation.setOnClickListener(v -> {
            LocationHelper locationHelper = new LocationHelper(this, "doctor");
            locationHelper.startLocationUpdates();
            Toast.makeText(this, "Doctor location tracking started", Toast.LENGTH_SHORT).show();
        });

        btnViewPatientMap.setOnClickListener(v ->
                startActivity(new Intent(this, DoctorPatientLocationActivity.class)));
    }
}