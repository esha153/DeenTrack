
package com.example.deentrack;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ReminderActivity extends AppCompatActivity {

    private TextView tvReminderTime, tvReminderStatus;
    private Button btnChooseTime, btnSetReminder, btnCancelReminder;

    private int selectedHour = 20;
    private int selectedMinute = 0;

    private SharedPreferences preferences;

    private static final int NOTIFICATION_PERMISSION_CODE = 101;
    private static final String CHANNEL_ID = "deen_reminders";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder);

        tvReminderTime = findViewById(R.id.tvReminderTime);
        tvReminderStatus = findViewById(R.id.tvReminderStatus);

        btnChooseTime = findViewById(R.id.btnChooseTime);
        btnSetReminder = findViewById(R.id.btnSetReminder);
        btnCancelReminder = findViewById(R.id.btnCancelReminder);

        preferences = getSharedPreferences(
                "DeenTrackReminder", MODE_PRIVATE);

        selectedHour = preferences.getInt("hour", 20);
        selectedMinute = preferences.getInt("minute", 0);

        updateTimeText();
        updateReminderStatus();
        createNotificationChannel();

        btnChooseTime.setOnClickListener(v -> {

            new TimePickerDialog(
                    ReminderActivity.this,
                    (view, hour, minute) -> {

                        selectedHour = hour;
                        selectedMinute = minute;

                        updateTimeText();

                    },
                    selectedHour,
                    selectedMinute,
                    false
            ).show();
        });

        btnSetReminder.setOnClickListener(v ->
                checkPermissionsAndSchedule());

        btnCancelReminder.setOnClickListener(v -> {

            cancelReminder();
            updateReminderStatus();

            Toast.makeText(
                    this,
                    "Reminder cancelled successfully",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    private void updateTimeText() {

        Calendar calendar = Calendar.getInstance();

        calendar.set(Calendar.HOUR_OF_DAY, selectedHour);
        calendar.set(Calendar.MINUTE, selectedMinute);

        SimpleDateFormat format =
                new SimpleDateFormat("hh:mm a", Locale.getDefault());

        tvReminderTime.setText(format.format(calendar.getTime()));
    }

    private void updateReminderStatus() {

        boolean isEnabled =
                preferences.getBoolean("enabled", false);

        if (isEnabled) {

            tvReminderStatus.setText("● ACTIVE");
            tvReminderStatus.setTextColor(
                    ContextCompat.getColor(this, R.color.gold));

        } else {

            tvReminderStatus.setText("● INACTIVE");
            tvReminderStatus.setTextColor(
                    ContextCompat.getColor(this, R.color.dark_text));
        }
    }

    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Daily Deen Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Daily Islamic habit reminders");

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void checkPermissionsAndSchedule() {

        if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.POST_NOTIFICATIONS
                    },
                    NOTIFICATION_PERMISSION_CODE
            );

            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            AlarmManager alarmManager =
                    (AlarmManager) getSystemService(
                            Context.ALARM_SERVICE);

            if (alarmManager != null &&
                    !alarmManager.canScheduleExactAlarms()) {

                Toast.makeText(
                        this,
                        "Please allow Alarms & reminders permission",
                        Toast.LENGTH_LONG
                ).show();

                Intent intent = new Intent(
                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                );

                intent.setData(
                        Uri.parse("package:" + getPackageName()));

                startActivity(intent);
                return;
            }
        }

        scheduleReminder();
    }

    private void scheduleReminder() {

        preferences.edit()
                .putInt("hour", selectedHour)
                .putInt("minute", selectedMinute)
                .putBoolean("enabled", true)
                .apply();

        Calendar calendar = Calendar.getInstance();

        calendar.set(Calendar.HOUR_OF_DAY, selectedHour);
        calendar.set(Calendar.MINUTE, selectedMinute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        setAlarm(this, calendar.getTimeInMillis());

        updateReminderStatus();

        Toast.makeText(
                this,
                "Daily reminder activated!",
                Toast.LENGTH_LONG
        ).show();
    }

    public static void setAlarm(Context context, long triggerTime) {

        Intent intent = new Intent(context, ReminderReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                100,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE);

        if (alarmManager == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                !alarmManager.canScheduleExactAlarms()) {
            return;
        }

        alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
        );
    }

    private void cancelReminder() {

        Intent intent = new Intent(this, ReminderReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                100,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager =
                (AlarmManager) getSystemService(
                        Context.ALARM_SERVICE);

        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }

        pendingIntent.cancel();

        preferences.edit()
                .putBoolean("enabled", false)
                .apply();
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == NOTIFICATION_PERMISSION_CODE) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                checkPermissionsAndSchedule();

            } else {

                Toast.makeText(
                        this,
                        "Please allow notifications to receive reminders.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }
}
