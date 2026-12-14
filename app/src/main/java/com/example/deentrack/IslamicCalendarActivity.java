
package com.example.deentrack;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import android.icu.util.IslamicCalendar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class IslamicCalendarActivity extends AppCompatActivity {

    TextView tvGregorianDate, tvHijriDate, tvRamadanCountdown;
    LinearLayout eventsContainer;
    Button btnAddEvent;

    android.content.SharedPreferences preferences;

    String[] hijriMonths = {
            "Muharram", "Safar", "Rabi ul Awwal",
            "Rabi ul Thani", "Jumada al Awwal",
            "Jumada al Thani", "Rajab", "Shaban",
            "Ramadan", "Shawwal", "Dhul Qadah",
            "Dhul Hijjah"
    };

    String[] eventNames = {
            "Islamic New Year",
            "Ashura",
            "Mawlid-un-Nabi",
            "Isra and Miraj",
            "Shab-e-Barat",
            "Ramadan Begins",
            "Eid-ul-Fitr",
            "Day of Arafah",
            "Eid-ul-Adha"
    };

    int[] eventMonths = {
            0, 0, 2, 6, 7, 8, 9, 11, 11
    };

    int[] eventDays = {
            1, 10, 12, 27, 15, 1, 1, 9, 10
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_islamic_calendar);

        tvGregorianDate = findViewById(R.id.tvGregorianDate);
        tvHijriDate = findViewById(R.id.tvHijriDate);
        tvRamadanCountdown = findViewById(R.id.tvRamadanCountdown);
        eventsContainer = findViewById(R.id.eventsContainer);
        btnAddEvent = findViewById(R.id.btnAddEvent);

        preferences = getSharedPreferences(
                "DeenTrackCalendar", MODE_PRIVATE
        );

        showDates();
        showIslamicEvents();
        showCustomEvents();

        btnAddEvent.setOnClickListener(v -> addCustomEvent());
    }

    private void showDates() {

        Date today = new Date();

        SimpleDateFormat gregorianFormat =
                new SimpleDateFormat(
                        "EEEE, dd MMMM yyyy",
                        Locale.getDefault()
                );

        tvGregorianDate.setText(
                "Gregorian Date\n" +
                        gregorianFormat.format(today)
        );

        IslamicCalendar hijri = new IslamicCalendar();

        int day = hijri.get(IslamicCalendar.DAY_OF_MONTH);
        int month = hijri.get(IslamicCalendar.MONTH);
        int year = hijri.get(IslamicCalendar.YEAR);

        tvHijriDate.setText(
                "Hijri Date\n" + day + " " +
                        hijriMonths[month] + " " + year + " AH"
        );

        showRamadanCountdown(year, month, day);
    }

    private void showRamadanCountdown(
            int year, int month, int day) {

        try {

            IslamicCalendar nextRamadan = new IslamicCalendar();

            int targetYear = year;

            if (month > 8) {
                targetYear++;
            }

            nextRamadan.clear();
            nextRamadan.set(IslamicCalendar.YEAR, targetYear);
            nextRamadan.set(IslamicCalendar.MONTH, 8);
            nextRamadan.set(IslamicCalendar.DAY_OF_MONTH, 1);

            Calendar today = Calendar.getInstance();

            Calendar ramadanDate = Calendar.getInstance();
            ramadanDate.setTime(nextRamadan.getTime());

            long difference =
                    ramadanDate.getTimeInMillis() -
                            today.getTimeInMillis();

            long days = Math.max(
                    0,
                    (difference + 86400000L - 1) / 86400000L
            );

            tvRamadanCountdown.setText(
                    "Ramadan Countdown\n\n" +
                            days + " days until estimated Ramadan"
            );

        } catch (Exception e) {

            tvRamadanCountdown.setText(
                    "Ramadan Countdown\n\nDate calculation unavailable"
            );
        }
    }

    private void showIslamicEvents() {

        eventsContainer.removeAllViews();

        IslamicCalendar hijri = new IslamicCalendar();

        int currentYear = hijri.get(IslamicCalendar.YEAR);

        for (int i = 0; i < eventNames.length; i++) {

            IslamicCalendar eventDate = new IslamicCalendar();

            eventDate.clear();
            eventDate.set(IslamicCalendar.YEAR, currentYear);
            eventDate.set(IslamicCalendar.MONTH, eventMonths[i]);
            eventDate.set(
                    IslamicCalendar.DAY_OF_MONTH,
                    eventDays[i]
            );

            addEventCard(
                    eventNames[i],
                    eventDays[i] + " " +
                            hijriMonths[eventMonths[i]] + " " +
                            currentYear + " AH"
            );
        }
    }

    private void addCustomEvent() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    String date = String.format(
                            Locale.getDefault(),
                            "%04d-%02d-%02d",
                            year, month + 1, day
                    );

                    android.app.AlertDialog.Builder builder =
                            new android.app.AlertDialog.Builder(this);

                    builder.setTitle("Add Islamic Event");

                    android.widget.EditText input =
                            new android.widget.EditText(this);

                    input.setHint("Enter event name");
                    input.setSingleLine(true);

                    builder.setView(input);

                    builder.setPositiveButton(
                            "Save",
                            (d, which) -> {

                                String name = input.getText()
                                        .toString().trim();

                                if (name.isEmpty()) {
                                    Toast.makeText(
                                            this,
                                            "Please enter event name",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                    return;
                                }

                                saveCustomEvent(name, date);
                            }
                    );

                    builder.setNegativeButton("Cancel", null);
                    builder.show();

                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private void saveCustomEvent(String name, String date) {

        try {

            JSONArray events = new JSONArray(
                    preferences.getString("custom_events", "[]")
            );

            JSONObject event = new JSONObject();
            event.put("name", name);
            event.put("date", date);

            events.put(event);

            preferences.edit()
                    .putString("custom_events", events.toString())
                    .apply();

            showCustomEvents();

            Toast.makeText(
                    this,
                    "Event saved successfully",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showCustomEvents() {

        try {

            JSONArray events = new JSONArray(
                    preferences.getString("custom_events", "[]")
            );

            for (int i = 0; i < events.length(); i++) {

                JSONObject event = events.getJSONObject(i);

                String name = event.getString("name");
                String date = event.getString("date");

                addEventCard(name, date);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addEventCard(String name, String date) {

        TextView card = new TextView(this);

        card.setText("✦  " + name + "\n     " + date);

        card.setTextColor(
                android.graphics.Color.rgb(53, 28, 42)
        );

        card.setTextSize(16);
        card.setTypeface(null, android.graphics.Typeface.BOLD);

        card.setPadding(20, 18, 20, 18);

        android.graphics.drawable.GradientDrawable background =
                new android.graphics.drawable.GradientDrawable();

        background.setColor(
                android.graphics.Color.WHITE
        );

        background.setCornerRadius(18);

        background.setStroke(
                2,
                android.graphics.Color.rgb(190, 155, 85)
        );

        card.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 12);

        eventsContainer.addView(card, params);
    }
}
