package com.example.proxymed;

import android.app.Application;
import android.util.Log;

import com.example.proxymed.fcm.NotificationHelper;
import com.google.firebase.messaging.FirebaseMessaging;

public class ProxymedApplication extends Application {

    private static final String TAG = "ProxymedApp";

    @Override
    public void onCreate() {
        super.onCreate();

        // Création des canaux de notification au démarrage
        NotificationHelper.createChannels(this);

        // Récupération et persistance du token FCM (nécessite google-services.json)
        try {
            FirebaseMessaging.getInstance().getToken()
                    .addOnSuccessListener(token -> {
                        Log.d(TAG, "Token FCM : " + token);
                        getSharedPreferences("fcm_prefs", MODE_PRIVATE)
                                .edit()
                                .putString("fcm_token", token)
                                .apply();
                    })
                    .addOnFailureListener(e -> Log.w(TAG, "Échec de récupération du token FCM", e));
        } catch (Exception e) {
            Log.w(TAG, "Firebase non initialisé (google-services.json manquant)", e);
        }
    }
}
