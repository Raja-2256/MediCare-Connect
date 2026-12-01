package com.example.medicareconnect;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;

public class AppointmentDashboardActivity extends AppCompatActivity {

    Button btnBook, btnView, btnRate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment_dashboard);

        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        toolbar.setNavigationOnClickListener(v -> finish());

        btnBook = findViewById(R.id.btnBook);
        btnView = findViewById(R.id.btnView);
        btnRate = findViewById(R.id.btnRate);

        btnBook.setOnClickListener(v ->
                startActivity(new Intent(this, PatientAppointmentActivity.class)));

        btnView.setOnClickListener(v ->
                startActivity(new Intent(this, PatientViewAppointmentActivity.class)));

        btnRate.setOnClickListener(v ->
                startActivity(new Intent(this, DoctorRatingActivity.class)));
    }
}