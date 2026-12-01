package com.example.medicareconnect;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DoctorRatingActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ListView lvDoctors;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_rating);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        lvDoctors = findViewById(R.id.lvDoctors);

        // Back button
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            startActivity(new Intent(
                    DoctorRatingActivity.this,
                    PatientDashboardActivity.class
            ));
            finish();
        });

        // Fetch doctors
        db.collection("doctors").get()
                .addOnSuccessListener(docs -> {

                    if (docs.isEmpty()) {
                        Toast.makeText(this,
                                "No doctors found",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    List<Map<String, String>> doctorList = new ArrayList<>();

                    for (QueryDocumentSnapshot doc : docs) {
                        Map<String, String> map = new HashMap<>();
                        map.put("id", doc.getId());
                        map.put("name",
                                doc.getString("name") != null ?
                                        doc.getString("name") : "Doctor");
                        map.put("email",
                                doc.getString("email") != null ?
                                        doc.getString("email") : "No email");
                        doctorList.add(map);
                    }

                    BaseAdapter adapter = new BaseAdapter() {
                        @Override
                        public int getCount() {
                            return doctorList.size();
                        }

                        @Override
                        public Object getItem(int position) {
                            return doctorList.get(position);
                        }

                        @Override
                        public long getItemId(int position) {
                            return position;
                        }

                        @Override
                        public View getView(int position, View convertView, ViewGroup parent) {

                            View view = convertView;
                            if (view == null) {
                                view = LayoutInflater.from(DoctorRatingActivity.this)
                                        .inflate(R.layout.item_doctor_rating,
                                                parent, false);
                            }

                            TextView tvDoctorName =
                                    view.findViewById(R.id.tvDoctorName);
                            TextView tvDoctorEmail =
                                    view.findViewById(R.id.tvDoctorEmail);
                            Button btnRate =
                                    view.findViewById(R.id.btnRateDoctor);

                            Map<String, String> doctor =
                                    doctorList.get(position);

                            tvDoctorName.setText(doctor.get("name"));
                            tvDoctorEmail.setText(doctor.get("email"));

                            btnRate.setOnClickListener(v ->
                                    showRatingDialog(
                                            doctor.get("id"),
                                            doctor.get("name")
                                    )
                            );

                            return view;
                        }
                    };

                    lvDoctors.setAdapter(adapter);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to fetch doctors",
                                Toast.LENGTH_SHORT).show()
                );
    }

    // ⭐ 5 STAR RATING DIALOG (UPDATED)
    private void showRatingDialog(String doctorId, String doctorName) {

        android.app.AlertDialog.Builder dialog =
                new android.app.AlertDialog.Builder(this);

        dialog.setTitle("Rate " + doctorName);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(60, 40, 60, 20);

        RatingBar ratingBar = new RatingBar(this);
        ratingBar.setNumStars(5);
        ratingBar.setStepSize(1f);
        ratingBar.setRating(0f);

        // Make stars bigger
        ratingBar.setScaleX(1.5f);
        ratingBar.setScaleY(1.5f);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        params.gravity = Gravity.CENTER;
        ratingBar.setLayoutParams(params);

        layout.addView(ratingBar);
        dialog.setView(layout);

        dialog.setPositiveButton("SUBMIT", (d, which) -> {

            float ratingValue = ratingBar.getRating();

            if (auth.getCurrentUser() == null) return;

            String patientId = auth.getCurrentUser().getUid();

            Map<String, Object> ratingMap = new HashMap<>();
            ratingMap.put("rating", ratingValue);

            db.collection("doctors")
                    .document(doctorId)
                    .collection("ratings")
                    .document(patientId)
                    .set(ratingMap)
                    .addOnSuccessListener(unused ->
                            Toast.makeText(this,
                                    "Rating submitted",
                                    Toast.LENGTH_SHORT).show()
                    )
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Failed to submit rating",
                                    Toast.LENGTH_SHORT).show()
                    );
        });

        dialog.setNegativeButton("CANCEL", null);

        dialog.show();
    }
}
