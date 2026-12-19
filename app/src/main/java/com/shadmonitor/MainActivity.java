
package com.shadmonitor;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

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
        title.setTextSize(28);
        title.setTextColor(Color.BLACK);
        layout.addView(title);

        TextView description = new TextView(this);
        description.setText(
            "This app monitors notifications and alerts you " +
            "when a poll contains the option: حاضر"
        );
        description.setTextSize(17);
        description.setTextColor(Color.DKGRAY);
        description.setPadding(0, 24, 0, 32);
        layout.addView(description);

        Button permissionButton = new Button(this);
        permissionButton.setText("Enable notification access");
        permissionButton.setOnClickListener(v -> {
            startActivity(
                new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            );
        });
        layout.addView(permissionButton);

        TextView status = new TextView(this);
        status.setText(
            "Notification access must be enabled in Android settings."
        );
        status.setTextSize(15);
        status.setPadding(0, 24, 0, 0);
        layout.addView(status);

        setContentView(layout);
    }
}
