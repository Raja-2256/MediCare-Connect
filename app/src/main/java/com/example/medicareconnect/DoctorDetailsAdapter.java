package com.example.medicareconnect;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.GeoPoint;

import java.util.List;

public class DoctorDetailsAdapter extends RecyclerView.Adapter<DoctorDetailsAdapter.ViewHolder> {

    private List<Doctor> doctorList;

    public DoctorDetailsAdapter(List<Doctor> doctorList) {
        this.doctorList = doctorList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_doctor, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Doctor doctor = doctorList.get(position);

        // Set Name
        holder.tvName.setText(doctor.getFullName() != null ? doctor.getFullName() : "-");

        // Set Specialization
        holder.tvSpecialty.setText(doctor.getSpecialization() != null ? doctor.getSpecialization() : "-");

        // Set Experience
        if (doctor.getExperience() >0) {
            holder.tvLocation.setText("Experience: " + doctor.getExperience() + " yrs");
        } else {
            holder.tvLocation.setText("Experience: -");
        }

        // Optional: Show phone or email
        if (doctor.getPhone() != null) {
            holder.tvPhone.setText("Phone: " + doctor.getPhone());
        } else {
            holder.tvPhone.setText("Phone: -");
        }

        if (doctor.getEmail() != null) {
            holder.tvEmail.setText("Email: " + doctor.getEmail());
        } else {
            holder.tvEmail.setText("Email: -");
        }
    }

    @Override
    public int getItemCount() {
        return doctorList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvSpecialty, tvLocation, tvPhone, tvEmail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvDoctorName);
            tvSpecialty = itemView.findViewById(R.id.tvSpecialty);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvEmail = itemView.findViewById(R.id.tvEmail);
        }
    }
}