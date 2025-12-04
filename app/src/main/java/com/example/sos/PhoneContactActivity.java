package com.example.sos;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PhoneContactActivity extends AppCompatActivity {

    EditText edtContactName;
    EditText edtContactNumber;
    Button btnSaveContact;

    // Define keys for SharedPreferences
    public static final String KEY_CONTACT_NAME = "emergency_contact_name";
    public static final String KEY_CONTACT_NUMBER = "emergency_contact_number";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_phonecontact);

        edtContactName = findViewById(R.id.edt_contact_name);
        edtContactNumber = findViewById(R.id.edt_contact_number);
        btnSaveContact = findViewById(R.id.btn_save_contact);

        // Load and display the currently saved contact
        loadSavedContact();

        btnSaveContact.setOnClickListener(v -> {
            String name = edtContactName.getText().toString().trim();
            String number = edtContactNumber.getText().toString().trim();

            // Validate the input
            if (TextUtils.isEmpty(name) || number.length() != 10) {
                Toast.makeText(this, "Please enter a valid name and 10-digit number", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save the new contact details
            saveContact(name, number);
        });
    }

    private void loadSavedContact() {
        SharedPreferences sharedPreferences = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        String savedName = sharedPreferences.getString(KEY_CONTACT_NAME, "");
        String savedNumber = sharedPreferences.getString(KEY_CONTACT_NUMBER, "");

        edtContactName.setText(savedName);
        edtContactNumber.setText(savedNumber);
    }

    private void saveContact(String name, String number) {
        SharedPreferences.Editor editor = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(KEY_CONTACT_NAME, name);
        editor.putString(KEY_CONTACT_NUMBER, number);
        editor.apply();

        Toast.makeText(this, "Emergency Contact Saved", Toast.LENGTH_SHORT).show();
        finish(); // Close the activity after saving
    }
}
