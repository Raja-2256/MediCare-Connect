package com.example.medicareconnect;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class HospitalInfoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hospital_info);

        // ---------------------- TOOLBAR SETUP ----------------------
        Toolbar toolbar = findViewById(R.id.toolBarHospital); // Make sure this matches your XML ID
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Hospital Info"); // Toolbar title
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Show back button
        }

        // ---------------------- IMAGE CLICK LISTENERS ----------------------
        findViewById(R.id.imgEntrance).setOnClickListener(v ->
                Toast.makeText(this, "Entrance", Toast.LENGTH_SHORT).show());

        findViewById(R.id.imgICU).setOnClickListener(v ->
                Toast.makeText(this, "ICU", Toast.LENGTH_SHORT).show());

        findViewById(R.id.imgWard).setOnClickListener(v ->
                Toast.makeText(this, "Ward", Toast.LENGTH_SHORT).show());

        findViewById(R.id.imgPharmacy).setOnClickListener(v ->
                Toast.makeText(this, "Pharmacy", Toast.LENGTH_SHORT).show());

        findViewById(R.id.imgLab).setOnClickListener(v ->
                Toast.makeText(this, "Lab", Toast.LENGTH_SHORT).show());

        findViewById(R.id.imgCafeteria).setOnClickListener(v ->
                Toast.makeText(this, "Cafeteria", Toast.LENGTH_SHORT).show());
    }

    // ---------------------- HANDLE TOOLBAR BACK BUTTON ----------------------
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Close activity and go back
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}