package com.example.sos;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 1. Install the splash screen. This MUST be called before super.onCreate().
        SplashScreen.installSplashScreen(this);

        // Call the parent constructor AFTER installing the splash screen.
        super.onCreate(savedInstanceState);

        // 2. We do NOT call setContentView(). The theme handles the visuals.

        // 3. Immediately start the next activity. The system will keep the splash screen
        //    visible until LoginActivity is ready to be drawn.
        Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
        startActivity(intent);

        // 4. Finish this activity so the user cannot navigate back to it.
        finish();
    }
}
