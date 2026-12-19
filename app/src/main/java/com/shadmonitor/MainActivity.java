package com.shadmonitor;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 48, 32, 32);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("Shad Monitor");
        title.setTextSize(30);
        title.setTextColor(Color.rgb(45, 70, 150));
        layout.addView(title);

        TextView description = new TextView(this);
        description.setText(
            "Shad attendance poll alerts\n\n" +
            "The app checks Shad notifications for the phrase " +
            "\"حضورغیاب\" and alerts you when it appears."
        );
        description.setTextSize(18);
        description.setTextColor(Color.DKGRAY);
        description.setPadding(0, 24, 0, 30);
        layout.addView(description);

        Button accessButton = new Button(this);
        accessButton.setText("Open notification access settings");
        accessButton.setOnClickListener(v ->
            startActivity(new Intent(
                Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
            ))
        );
        layout.addView(accessButton);

        Button notificationButton = new Button(this);
        notificationButton.setText("Allow Shad Monitor alerts");
        notificationButton.setOnClickListener(v -> requestAlertPermission());
        layout.addView(notificationButton);

        TextView note = new TextView(this);
        note.setText(
            "Keep notification access enabled. Shad must show " +
            "\"حضورغیاب\" in the notification text for detection."
        );
        note.setTextSize(15);
        note.setTextColor(Color.DKGRAY);
        note.setPadding(0, 24, 0, 0);
        layout.addView(note);

        setContentView(layout);
        requestAlertPermission();
    }

    private void requestAlertPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                100
            );
        }
    }
}
