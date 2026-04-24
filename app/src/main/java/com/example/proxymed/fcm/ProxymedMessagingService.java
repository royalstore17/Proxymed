package com.example.proxymed.fcm;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

public class ProxymedMessagingService extends FirebaseMessagingService {

    private static final String TAG = "ProxymedFCM";

    // Appelé par FCM lors de l'émission d'un nouveau token (premier lancement ou renouvellement).
    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "FCM token: " + token);
        getSharedPreferences("fcm_prefs", MODE_PRIVATE)
                .edit()
                .putString("fcm_token", token)
                .apply();
    }

    // Reçoit un message FCM entrant lorsque l'application est au premier plan.

    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        super.onMessageReceived(message);

        String title = "ProxyMed";
        String body = "";

        // Payload de type notification (envoyé depuis la console Firebase ou un serveur)
        if (message.getNotification() != null) {
            String t = message.getNotification().getTitle();
            String b = message.getNotification().getBody();
            if (t != null) title = t;
            if (b != null) body = b;
        }

        // Le payload data prend le dessus sur le payload notification s'il est présent
        Map<String, String> data = message.getData();
        if (!data.isEmpty()) {
            if (data.containsKey("title")) title = data.get("title");
            if (data.containsKey("body"))  body  = data.get("body");
        }

        NotificationHelper.showRemoteNotification(this, title, body);
    }
}
