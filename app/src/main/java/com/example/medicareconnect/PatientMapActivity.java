package com.example.medicareconnect;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.google.firebase.firestore.*;

public class PatientMapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_map);

        db = FirebaseFirestore.getInstance();

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        loadPatientLocations();
    }

    private void loadPatientLocations() {

        db.collection("patients")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {

                        // 🔥 get location map
                        java.util.Map<String, Object> loc =
                                (java.util.Map<String, Object>) doc.get("location");

                        if (loc != null) {

                            Double lat = (Double) loc.get("latitude");
                            Double lng = (Double) loc.get("longitude");
                            String name = doc.getString("name");

                            if (lat != null && lng != null) {

                                LatLng location = new LatLng(lat, lng);

                                mMap.addMarker(new MarkerOptions()
                                        .position(location)
                                        .title(name != null ? name : "Patient"));

                                mMap.moveCamera(
                                        CameraUpdateFactory.newLatLngZoom(location, 12)
                                );
                            }
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to load patient locations",
                                Toast.LENGTH_SHORT).show());
    }
}