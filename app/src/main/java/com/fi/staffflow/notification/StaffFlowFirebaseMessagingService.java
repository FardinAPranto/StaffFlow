package com.fi.staffflow.notification;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.fi.staffflow.DashboardActivity;
import com.fi.staffflow.R;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class StaffFlowFirebaseMessagingService
        extends FirebaseMessagingService {

    private static final String CHANNEL_ID =
            "staffflow_notifications";

    private static final String CHANNEL_NAME =
            "StaffFlow Notifications";

    private static final String CHANNEL_DESCRIPTION =
            "StaffFlow application notifications";


    // =========================================================
    // Notification Received
    // =========================================================

    @Override
    public void onMessageReceived(
            @NonNull RemoteMessage remoteMessage
    ) {

        String title =
                "StaffFlow";

        String message =
                "You have a new notification";


        // =====================================================
        // Notification Payload
        // =====================================================

        if (
                remoteMessage.getNotification()
                        != null
        ) {

            String receivedTitle =
                    remoteMessage
                            .getNotification()
                            .getTitle();

            String receivedMessage =
                    remoteMessage
                            .getNotification()
                            .getBody();


            if (
                    receivedTitle != null &&
                            !receivedTitle.trim().isEmpty()
            ) {

                title =
                        receivedTitle;
            }


            if (
                    receivedMessage != null &&
                            !receivedMessage.trim().isEmpty()
            ) {

                message =
                        receivedMessage;
            }
        }


        // =====================================================
        // Data Payload Fallback
        // =====================================================

        if (
                remoteMessage.getData()
                        .containsKey("title")
        ) {

            String dataTitle =
                    remoteMessage
                            .getData()
                            .get("title");

            if (
                    dataTitle != null &&
                            !dataTitle.trim().isEmpty()
            ) {

                title =
                        dataTitle;
            }
        }


        if (
                remoteMessage.getData()
                        .containsKey("message")
        ) {

            String dataMessage =
                    remoteMessage
                            .getData()
                            .get("message");

            if (
                    dataMessage != null &&
                            !dataMessage.trim().isEmpty()
            ) {

                message =
                        dataMessage;
            }
        }


        // =====================================================
        // Show Notification
        // =====================================================

        createNotificationChannel();

        showNotification(
                title,
                message
        );
    }


    // =========================================================
    // FCM Token Updated
    // =========================================================

    @Override
    public void onNewToken(
            @NonNull String token
    ) {

        super.onNewToken(
                token
        );

        /*
         * Token is generated/refreshed by Firebase.
         *
         * We do not save it to Firestore yet because
         * notification targeting is not part of today's
         * delivery scope.
         */
    }


    // =========================================================
    // Create Notification Channel
    // =========================================================

    private void createNotificationChannel() {

        if (
                Build.VERSION.SDK_INT <
                        Build.VERSION_CODES.O
        ) {

            return;
        }


        NotificationChannel channel =
                new NotificationChannel(
                        CHANNEL_ID,
                        CHANNEL_NAME,
                        NotificationManager
                                .IMPORTANCE_DEFAULT
                );


        channel.setDescription(
                CHANNEL_DESCRIPTION
        );


        NotificationManager manager =
                getSystemService(
                        NotificationManager.class
                );


        if (manager != null) {

            manager.createNotificationChannel(
                    channel
            );
        }
    }


    // =========================================================
    // Show Notification
    // =========================================================

    private void showNotification(
            String title,
            String message
    ) {

        Intent intent =
                new Intent(
                        this,
                        DashboardActivity.class
                );


        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
        );


        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        this,
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT |
                                getPendingIntentFlags()
                );


        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        this,
                        CHANNEL_ID
                )
                        .setSmallIcon(
                                R.drawable.ic_launcher_foreground
                        )
                        .setContentTitle(
                                title
                        )
                        .setContentText(
                                message
                        )
                        .setStyle(
                                new NotificationCompat
                                        .BigTextStyle()
                                        .bigText(
                                                message
                                        )
                        )
                        .setPriority(
                                NotificationCompat
                                        .PRIORITY_DEFAULT
                        )
                        .setAutoCancel(
                                true
                        )
                        .setContentIntent(
                                pendingIntent
                        );


        NotificationManagerCompat manager =
                NotificationManagerCompat.from(
                        this
                );


        /*
         * Android 13+ permission is handled later
         * in the final Manifest/UI stage.
         *
         * This keeps Manifest changes for the end,
         * as requested.
         */

        try {

            manager.notify(
                    (int) System.currentTimeMillis(),
                    builder.build()
            );

        } catch (
                SecurityException ignored
        ) {

            /*
             * Notification permission is not granted.
             * Do not crash the application.
             */
        }
    }


    // =========================================================
    // PendingIntent Flags
    // =========================================================

    private int getPendingIntentFlags() {

        if (
                Build.VERSION.SDK_INT >=
                        Build.VERSION_CODES.M
        ) {

            return PendingIntent.FLAG_IMMUTABLE;
        }

        return 0;
    }
}