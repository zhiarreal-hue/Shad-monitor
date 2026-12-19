
package com.shadmonitor;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.content.Context;

public class AlarmService extends Service {

    public static final String ACTION_START =
        "com.shadmonitor.START_ALARM";
    public static final String ACTION_STOP =
        "com.shadmonitor.STOP_ALARM";

    private static final String CHANNEL_ID = "persistent_alarm_v4";
    private static final int NOTIFICATION_ID = 5001;

    private MediaPlayer player;
    private Vibrator vibrator;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        String action = intent == null ? ACTION_START : intent.getAction();

        if (ACTION_STOP.equals(action)) {
            stopAlarm();
            stopForeground(true);
            stopSelf();
            return START_NOT_STICKY;
        }

        createChannel();
        startForeground(NOTIFICATION_ID, buildNotification());
        startSound();
        startVibration();

        return START_STICKY;
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "آلارم حضور و غیاب",
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("آلارم مداوم حضور و غیاب شاد");
            channel.setSound(null, null);
            channel.enableVibration(false);

            NotificationManager manager =
                getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private Notification buildNotification() {

        Intent openApp = new Intent(this, MainActivity.class);
        PendingIntent openPending = PendingIntent.getActivity(
            this, 501, openApp,
            PendingIntent.FLAG_UPDATE_CURRENT |
            PendingIntent.FLAG_IMMUTABLE
        );

        Intent stopIntent = new Intent(this, AlarmService.class);
        stopIntent.setAction(ACTION_STOP);

        PendingIntent stopPending = PendingIntent.getService(
            this, 502, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT |
            PendingIntent.FLAG_IMMUTABLE
        );

        Notification.Builder builder =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);

        builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("هشدار حضور و غیاب شاد")
            .setContentText("برای توقف صدا، دکمه خاموش کردن را بزنید.")
            .setCategory(Notification.CATEGORY_ALARM)
            .setOngoing(true)
            .setContentIntent(openPending)
            .addAction(
                android.R.drawable.ic_media_pause,
                "خاموش کردن آلارم",
                stopPending
            );

        return builder.build();
    }

    private void startSound() {
        if (player != null && player.isPlaying()) return;

        try {
            Uri sound = RingtoneManager.getDefaultUri(
                RingtoneManager.TYPE_ALARM
            );

            if (sound == null) {
                sound = RingtoneManager.getDefaultUri(
                    RingtoneManager.TYPE_RINGTONE
                );
            }

            player = new MediaPlayer();
            player.setDataSource(this, sound);
            player.setAudioAttributes(
                new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            );
            player.setLooping(true);
            player.prepare();
            player.start();

        } catch (Exception e) {
            if (player != null) {
                player.release();
                player = null;
            }
        }
    }

    private void startVibration() {
        try {
            vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

            if (vibrator == null || !vibrator.hasVibrator()) return;

            long[] pattern = {0, 700, 300, 700, 300};

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(pattern, 0)
                );
            } else {
                vibrator.vibrate(pattern, 0);
            }
        } catch (Exception ignored) {
        }
    }

    private void stopAlarm() {
        if (player != null) {
            if (player.isPlaying()) player.stop();
            player.release();
            player = null;
        }

        if (vibrator != null) {
            vibrator.cancel();
        }
    }

    @Override
    public void onDestroy() {
        stopAlarm();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
