package com.example.deentrack;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.Calendar;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {

            SharedPreferences preferences =
                    context.getSharedPreferences(
                            "DeenTrackReminder",
                            Context.MODE_PRIVATE
                    );

            boolean isEnabled =
                    preferences.getBoolean("enabled", false);

            if (!isEnabled) {
                return;
            }

            int hour = preferences.getInt("hour", 20);
            int minute = preferences.getInt("minute", 0);

            Calendar reminderTime = Calendar.getInstance();

            reminderTime.set(Calendar.HOUR_OF_DAY, hour);
            reminderTime.set(Calendar.MINUTE, minute);
            reminderTime.set(Calendar.SECOND, 0);
            reminderTime.set(Calendar.MILLISECOND, 0);

            if (reminderTime.getTimeInMillis()
                    <= System.currentTimeMillis()) {

                reminderTime.add(Calendar.DAY_OF_YEAR, 1);
            }

            ReminderActivity.setAlarm(
                    context,
                    reminderTime.getTimeInMillis()
            );
        }
    }
}
