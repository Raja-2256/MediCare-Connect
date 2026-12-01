package com.example.medicareconnect;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

public class DynamicNotificationService extends Service {

    private FirebaseAuth auth = FirebaseAuth.getInstance();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private ListenerRegistration listener;
    private boolean isPatient = true;

    @Override
    public void onCreate() {
        super.onCreate();

        // 🔔 Create notification channel
        NotificationHelper.createNotificationChannel(this);

        // 🔥 Start foreground service (MANDATORY)
        startAsForeground();

        // 🔍 Detect role and start listening
        detectUserRoleAndListen();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (listener != null) {
            listener.remove();
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    // 🔥 Foreground notification
    private void startAsForeground() {

        Intent intent = new Intent(this, PatientDashboardActivity.class);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification = new NotificationCompat.Builder(
                this,
                NotificationHelper.CHANNEL_ID
        )
                .setContentTitle("MediCare Connect")
                .setContentText("Monitoring appointment updates...")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();

        startForeground(1001, notification);
    }

    // 🔹 Detect user role
    private void detectUserRoleAndListen() {

        if (auth.getCurrentUser() == null) return;

        String uid = auth.getCurrentUser().getUid();

        db.collection("patients").document(uid).get()
                .addOnSuccessListener(patientDoc -> {

                    if (patientDoc.exists()) {
                        isPatient = true;
                        startListening(uid);
                    } else {

                        db.collection("doctors").document(uid).get()
                                .addOnSuccessListener(doctorDoc -> {
                                    if (doctorDoc.exists()) {
                                        isPatient = false;
                                        startListening(uid);
                                    }
                                });
                    }
                });
    }

    // 🔹 Firestore snapshot listener
    private void startListening(String uid) {

        Query query;

        if (isPatient) {
            query = db.collection("appointments")
                    .whereEqualTo("patientId", uid);
        } else {
            query = db.collection("appointments")
                    .whereEqualTo("doctorId", uid);
        }

        listener = query.addSnapshotListener((snapshots, error) -> {

            if (error != null || snapshots == null) return;

            for (DocumentChange change : snapshots.getDocumentChanges()) {

                // 🔥 Only status updates
                if (change.getType() != DocumentChange.Type.MODIFIED) continue;

                String status = change.getDocument().getString("status");
                if (status == null) continue;

                if (isPatient && status.equals("CONFIRMED")) {

                    NotificationHelper.sendNotification(
                            this,
                            "Appointment Confirmed ✅",
                            "Doctor " +
                                    change.getDocument().getString("doctorName") +
                                    " accepted your request",
                            change.getDocument().getId().hashCode(),
                            true
                    );
                }

                if (!isPatient && status.equals("PENDING")) {

                    NotificationHelper.sendNotification(
                            this,
                            "New Appointment Request",
                            "Patient " +
                                    change.getDocument().getString("patientName") +
                                    " sent a request",
                            change.getDocument().getId().hashCode(),
                            false
                    );
                }
            }
        });
    }
}
