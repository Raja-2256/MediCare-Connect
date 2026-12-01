package com.example.medicareconnect.provider;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.medicareconnect.data.PatientContract;
import com.example.medicareconnect.data.PatientDbHelper;

public class PatientContentProvider extends ContentProvider {

    public static final String AUTHORITY =
            "com.example.medicareconnect.provider";

    public static final Uri CONTENT_URI =
            Uri.parse("content://" + AUTHORITY + "/" +
                    PatientContract.PatientEntry.TABLE_NAME);

    private PatientDbHelper dbHelper;

    @Override
    public boolean onCreate() {
        Context context = getContext();
        if (context != null) {
            dbHelper = new PatientDbHelper(context);
            return true;
        }
        return false;
    }

    // 🔹 INSERT
    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {

        if (values == null) return null;

        long id = dbHelper.getWritableDatabase().insert(
                PatientContract.PatientEntry.TABLE_NAME,
                null,
                values
        );

        if (id > 0) {
            return Uri.withAppendedPath(CONTENT_URI, String.valueOf(id));
        }

        return null;
    }

    // 🔹 QUERY
    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri,
                        @Nullable String[] projection,
                        @Nullable String selection,
                        @Nullable String[] selectionArgs,
                        @Nullable String sortOrder) {

        Cursor cursor = dbHelper.getReadableDatabase().query(
                PatientContract.PatientEntry.TABLE_NAME,
                projection,
                selection,
                selectionArgs,
                null,
                null,
                sortOrder
        );

        if (cursor != null && getContext() != null) {
            cursor.setNotificationUri(
                    getContext().getContentResolver(),
                    uri
            );
        }

        return cursor;
    }

    // 🔹 DELETE (optional – currently not implemented)
    @Override
    public int delete(@NonNull Uri uri,
                      @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        return 0;
    }

    // 🔹 UPDATE (optional – currently not implemented)
    @Override
    public int update(@NonNull Uri uri,
                      @Nullable ContentValues values,
                      @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        return 0;
    }

    // 🔹 MIME TYPE
    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return null;
    }
}
