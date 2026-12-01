package com.example.medicareconnect;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DoctorDetailsFragment extends Fragment {

    RecyclerView recyclerView;
    DoctorDetailsAdapter adapter;
    List<Doctor> doctorList;

    FirebaseFirestore db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_doctor_details, container, false);

        recyclerView = view.findViewById(R.id.recyclerDoctorDetails);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        doctorList = new ArrayList<>();
        adapter = new DoctorDetailsAdapter(doctorList);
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
                        String email = doc.getString("email");
                        String phone = doc.getString("phone");
                        String specialization = doc.getString("specialization");
                        Long experience = doc.getLong("experience");

                        Doctor doctor = new Doctor(
                                name,
                                email,
                                phone,
                                specialization,
                                experience != null ? experience : 0,
                                0,
                                0
                        );

                        doctorList.add(doctor);
                    }

                    adapter.notifyDataSetChanged();
                });
    }
}