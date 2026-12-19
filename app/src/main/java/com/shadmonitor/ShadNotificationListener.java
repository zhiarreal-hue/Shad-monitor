
package com.shadmonitor;

import android.app.Notification;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

public class ShadNotificationListener extends NotificationListenerService {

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
        String subText = read(extras, Notification.EXTRA_SUB_TEXT);

        StringBuilder content = new StringBuilder();

        content.append(title).append(" ");
        content.append(text).append(" ");
        content.append(bigText).append(" ");
        content.append(subText).append(" ");

        CharSequence[] lines =
            extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES);

        if (lines != null) {
            for (CharSequence line : lines) {
                if (line != null) {
                    content.append(line).append(" ");
                }
            }
        }

        String packageName = sbn.getPackageName();

        // ذخیره آخرین اعلان فقط روی گوشی
        SharedPreferences prefs =
            getSharedPreferences("shad_monitor", MODE_PRIVATE);

        prefs.edit()
            .putString("last_package", packageName)
            .putString("last_title", title)
            .putString("last_text", content.toString())
            .apply();

        String message = normalize(content.toString());

        // تشخیص اعلان حضور و غیاب
        if (message.contains("حضورغیاب") ||
            message.contains("حضوروغیاب")) {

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

        Intent intent = new Intent(this, AlarmService.class);
        intent.setAction(AlarmService.ACTION_START);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }
}
