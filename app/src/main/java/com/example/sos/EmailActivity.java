package com.example.sos;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EmailActivity extends AppCompatActivity {
    TextView txtEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email);
        txtEmail = findViewById(R.id.txt_email);

        txtEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get the saved guardian email from SharedPreferences
                SharedPreferences sharedPreferences = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
                String guardianEmail = sharedPreferences.getString(LoginActivity.KEY_GUARDIAN_EMAIL, null);

                // Check if an email was actually saved
                if (guardianEmail != null && !guardianEmail.isEmpty()) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("mailto:" + guardianEmail));
                        intent.putExtra(Intent.EXTRA_SUBJECT, "Help me I m in Trouble!!!!!!!!!!!!!!");
                        intent.putExtra(Intent.EXTRA_TEXT, "(100),(8369076587) please Contact these two numbers and help me out as soon as possible ");
                        startActivity(intent);
                    } catch (ActivityNotFoundException e) {
                        Toast.makeText(EmailActivity.this, "No email client found.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Show an error if no guardian email is set
                    Toast.makeText(EmailActivity.this, "No guardian email has been set.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
