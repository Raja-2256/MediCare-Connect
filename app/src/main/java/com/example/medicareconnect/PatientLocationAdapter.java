package com.example.medicareconnect;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Map;

public class PatientLocationAdapter
        extends RecyclerView.Adapter<PatientLocationAdapter.ViewHolder> {

    private Context context;
    private List<String> patientNames;
    private Map<String, String> locationMap;

    public PatientLocationAdapter(Context context,
                                  List<String> patientNames,
                                  Map<String, String> locationMap) {
        this.context = context;
        this.patientNames = patientNames;
        this.locationMap = locationMap;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                         int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_patient_location,
                        parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder,
                                 int position) {

        String name = patientNames.get(position);
        holder.tvName.setText(name);

        holder.itemView.setOnClickListener(v -> {

            String mapLink = locationMap.get(name);

            if (mapLink != null) {
                Intent intent =
                        new Intent(Intent.ACTION_VIEW,
                                Uri.parse(mapLink));
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return patientNames.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvPatientName);
        }
    }
}