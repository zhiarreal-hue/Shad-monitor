package com.shadmonitor;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

public class ShadNotificationListener extends NotificationListenerService {

    private static final String CHANNEL_ID = "shad_attendance_alarm_v2";
    private static final int ALERT_ID = 2001;

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        String packageName = sbn.getPackageName();

        if (!isShadApp(packageName)) {
            return;
        }

        Bundle extras = sbn.getNotification().extras;
        if (extras == null) {
            return;
        }

        StringBuilder content = new StringBuilder();
        add(content, extras.getCharSequence(Notification.EXTRA_TITLE));
        add(content, extras.getCharSequence(Notification.EXTRA_TEXT));
        add(content, extras.getCharSequence(Notification.EXTRA_BIG_TEXT));
        add(content, extras.getCharSequence(Notification.EXTRA_SUB_TEXT));

        CharSequence[] lines =
            extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES);

        if (lines != null) {
            for (CharSequence line : lines) {
                add(content, line);
            }
        }

        String message = content.toString()
            .replace("\u200c", "")
            .replace("\u200f", "")
            .replace(" ", "")
            .toLowerCase();

        if (!message.contains("حضورغیاب")) {
            return;
        }

        if (isDuplicate(sbn.getKey())) {
            return;
        }

        showAlert(packageName);
    }

    private void add(StringBuilder builder, CharSequence value) {
        if (value != null) {
            builder.append(' ').append(value);
        }
    }

    private boolean isShadApp(String packageName) {
        try {
            PackageManager pm = getPackageManager();
            ApplicationInfo info = pm.getApplicationInfo(packageName, 0);
            CharSequence label = pm.getApplicationLabel(info);
            String appName = label == null ? "" : label.toString().toLowerCase();

            return appName.contains("شاد") || appName.contains("shad");
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private boolean isDuplicate(String key) {
        SharedPreferences prefs =
            getSharedPreferences("shad_monitor", MODE_PRIVATE);

        String previousKey = prefs.getString("last_key", "");
        long previousTime = prefs.getLong("last_time", 0L);
        long now = System.currentTimeMillis();

        if (key != null && key.equals(previousKey)
                && now - previousTime < 20000L) {
            return true;
        }

        prefs.edit()
            .putString("last_key", key == null ? "" : key)
            .putLong("last_time", now)
            .apply();

        return false;
    }

    private void showAlert(String shadPackage) {
        NotificationManager manager =
            (NotificationManager) getSystemService(
                Context.NOTIFICATION_SERVICE
            );

        if (manager == null) {
            return;
        }

        Uri alarmSound = RingtoneManager.getDefaultUri(
            RingtoneManager.TYPE_ALARM
        );

        if (alarmSound == null) {
            alarmSound = RingtoneManager.getDefaultUri(
                RingtoneManager.TYPE_NOTIFICATION
            );
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AudioAttributes audioAttributes =
                new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();

            NotificationChannel channel =
                new NotificationChannel(
                    CHANNEL_ID,
                    "Shad Attendance Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                );

            channel.setDescription(
                "Alerts when an attendance poll notification arrives"
            );
            channel.enableVibration(true);
            channel.setVibrationPattern(
                new long[]{0, 500, 300, 500, 300, 700}
            );
            channel.setSound(alarmSound, audioAttributes);
            manager.createNotificationChannel(channel);
        }

        Intent openShad =
            getPackageManager().getLaunchIntentForPackage(shadPackage);

        PendingIntent pendingIntent = null;
        if (openShad != null) {
            pendingIntent = PendingIntent.getActivity(
                this,
                200,
                openShad,
                PendingIntent.FLAG_UPDATE_CURRENT |
                    PendingIntent.FLAG_IMMUTABLE
            );
        }

        Notification.Builder builder =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);

        builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Shad Monitor")
            .setContentText(
                "نظرسنجی حضور و غیاب دریافت شد! شاد را باز کنید."
            )
            .setStyle(new Notification.BigTextStyle().bigText(
                "نظرسنجی حضور و غیاب دریافت شد! " +
                "برای مشاهده نظرسنجی وارد شاد شوید."
            ))
            .setCategory(Notification.CATEGORY_ALARM)
            .setPriority(Notification.PRIORITY_MAX)
            .setAutoCancel(true);

        if (pendingIntent != null) {
            builder.setContentIntent(pendingIntent);
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            builder.setSound(alarmSound);
            builder.setVibrate(
                new long[]{0, 500, 300, 500, 300, 700}
            );
        }

        manager.notify(ALERT_ID, builder.build());
    }
}
