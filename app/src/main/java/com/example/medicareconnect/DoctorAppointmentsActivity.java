package com.example.medicareconnect;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import com.google.android.material.appbar.MaterialToolbar;

public class DoctorAppointmentsActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private LinearLayout container;
    private ListenerRegistration listener;

    private static final int CAMERA_REQUEST = 101;
    private static final int CAMERA_PERMISSION_CODE = 200;

    private String currentDocId = null;
    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_appointments);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        container = findViewById(R.id.container);
        Button btnExit = findViewById(R.id.btnExit);

        // ✅ Toolbar Setup (Moved Outside Loop)
        MaterialToolbar toolbar = findViewById(R.id.topBar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        String doctorId = auth.getCurrentUser() != null ?
                auth.getCurrentUser().getUid() : null;

        if (doctorId == null) {
            Toast.makeText(this, "Doctor not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String finalDoctorId = doctorId;
        listener = db.collection("appointments")
                .addSnapshotListener((snapshots, error) -> {

                    if (error != null) {
                        Toast.makeText(this,
                                "Error: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (snapshots == null) return;

                    Toast.makeText(this,
                            "Docs count: " + snapshots.size(),
                            Toast.LENGTH_LONG).show();
                });

        listener = db.collection("appointments")
                .whereEqualTo("status", "PENDING")
                .addSnapshotListener((QuerySnapshot snapshots, FirebaseFirestoreException error) -> {

                    if (error != null) {
                        Toast.makeText(this,
                                "Listener Error: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (snapshots == null || isFinishing()) return;

                    container.removeAllViews();

                    for (DocumentSnapshot doc : snapshots.getDocuments()) {

                        View view = LayoutInflater.from(this)
                                .inflate(R.layout.item_request, container, false);

                        TextView tvInfo = view.findViewById(R.id.tvInfo);
                        EditText etDate = view.findViewById(R.id.etDate);
                        EditText etTime = view.findViewById(R.id.etTime);
                        Button btnConfirm = view.findViewById(R.id.btnConfirm);
                        Button btnPrescription = view.findViewById(R.id.btnPrescription);
                        Button btnPlayVoice = view.findViewById(R.id.btnPlayVoice);

                        String patientName = doc.getString("patientName");
                        String problem = doc.getString("problem");
                        String voiceBase64 = doc.getString("voiceBase64");

                        if (patientName == null) patientName = "Unknown";
                        if (problem == null) problem = "-";

                        tvInfo.setText("Patient: " + patientName +
                                "\nProblem: " + problem);

                        /* ---------- VOICE PLAY ---------- */
                        if (voiceBase64 != null && !voiceBase64.isEmpty()) {
                            btnPlayVoice.setVisibility(View.VISIBLE);
                            btnPlayVoice.setOnClickListener(v ->
                                    playVoice(voiceBase64));

                        } else {
                            btnPlayVoice.setVisibility(View.GONE);
                        }

                        /* ---------- DATE PICKER ---------- */
                        etDate.setFocusable(false);
                        etDate.setOnClickListener(v -> {

                            Calendar calendar = Calendar.getInstance();

                            DatePickerDialog datePickerDialog =
                                    new DatePickerDialog(this,
                                            (view1, year, month, day) -> {
                                                String selected =
                                                        day + "/" + (month + 1) + "/" + year;
                                                etDate.setText(selected);
                                            },
                                            calendar.get(Calendar.YEAR),
                                            calendar.get(Calendar.MONTH),
                                            calendar.get(Calendar.DAY_OF_MONTH));

                            datePickerDialog.getDatePicker()
                                    .setMinDate(System.currentTimeMillis());

                            datePickerDialog.show();
                        });

                        /* ---------- TIME PICKER ---------- */
                        etTime.setFocusable(false);
                        etTime.setOnClickListener(v -> {

                            Calendar calendar = Calendar.getInstance();

                            TimePickerDialog timePickerDialog =
                                    new TimePickerDialog(this,
                                            (view12, hour, minute) -> {

                                                String time =
                                                        String.format("%02d:%02d", hour, minute);

                                                etTime.setText(time);
                                            },
                                            calendar.get(Calendar.HOUR_OF_DAY),
                                            calendar.get(Calendar.MINUTE),
                                            true);

                            timePickerDialog.show();
                        });

                        /* ---------- CONFIRM ---------- */
                        btnConfirm.setOnClickListener(v -> {

                            String date = etDate.getText().toString().trim();
                            String time = etTime.getText().toString().trim();

                            if (date.isEmpty() || time.isEmpty()) {
                                Toast.makeText(this,
                                        "Select date & time",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            Map<String, Object> update = new HashMap<>();
                            update.put("status", "CONFIRMED");
                            update.put("doctorId", finalDoctorId);
                            update.put("doctorName", auth.getCurrentUser().getEmail());
                            update.put("date", date);
                            update.put("time", time);
                            update.put("confirmedAt", System.currentTimeMillis());

                            db.collection("appointments")
                                    .document(doc.getId())
                                    .update(update)
                                    .addOnSuccessListener(aVoid ->
                                            Toast.makeText(this,
                                                    "Appointment Confirmed",
                                                    Toast.LENGTH_SHORT).show())
                                    .addOnFailureListener(e ->
                                            Toast.makeText(this,
                                                    "Confirm Failed: " + e.getMessage(),
                                                    Toast.LENGTH_LONG).show());
                        });

                        /* ---------- CAMERA ---------- */
                        btnPrescription.setOnClickListener(v -> {

                            currentDocId = doc.getId();

                            if (ContextCompat.checkSelfPermission(this,
                                    Manifest.permission.CAMERA)
                                    != PackageManager.PERMISSION_GRANTED) {

                                ActivityCompat.requestPermissions(this,
                                        new String[]{Manifest.permission.CAMERA},
                                        CAMERA_PERMISSION_CODE);
                                return;
                            }

                            Intent cameraIntent =
                                    new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

                            startActivityForResult(cameraIntent, CAMERA_REQUEST);
                        });

                        container.addView(view);
                    }
                });

        btnExit.setOnClickListener(v -> finish());
    }

    /* ---------- PLAY VOICE (BASE64) ---------- */
    private void playVoice(String base64Voice) {
        try {

            if (mediaPlayer != null) {
                mediaPlayer.release();
                mediaPlayer = null;
            }

            byte[] audioBytes = Base64.decode(base64Voice, Base64.NO_WRAP);

            File tempFile = File.createTempFile("voice", ".m4a", getCacheDir());

            FileOutputStream fos = new FileOutputStream(tempFile);
            fos.write(audioBytes);
            fos.flush();
            fos.close();

            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioStreamType(
                    android.media.AudioManager.STREAM_MUSIC);

            mediaPlayer.setDataSource(tempFile.getAbsolutePath());

            mediaPlayer.setOnPreparedListener(mp -> mp.start());

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Toast.makeText(this,
                        "Playback error",
                        Toast.LENGTH_LONG).show();
                return true;
            });

            mediaPlayer.prepareAsync();

        } catch (Exception e) {
            Toast.makeText(this,
                    "Voice play failed: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }


    /* ---------- CAMERA RESULT (UNCHANGED) ---------- */
    @Override
    protected void onActivityResult(int requestCode,
                                    int resultCode,
                                    @Nullable Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CAMERA_REQUEST &&
                resultCode == Activity.RESULT_OK &&
                data != null &&
                currentDocId != null) {

            Bundle extras = data.getExtras();
            if (extras == null) return;

            Bitmap photo = (Bitmap) extras.get("data");
            if (photo == null) return;

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            int quality = 100;

            photo.compress(Bitmap.CompressFormat.JPEG, quality, baos);

            while (baos.toByteArray().length > 1024 * 1024 && quality > 10) {
                baos.reset();
                quality -= 10;
                photo.compress(Bitmap.CompressFormat.JPEG, quality, baos);
            }

            byte[] compressedBytes = baos.toByteArray();

            if (compressedBytes.length > 1024 * 1024) {
                Toast.makeText(this,
                        "Image too large",
                        Toast.LENGTH_LONG).show();
                return;
            }

            String base64Image = Base64.encodeToString(
                    compressedBytes,
                    Base64.DEFAULT
            );

            Map<String, Object> map = new HashMap<>();
            map.put("prescriptionBase64", base64Image);

            db.collection("appointments")
                    .document(currentDocId)
                    .update(map)
                    .addOnSuccessListener(aVoid ->
                            Toast.makeText(this,
                                    "Prescription Uploaded",
                                    Toast.LENGTH_LONG).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Upload Failed: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show());
        }
    }

    @Override
    protected void onDestroy() {
        if (listener != null) listener.remove();
        if (mediaPlayer != null) mediaPlayer.release();
        super.onDestroy();
    }
}