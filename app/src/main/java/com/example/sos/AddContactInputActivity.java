package com.example.sos;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddContactInputActivity extends AppCompatActivity {

    private static final String TAG = "AddContactInputActivity";
    private EditText etContactName, etContactNumber;
    private Button btnSaveContact;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_contact_input);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        etContactName = findViewById(R.id.et_contact_name);
        etContactNumber = findViewById(R.id.et_contact_number);
        btnSaveContact = findViewById(R.id.btn_save_contact);

        btnSaveContact.setOnClickListener(view -> saveContactToFirebase());
    }

    private void saveContactToFirebase() {
        String name = etContactName.getText().toString().trim();
        String number = etContactNumber.getText().toString().trim();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to save contacts.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(number)) {
            Toast.makeText(this, "Please enter both name and number.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getUid();
        Map<String, Object> contact = new HashMap<>();
        contact.put("name", name);
        contact.put("number", number);

        db.collection("users").document(userId).collection("contacts").add(contact)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Contact saved with ID: " + documentReference.getId());
                    Toast.makeText(AddContactInputActivity.this, "Contact saved successfully!", Toast.LENGTH_SHORT).show();
                    finish(); // Close this screen and return to the contact list
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error saving contact", e);
                    Toast.makeText(AddContactInputActivity.this, "Error saving contact.", Toast.LENGTH_SHORT).show();
                });
    }
}
