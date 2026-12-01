package com.example.medicareconnect;

public class Doctor {

    private String fullName;
    private String email;
    private String phone;
    private String specialization;
    private long experience;

    // Location fields
    private double latitude;
    private double longitude;

    public Doctor() {
        // Required empty constructor for Firestore
    }

    public Doctor(String fullName, String email, String phone,
                  String specialization, long experience,
                  double latitude, double longitude) {

        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.specialization = specialization;
        this.experience = experience;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getSpecialization() { return specialization; }
    public long getExperience() { return experience; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
}