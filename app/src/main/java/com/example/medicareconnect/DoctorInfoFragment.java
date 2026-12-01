package com.example.medicareconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class DoctorInfoFragment extends Fragment {

    private Button btnDoctorDetails, btnDoctorLocations;

    public DoctorInfoFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_doctor_info, container, false);

        btnDoctorDetails = view.findViewById(R.id.btnDoctorDetails);
        btnDoctorLocations = view.findViewById(R.id.btnDoctorLocations);

        // ✅ Open Doctor Details Fragment
        btnDoctorDetails.setOnClickListener(v -> {
            if (getActivity() instanceof DoctorInformationActivity) {
                ((DoctorInformationActivity) requireActivity())
                        .openFragment(new DoctorDetailsFragment());
            }
        });

        // ✅ Open Doctor Locations Fragment
        btnDoctorLocations.setOnClickListener(v -> {
            if (getActivity() instanceof DoctorInformationActivity) {
                ((DoctorInformationActivity) requireActivity())
                        .openFragment(new DoctorLocationsFragment());
            }
        });

        return view;
    }
}