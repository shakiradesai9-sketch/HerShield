package com.example.sos;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    EditText edtGuardianEmail, edtContactName, edtContactNumber;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        edtGuardianEmail = findViewById(R.id.edt_guardian_email);
        edtContactName = findViewById(R.id.edt_contact_name);
        edtContactNumber = findViewById(R.id.edt_contact_number);
        btnSave = findViewById(R.id.btn_save);

        loadSettings();

        btnSave.setOnClickListener(v -> saveSettings());
    }

    private void loadSettings() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        edtGuardianEmail.setText(prefs.getString(LoginActivity.KEY_GUARDIAN_EMAIL, ""));
        edtContactName.setText(prefs.getString(PhoneContactActivity.KEY_CONTACT_NAME, ""));
        edtContactNumber.setText(prefs.getString(PhoneContactActivity.KEY_CONTACT_NUMBER, ""));
    }

    private void saveSettings() {
        String guardianEmail = edtGuardianEmail.getText().toString().trim();
        String contactName = edtContactName.getText().toString().trim();
        String contactNumber = edtContactNumber.getText().toString().trim();

        // Validate all fields before saving
        if (!guardianEmail.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(guardianEmail).matches()) {
            Toast.makeText(this, "Please enter a valid guardian email", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!contactName.isEmpty() && TextUtils.isEmpty(contactNumber)) {
            Toast.makeText(this, "Please enter a number for the contact", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!contactNumber.isEmpty() && contactNumber.length() != 10) {
            Toast.makeText(this, "Please enter a valid 10-digit number", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences.Editor editor = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(LoginActivity.KEY_GUARDIAN_EMAIL, guardianEmail);
        editor.putString(PhoneContactActivity.KEY_CONTACT_NAME, contactName);
        editor.putString(PhoneContactActivity.KEY_CONTACT_NUMBER, contactNumber);
        editor.apply();

        Toast.makeText(this, "Settings Saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}
