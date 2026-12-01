package com.example.medicareconnect.data;

import android.net.Uri;
import android.provider.BaseColumns;

public final class PatientContract {

    // 🔒 Prevent accidental instantiation
    private PatientContract() {}

    public static final String AUTHORITY =
            "com.example.medicareconnect.provider";

    public static final Uri BASE_CONTENT_URI =
            Uri.parse("content://" + AUTHORITY);

    public static final String PATH_PATIENTS = "patients";

    // 📌 Inner class for table structure
    public static final class PatientEntry implements BaseColumns {

        private PatientEntry() {}

        public static final String TABLE_NAME = "patients";

        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_BLOOD = "bloodGroup";
        public static final String COLUMN_PHONE = "phone";

        public static final Uri CONTENT_URI =
                BASE_CONTENT_URI.buildUpon()
                        .appendPath(PATH_PATIENTS)
                        .build();
    }
}
