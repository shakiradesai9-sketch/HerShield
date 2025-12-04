package com.example.sos;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class RecordingService extends Service {

    private static final String TAG = "RecordingService";
    public static final String CHANNEL_ID = "RecordingServiceChannel";
    private static final int NOTIFICATION_ID = 123; // Must be a unique integer

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Service created.");
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "Service started.");

        // Create the notification for the foreground service
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Emergency Recording Active")
                .setContentText("Your device is recording audio/video for your safety.")
                .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with your app's icon
                .build();

        // Start the service in the foreground
        startForeground(NOTIFICATION_ID, notification);

        // --- ADD YOUR RECORDING LOGIC HERE ---
        // For example, initialize MediaRecorder to start capturing audio/video.
        // This part can be complex. For now, we'll just log a message.
        Log.d(TAG, "Recording would start here.");

        // If the service is killed, it will be automatically restarted.
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // --- ADD YOUR RECORDING STOP LOGIC HERE ---
        // For example, stop and release the MediaRecorder.
        Log.d(TAG, "Recording service stopped and resources released.");
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        // We don't provide binding, so return null
        return null;
    }

    private void createNotificationChannel() {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "Recording Service Channel",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }
}
