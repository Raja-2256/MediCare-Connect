package com.example.medicareconnect;

import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class PatientViewAppointmentActivity extends AppCompatActivity {

    private TextView tvAppointments;
    private ImageView imgPrescription;
    private Button btnExit;
    private Button btnDownload;

    private String base64Prescription = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_view_appointments);

        tvAppointments = findViewById(R.id.tvAppointments);
        imgPrescription = findViewById(R.id.imgPrescription);
        btnExit = findViewById(R.id.btnExit);
        btnDownload = findViewById(R.id.btnDownload);

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("appointments")
                .whereEqualTo("patientId", uid)
                .whereEqualTo("status", "CONFIRMED")
                .get()
                .addOnSuccessListener(query -> {

                    if (query.isEmpty()) {
                        tvAppointments.setText("No confirmed appointments");
                        btnDownload.setEnabled(false);
                        return;
                    }

                    QueryDocumentSnapshot d =
                            (QueryDocumentSnapshot) query.getDocuments().get(0);

                    String doctorName = d.getString("doctorName");
                    String date = d.getString("date");
                    String time = d.getString("time");

                    base64Prescription = d.getString("prescriptionBase64");

                    tvAppointments.setText(
                            "Doctor : " + doctorName +
                                    "\nDate : " + date +
                                    "\nTime : " + time
                    );

                    if (base64Prescription != null) {

                        // Show small preview
                        byte[] decodedBytes =
                                Base64.decode(base64Prescription, Base64.DEFAULT);

                        Bitmap bitmap = BitmapFactory.decodeByteArray(
                                decodedBytes, 0, decodedBytes.length);

                        imgPrescription.setImageBitmap(bitmap);

                        // VIEW FULL IMAGE WHEN CLICK
                        btnDownload.setOnClickListener(v -> showFullImageDialog(bitmap));

                    } else {
                        btnDownload.setEnabled(false);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to load appointments",
                                Toast.LENGTH_LONG).show());

        btnExit.setOnClickListener(v -> finish());
    }

    // 🔥 FULL SCREEN IMAGE DIALOG WITH CLOSE BUTTON
    private void showFullImageDialog(Bitmap bitmap) {

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_prescription);

        ImageView fullImage = dialog.findViewById(R.id.fullImage);
        Button btnClose = dialog.findViewById(R.id.btnClose);

        fullImage.setImageBitmap(bitmap);

        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
}