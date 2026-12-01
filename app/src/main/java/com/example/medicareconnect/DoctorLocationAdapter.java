package com.example.medicareconnect;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DoctorLocationAdapter
        extends RecyclerView.Adapter<DoctorLocationAdapter.ViewHolder> {

    List<Doctor> doctorList;
    Context context;

    public DoctorLocationAdapter(List<Doctor> doctorList, Context context) {
        this.doctorList = doctorList;
        this.context = context;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_doctor_location, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        Doctor doctor = doctorList.get(position);

        holder.tvName.setText(doctor.getFullName());

        holder.imgMap.setOnClickListener(v -> {

            double lat = doctor.getLatitude();
            double lng = doctor.getLongitude();

            Uri uri = Uri.parse("geo:" + lat + "," + lng +
                    "?q=" + lat + "," + lng);

            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.setPackage("com.google.android.apps.maps");

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return doctorList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName;
        ImageView imgMap;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvDoctorName);
            imgMap = itemView.findViewById(R.id.imgMap);
        }
    }
}