package com.example.medicareconnect;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.media.MediaRecorder;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;

public class PatientAppointmentActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private NetworkChangeReceiver networkReceiver;

    private MediaRecorder recorder;
    private String audioFilePath = "";
    private static final int RECORD_PERMISSION_CODE = 5001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_appointment);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        EditText etProblem = findViewById(R.id.etProblem);
        Button btnRequest = findViewById(R.id.btnRequest);
        Button btnExit = findViewById(R.id.btnExit);
        Button btnStartRecord = findViewById(R.id.btnStartRecord);
        Button btnStopRecord = findViewById(R.id.btnStopRecord);

        btnStartRecord.setOnClickListener(v -> requestRecordPermission());
        btnStopRecord.setOnClickListener(v -> stopRecording());

        btnRequest.setOnClickListener(v -> {

            if (!isNetworkAvailable()) {
                startActivity(new Intent(this, NoInternetActivity.class));
                return;
            }

            String problem = etProblem.getText().toString().trim();

            if (auth.getCurrentUser() == null) {
                Toast.makeText(this, "Login required", Toast.LENGTH_SHORT).show();
                return;
            }

            if (problem.isEmpty()) {
                Toast.makeText(this, "Enter problem", Toast.LENGTH_SHORT).show();
                return;
            }

            if (audioFilePath.isEmpty()) {
                Toast.makeText(this, "Please record voice", Toast.LENGTH_SHORT).show();
                return;
            }

            convertVoiceAndSave(problem);
        });

        btnExit.setOnClickListener(v -> finish());
    }

    // 🎤 Permission
    private void requestRecordPermission() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    RECORD_PERMISSION_CODE);

        } else {
            startRecording();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == RECORD_PERMISSION_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            startRecording();
        }
    }

    // 🎤 Start Recording
    private void startRecording() {
        try {
            audioFilePath = getExternalCacheDir().getAbsolutePath()
                    + "/voice_" + System.currentTimeMillis() + ".m4a";

            recorder = new MediaRecorder();
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);

            // 🔥 Reduced quality for <1MB
            recorder.setAudioEncodingBitRate(48000);
            recorder.setAudioSamplingRate(16000);

            recorder.setOutputFile(audioFilePath);

            recorder.prepare();
            recorder.start();

            Toast.makeText(this, "Recording started", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Recording failed", Toast.LENGTH_SHORT).show();
        }
    }

    // 🎤 Stop Recording
    private void stopRecording() {
        try {
            if (recorder != null) {
                recorder.stop();
                recorder.release();
                recorder = null;
                Toast.makeText(this, "Recording saved", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Stop failed", Toast.LENGTH_SHORT).show();
        }
    }

    // 🔥 Convert to Base64 & Save in Firestore
    private void convertVoiceAndSave(String problem) {

        try {
            File file = new File(audioFilePath);

            FileInputStream fis = new FileInputStream(file);
            byte[] bytes = new byte[(int) file.length()];
            fis.read(bytes);
            fis.close();

            // 🚨 Firestore 1MB limit check
            if (bytes.length > 1024 * 1024) {
                Toast.makeText(this,
                        "Voice too large (Max 1MB). Record shorter audio.",
                        Toast.LENGTH_LONG).show();
                return;
            }

            String base64Voice =
                    Base64.encodeToString(bytes, Base64.NO_WRAP);

            saveAppointment(problem, base64Voice);

        } catch (Exception e) {
            Toast.makeText(this,
                    "Voice conversion failed",
                    Toast.LENGTH_LONG).show();
        }
    }

    // 🔥 Save Firestore Data
    private void saveAppointment(String problem, String voiceBase64) {

        String uid = auth.getCurrentUser().getUid();

        Map<String, Object> appointmentData = new HashMap<>();
        appointmentData.put("patientId", uid);
        appointmentData.put("patientName",
                auth.getCurrentUser().getEmail() != null
                        ? auth.getCurrentUser().getEmail()
                        : "Patient");
        appointmentData.put("problem", problem);
        appointmentData.put("voiceBase64", voiceBase64); // 🔥 Stored in Firestore
        appointmentData.put("status", "PENDING");
        appointmentData.put("doctorId", "");
        appointmentData.put("doctorName", "");
        appointmentData.put("date", "");
        appointmentData.put("time", "");
        appointmentData.put("createdAt", System.currentTimeMillis());

        db.collection("appointments")
                .add(appointmentData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this,
                            "Appointment request sent",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    // 🌐 Network check
    private boolean isNetworkAvailable() {
        ConnectivityManager cm =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm == null) return false;

        Network network = cm.getActiveNetwork();
        if (network == null) return false;

        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
        if (capabilities == null) return false;

        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    @Override
    protected void onStart() {
        super.onStart();
        networkReceiver = new NetworkChangeReceiver();
        registerReceiver(
                networkReceiver,
                new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        );
    }

    @Override
    protected void onStop() {
        super.onStop();
        try {
            unregisterReceiver(networkReceiver);
        } catch (Exception ignored) {}
    }
}