
package com.example.deentrack;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import java.util.Calendar;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "deen_reminders";

    @Override
    public void onReceive(Context context, Intent intent) {

        SharedPreferences preferences =
                context.getSharedPreferences(
                        "DeenTrackReminder",
                        Context.MODE_PRIVATE
                );

        if (!preferences.getBoolean("enabled", false)) {
            return;
        }

        if (Build.VERSION.SDK_INT >= 33 &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        createNotificationChannel(context);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle("Your Daily Deen Reminder")
                        .setContentText(
                                "Take a moment to pray, read Quran and remember Allah."
                        )
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        NotificationManagerCompat.from(context).notify(101, builder.build());

        // Schedule the next day's reminder
        int hour = preferences.getInt("hour", 20);
        int minute = preferences.getInt("minute", 0);

        Calendar nextReminder = Calendar.getInstance();

        nextReminder.add(Calendar.DAY_OF_YEAR, 1);
        nextReminder.set(Calendar.HOUR_OF_DAY, hour);
        nextReminder.set(Calendar.MINUTE, minute);
        nextReminder.set(Calendar.SECOND, 0);
        nextReminder.set(Calendar.MILLISECOND, 0);

        ReminderActivity.setAlarm(
                context,
                nextReminder.getTimeInMillis()
        );
    }

    private void createNotificationChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Daily Deen Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Daily Islamic habit reminders");

            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
