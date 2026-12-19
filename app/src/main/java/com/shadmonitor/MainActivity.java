
package com.shadmonitor;

import android.Manifest;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private TextView statusText;
    private TextView lastText;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("shad_monitor", MODE_PRIVATE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 40, 32, 32);
        layout.setBackgroundColor(Color.rgb(246, 247, 252));

        TextView title = new TextView(this);
        title.setText("شاد مانیتور");
        title.setTextSize(30);
        title.setTextColor(Color.rgb(50, 65, 145));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 10, 0, 20);
        layout.addView(title);

        TextView description = new TextView(this);
        description.setText("هشدار حضور و غیاب شاد");
        description.setTextSize(18);
        description.setTextColor(Color.DKGRAY);
        description.setGravity(Gravity.CENTER);
        description.setPadding(0, 0, 0, 24);
        layout.addView(description);

        Button testButton = new Button(this);
        testButton.setText("آزمایش صدا و لرزش");
        testButton.setOnClickListener(v -> testAlert());
        layout.addView(testButton);

        Button accessButton = new Button(this);
        accessButton.setText("تنظیم دسترسی اعلان‌ها");
        accessButton.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        );
        layout.addView(accessButton);

        statusText = new TextView(this);
        statusText.setTextSize(16);
        statusText.setTextColor(Color.rgb(35, 110, 65));
        statusText.setPadding(0, 24, 0, 16);
        layout.addView(statusText);

        lastText = new TextView(this);
        lastText.setTextSize(14);
        lastText.setTextColor(Color.DKGRAY);
        lastText.setPadding(0, 12, 0, 12);
        layout.addView(lastText);

        TextView privacy = new TextView(this);
        privacy.setText("اطلاعات تشخیصی فقط روی همین گوشی ذخیره می‌شود.");
        privacy.setTextSize(12);
        privacy.setTextColor(Color.GRAY);
        privacy.setPadding(0, 24, 0, 0);
        layout.addView(privacy);

        setContentView(layout);
        requestAlertPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private void refreshStatus() {
        boolean connected = prefs.getBoolean("listener_connected", false);
        String packageName = prefs.getString("last_package", "");
        String title = prefs.getString("last_title", "");
        String body = prefs.getString("last_text", "");

        statusText.setText(
            connected
                ? "وضعیت سرویس: متصل"
                : "وضعیت سرویس: هنوز اتصال ثبت نشده"
        );

        if (packageName.isEmpty()) {
            lastText.setText("هنوز اعلانی دریافت نشده است.");
        } else {
            lastText.setText(
                "آخرین اعلان دریافت‌شده:\n\n" +
                "نام بسته: " + packageName +
                "\nعنوان: " + title +
                "\nمتن: " + body
            );
        }
    }

    private void requestAlertPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101
            );
        }
    }

    private void testAlert() {
        NotificationManager manager =
            (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (manager == null) return;

        String channelId = "shad_test_alarm_v3";
        Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                channelId,
                "آزمایش هشدار",
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 500, 250, 500});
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
                ? new Notification.Builder(this, channelId)
                : new Notification.Builder(this);

        builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("شاد مانیتور")
            .setContentText("آزمایش هشدار با موفقیت اجرا شد.")
            .setAutoCancel(true);

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            builder.setSound(sound);
            builder.setVibrate(new long[]{0, 500, 250, 500});
        }

        manager.notify(3001, builder.build());
    }
}
