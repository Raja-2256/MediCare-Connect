package com.example.medicareconnect.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.provider.BaseColumns;

public class PatientDbHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "patients.db";
    public static final int DATABASE_VERSION = 1;

    public PatientDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String SQL_CREATE_TABLE =
                "CREATE TABLE " + PatientContract.PatientEntry.TABLE_NAME + " (" +
                        BaseColumns._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        PatientContract.PatientEntry.COLUMN_NAME + " TEXT NOT NULL, " +
                        PatientContract.PatientEntry.COLUMN_BLOOD + " TEXT, " +
                        PatientContract.PatientEntry.COLUMN_PHONE + " TEXT" +
                        ");";

        db.execSQL(SQL_CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS "
                + PatientContract.PatientEntry.TABLE_NAME);

        onCreate(db);
    }
}
