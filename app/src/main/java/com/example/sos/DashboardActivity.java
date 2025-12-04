package com.example.sos;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private static final String TAG = "DashboardActivity";
    private static final int ALL_PERMISSIONS_REQUEST_CODE = 101;

    private Button btnSos, btnManageContacts;

    private FusedLocationProviderClient fusedLocationClient;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        btnSos = findViewById(R.id.btn_sos);
        btnManageContacts = findViewById(R.id.btn_manage_contacts);

        btnSos.setOnClickListener(view -> {
            Log.d(TAG, "SOS button pressed. Starting panic sequence.");
            triggerPanicSequence();
        });

        // ✅ FIX: This ensures the "Manage Contacts" button opens the LIST screen.
        btnManageContacts.setOnClickListener(view -> {
            Intent intent = new Intent(DashboardActivity.this, ContactsActivity.class);
            startActivity(intent);
        });
    }

    private void triggerPanicSequence() {
        if (checkAllPermissions()) {
            Log.d(TAG, "All permissions granted. Proceeding with emergency actions.");
            fetchLocationAndSendAlerts();
            startEmergencyRecording();
        } else {
            Log.d(TAG, "Permissions not granted. Requesting permissions.");
            requestAllPermissions();
        }
    }

    private void fetchLocationAndSendAlerts() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Location permission not granted.", Toast.LENGTH_SHORT).show();
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    String message;
                    if (location != null) {
                        Log.d(TAG, "Location found: " + location.getLatitude() + ", " + location.getLongitude());
                        message = "EMERGENCY! I am in trouble. My current location is: " +
                                "http://maps.google.com/maps?q=" + location.getLatitude() + "," + location.getLongitude();
                    } else {
                        Log.w(TAG, "Location is null. Sending alert without it.");
                        message = "EMERGENCY! I am in trouble and my location could not be determined.";
                    }
                    fetchContactsAndSendSms(message);
                });
    }

    private void fetchContactsAndSendSms(String message) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Error: Not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }
        String userId = currentUser.getUid();

        db.collection("users").document(userId).collection("contacts")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        List<String> phoneNumbers = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String number = document.getString("number");
                            if (number != null && !number.isEmpty()) {
                                phoneNumbers.add(number);
                            }
                        }
                        Log.d(TAG, "Found " + phoneNumbers.size() + " contacts to alert.");
                        sendSmsToContacts(phoneNumbers, message);
                    } else {
                        Log.w(TAG, "Could not fetch contacts or no contacts found.", task.getException());
                        Toast.makeText(this, "No emergency contacts found. Please add contacts via 'Manage Contacts'.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void sendSmsToContacts(List<String> phoneNumbers, String message) {
        try {
            SmsManager smsManager = this.getSystemService(SmsManager.class);
            for (String number : phoneNumbers) {
                if (smsManager != null) {
                    smsManager.sendTextMessage(number, null, message, null, null);
                    Log.d(TAG, "SMS sent to " + number);
                }
            }
            Toast.makeText(this, "Emergency alerts sent to " + phoneNumbers.size() + " contacts.", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "SMS sending failed", e);
            Toast.makeText(this, "Failed to send SMS alerts.", Toast.LENGTH_SHORT).show();
        }
    }

    private void startEmergencyRecording() {
        Intent serviceIntent = new Intent(this, RecordingService.class);
        ContextCompat.startForegroundService(this, serviceIntent);
    }

    // --- PERMISSION HANDLING ---
    private boolean checkAllPermissions() {
        // Request only the permissions that are really needed at runtime.
        // WRITE_EXTERNAL_STORAGE is deprecated on modern Android versions and
        // often causes the whole permission request to be rejected.
        String[] permissions = {
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.SEND_SMS
        };
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private void requestAllPermissions() {
        // Same list as in checkAllPermissions()
        ActivityCompat.requestPermissions(this,
                new String[]{
                        Manifest.permission.CAMERA,
                        Manifest.permission.RECORD_AUDIO,
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.SEND_SMS
                },
                ALL_PERMISSIONS_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == ALL_PERMISSIONS_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                Toast.makeText(this, "All permissions granted. Press SOS again to activate.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Some permissions were denied. Emergency features may not work.", Toast.LENGTH_LONG).show();
            }
        }
    }
}
