package com.example.proxymed.fcm;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

public class ProxymedMessagingService extends FirebaseMessagingService {

    private static final String TAG = "ProxymedFCM";

    /**
     * Called when FCM issues a new registration token (first launch, token refresh).
     * Persist it so a backend can address this device later.
     */
    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "FCM token: " + token);
        getSharedPreferences("fcm_prefs", MODE_PRIVATE)
                .edit()
                .putString("fcm_token", token)
                .apply();
    }

    /**
     * Handles an incoming FCM message while the app is in foreground.
     * Supports both notification and data payloads.
     */
    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        super.onMessageReceived(message);

        String title = "ProxyMed";
        String body = "";

        // Notification payload (sent from Firebase console or server with notification key)
        if (message.getNotification() != null) {
            String t = message.getNotification().getTitle();
            String b = message.getNotification().getBody();
            if (t != null) title = t;
            if (b != null) body = b;
        }

        // Data payload overrides notification payload if present
        Map<String, String> data = message.getData();
        if (!data.isEmpty()) {
            if (data.containsKey("title")) title = data.get("title");
            if (data.containsKey("body"))  body  = data.get("body");
        }

        NotificationHelper.showRemoteNotification(this, title, body);
    }
}
