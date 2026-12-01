package com.example.medicareconnect;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class DoctorPatientLocationActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FirebaseFirestore db;

    private ArrayList<String> patientNames = new ArrayList<>();
    private Map<String, String> patientLocationMap = new HashMap<>();

    private PatientLocationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_patient_location);

        recyclerView = findViewById(R.id.recyclerViewPatients);
        db = FirebaseFirestore.getInstance();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new PatientLocationAdapter(
                this,
                patientNames,
                patientLocationMap
        );

        recyclerView.setAdapter(adapter);

        loadPatients();
    }

    private void loadPatients() {

        db.collection("patients")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    patientNames.clear();
                    patientLocationMap.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {

                        String name = doc.getString("fullName");

                        if (name == null || name.trim().isEmpty()) {
                            name = "Patient - " + doc.getId();
                        }

                        Object locationObj = doc.get("location");
                        if (!(locationObj instanceof Map)) continue;

                        Map<String, Object> location =
                                (Map<String, Object>) locationObj;

                        Object latObj = location.get("latitude");
                        Object lngObj = location.get("longitude");

                        if (!(latObj instanceof Double) ||
                                !(lngObj instanceof Double)) continue;

                        Double lat = (Double) latObj;
                        Double lng = (Double) lngObj;

                        String mapLink =
                                "https://www.google.com/maps?q="
                                        + lat + "," + lng;

                        patientNames.add(name);
                        patientLocationMap.put(name, mapLink);
                    }

                    if (patientNames.isEmpty()) {
                        Toast.makeText(this,
                                "No patient locations found",
                                Toast.LENGTH_SHORT).show();
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to load patients",
                                Toast.LENGTH_SHORT).show());
    }
}