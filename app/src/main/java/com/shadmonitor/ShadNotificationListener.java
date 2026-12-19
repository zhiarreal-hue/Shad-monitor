import android.content.Intent;
package com.shadmonitor;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

public class ShadNotificationListener extends NotificationListenerService {

    private static final String CHANNEL_ID = "shad_attendance_alarm_v3";

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        getSharedPreferences("shad_monitor", MODE_PRIVATE)
            .edit()
            .putBoolean("listener_connected", true)
            .apply();
    }

    @Override
    public void onListenerDisconnected() {
        super.onListenerDisconnected();
        getSharedPreferences("shad_monitor", MODE_PRIVATE)
            .edit()
            .putBoolean("listener_connected", false)
            .apply();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || sbn.getNotification() == null) return;

        Bundle extras = sbn.getNotification().extras;
        if (extras == null) return;

        String title = read(extras, Notification.EXTRA_TITLE);
        String text = read(extras, Notification.EXTRA_TEXT);
        String bigText = read(extras, Notification.EXTRA_BIG_TEXT);

        String packageName = sbn.getPackageName();

        // فقط آخرین اعلان برای تشخیص، روی گوشی نگهداری می‌شود.
        SharedPreferences prefs =
            getSharedPreferences("shad_monitor", MODE_PRIVATE);

        prefs.edit()
            .putString("last_package", packageName)
            .putString("last_title", title)
            .putString("last_text", text + " " + bigText)
            .apply();

        String combined = normalize(title + " " + text + " " + bigText);

        if (combined.contains("حضورغیاب") ||
            combined.contains("حضور و غیاب")) {
            showAttendanceAlert();
        }
    }

    private String read(Bundle extras, String key) {
        CharSequence value = extras.getCharSequence(key);
        return value == null ? "" : value.toString();
    }

    private String normalize(String value) {
        return value
            .replace("\u200c", "")
            .replace("\u200f", "")
            .replace("\u200e", "")
            .replace(" ", "")
            .toLowerCase();
    }

    private void showAttendanceAlert() {
        NotificationManager manager =
            (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (manager == null) return;

        Uri sound =
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "هشدار حضور و غیاب",
                NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("هشدار دریافت اعلان حضور و غیاب");
            channel.enableVibration(true);
            channel.setVibrationPattern(
                new long[]{0, 600, 300, 600, 300, 800}
            );

            channel.setSound(
                sound,
                new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            );

            manager.createNotificationChannel(channel);
        }

        Notification.Builder builder =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);

        builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("حضور و غیاب شاد")
            .setContentText("اعلان حضور و غیاب دریافت شد. شاد را باز کنید.")
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_ALARM)
            .setPriority(Notification.PRIORITY_MAX);

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            builder.setSound(sound);
            builder.setVibrate(new long[]{0, 600, 300, 600, 300, 800});
        }

        manager.notify(4001, builder.build());
    }
}
