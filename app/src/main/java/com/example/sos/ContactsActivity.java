package com.example.sos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

// This activity now LISTS contacts.
public class ContactsActivity extends AppCompatActivity {

    private RecyclerView rvContacts;
    private Button btnAddContact;
    private ContactAdapter adapter;
    private List<Contact> contactList = new ArrayList<>();

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacts); // Uses the layout with the RecyclerView

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // This will now find the views correctly from your XML
        rvContacts = findViewById(R.id.rv_contacts);
        btnAddContact = findViewById(R.id.btn_add_contact);

        setupRecyclerView();

        // When the user clicks "Add New Contact", open a NEW activity for input.
        btnAddContact.setOnClickListener(view -> {    // ✅ FIX: This now opens the new input screen.
            Intent intent = new Intent(ContactsActivity.this, AddContactInputActivity.class);
            startActivity(intent);
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchContactsFromFirestore(); // Refresh the list every time the screen is shown
    }

    private void setupRecyclerView() {
        adapter = new ContactAdapter(contactList);
        rvContacts.setLayoutManager(new LinearLayoutManager(this));
        rvContacts.setAdapter(adapter);
    }

    private void fetchContactsFromFirestore() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please log in to see contacts.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getUid();

        db.collection("users").document(userId).collection("contacts")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        contactList.clear(); // Clear the old list
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Contact contact = document.toObject(Contact.class);
                            contactList.add(contact);
                        }
                        adapter.notifyDataSetChanged(); // Tell the adapter to refresh the list
                    } else {
                        Toast.makeText(this, "Failed to fetch contacts.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
