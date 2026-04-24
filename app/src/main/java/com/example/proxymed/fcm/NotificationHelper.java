package com.example.proxymed.fcm;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.proxymed.R;
import com.example.proxymed.ui.NursePage;

import java.util.concurrent.atomic.AtomicInteger;

public class NotificationHelper {

    public static final String CHANNEL_VISITS = "channel_visits";
    public static final String CHANNEL_UPDATES = "channel_updates";

    private static final AtomicInteger notifId = new AtomicInteger(2000);

    public static void createChannels(Context ctx) {
        NotificationManager nm = ctx.getSystemService(NotificationManager.class);

        NotificationChannel channelVisits = new NotificationChannel(
                CHANNEL_VISITS,
                "Nouvelles visites",
                NotificationManager.IMPORTANCE_HIGH
        );
        channelVisits.setDescription("Notification lors de l'enregistrement d'une nouvelle visite");

        NotificationChannel channelUpdates = new NotificationChannel(
                CHANNEL_UPDATES,
                "Mises à jour des visites",
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channelUpdates.setDescription("Notification lors de la modification d'une visite existante");

        nm.createNotificationChannel(channelVisits);
        nm.createNotificationChannel(channelUpdates);
    }

    public static void showNewVisitNotification(Context ctx, String patientName) {
        show(ctx,
                CHANNEL_VISITS,
                "Nouvelle visite enregistrée",
                "La visite de " + patientName + " a été enregistrée avec succès");
    }

    public static void showVisitUpdatedNotification(Context ctx, String patientName) {
        show(ctx,
                CHANNEL_UPDATES,
                "Visite mise à jour",
                "La visite de " + patientName + " a été modifiée avec succès");
    }

    // Appelé par ProxymedMessagingService pour les push FCM distants
    public static void showRemoteNotification(Context ctx, String title, String body) {
        show(ctx, CHANNEL_VISITS, title, body);
    }

    private static void show(Context ctx, String channel, String title, String body) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        Intent intent = new Intent(ctx, NursePage.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(
                ctx, notifId.get(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx, channel)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setPriority(channel.equals(CHANNEL_VISITS)
                        ? NotificationCompat.PRIORITY_HIGH
                        : NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pi);

        NotificationManagerCompat.from(ctx).notify(notifId.getAndIncrement(), builder.build());
    }
}
