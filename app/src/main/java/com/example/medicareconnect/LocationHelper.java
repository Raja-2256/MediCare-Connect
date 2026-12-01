package com.example.medicareconnect;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import android.Manifest;
import android.content.pm.PackageManager;

import com.google.android.gms.location.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class LocationHelper {

    private final Context context;
    private final FusedLocationProviderClient fusedLocationClient;
    private final FirebaseFirestore db;
    private final String uid;
    private final String role;
    private LocationCallback locationCallback;

    public LocationHelper(Context context, String role) {
        this.context = context;
        this.role = role.toLowerCase();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);
        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getUid() : null;
    }

    @SuppressLint("MissingPermission")
    public void startLocationUpdates() {
        if (uid == null) {
            Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ActivityCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            Toast.makeText(context,
                    "Location permission not granted",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        LocationRequest request = LocationRequest.create();
        request.setInterval(10000);
        request.setFastestInterval(5000);
        request.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult == null) return;

                Location location = locationResult.getLastLocation();
                if (location != null) {

                    Map<String, Object> locMap = new HashMap<>();
                    locMap.put("latitude", location.getLatitude());
                    locMap.put("longitude", location.getLongitude());
                    locMap.put("timestamp", System.currentTimeMillis());

                    Map<String, Object> updateMap = new HashMap<>();
                    updateMap.put("location", locMap);

                    // ✅ FIX: use set with merge
                    db.collection(role + "s") // doctors / patients / admins
                            .document(uid)
                            .set(updateMap, SetOptions.merge())
                            .addOnFailureListener(e ->
                                    Toast.makeText(context,
                                            "Failed to update location: " + e.getMessage(),
                                            Toast.LENGTH_SHORT).show());
                }
            }
        };

        fusedLocationClient.requestLocationUpdates(request, locationCallback, null);
    }

    public void stopLocationUpdates() {
        if (locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }
}