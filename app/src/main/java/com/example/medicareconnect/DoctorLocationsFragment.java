package com.example.medicareconnect;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DoctorLocationsFragment extends Fragment {

    RecyclerView recyclerView;
    DoctorLocationAdapter adapter;
    List<Doctor> doctorList;

    FirebaseFirestore db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_doctor_locations, container, false);

        recyclerView = view.findViewById(R.id.recyclerDoctorLocations);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        doctorList = new ArrayList<>();
        adapter = new DoctorLocationAdapter(doctorList, getContext());
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        loadDoctors();

        return view;
    }

    private void loadDoctors() {

        db.collection("doctors")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    doctorList.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {

                        String name = doc.getString("fullName");

                        Map<String, Object> location =
                                (Map<String, Object>) doc.get("location");

                        double lat = 0;
                        double lng = 0;

                        if (location != null) {
                            lat = (double) location.get("latitude");
                            lng = (double) location.get("longitude");
                        }

                        Doctor doctor = new Doctor(
                                name,
                                null,
                                null,
                                null,
                                0,
                                lat,
                                lng
                        );

                        doctorList.add(doctor);
                    }

                    adapter.notifyDataSetChanged();
                });
    }
}