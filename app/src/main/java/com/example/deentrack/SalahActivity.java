
package com.example.deentrack;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SalahActivity extends AppCompatActivity {

    CheckBox cbFajr, cbDhuhr, cbAsr, cbMaghrib, cbIsha;
    TextView tvSalahProgress, tvSalahDate;
    ProgressBar salahProgressBar;

    android.content.SharedPreferences preferences;

    CheckBox[] prayerBoxes;
    String[] prayerNames = {
            "Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"
    };

    String today;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_salah);

        cbFajr = findViewById(R.id.cbFajr);
        cbDhuhr = findViewById(R.id.cbDhuhr);
        cbAsr = findViewById(R.id.cbAsr);
        cbMaghrib = findViewById(R.id.cbMaghrib);
        cbIsha = findViewById(R.id.cbIsha);

        tvSalahProgress = findViewById(R.id.tvSalahProgress);
        tvSalahDate = findViewById(R.id.tvSalahDate);
        salahProgressBar = findViewById(R.id.salahProgressBar);

        preferences = getSharedPreferences(
                "DeenTrackSalah", MODE_PRIVATE
        );

        prayerBoxes = new CheckBox[]{
                cbFajr, cbDhuhr, cbAsr, cbMaghrib, cbIsha
        };

        today = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.getDefault()
        ).format(new Date());

        tvSalahDate.setText(new SimpleDateFormat(
                "EEEE, dd MMMM yyyy", Locale.getDefault()
        ).format(new Date()));

        prepareToday();
        loadToday();

        for (int i = 0; i < prayerBoxes.length; i++) {
            final int index = i;

            prayerBoxes[i].setOnCheckedChangeListener(
                    (buttonView, isChecked) -> {
                        preferences.edit()
                                .putBoolean("prayer_" + index, isChecked)
                                .apply();

                        saveTodayHistory();
                        updateProgress();
                    }
            );
        }

        updateProgress();
    }

    private void prepareToday() {

        String savedDate = preferences.getString("date", "");

        if (!savedDate.isEmpty() && !savedDate.equals(today)) {
            // Save previous day's record before resetting.
            saveHistoryForDate(savedDate);
        }

        if (!savedDate.equals(today)) {
            preferences.edit()
                    .putString("date", today)
                    .putBoolean("prayer_0", false)
                    .putBoolean("prayer_1", false)
                    .putBoolean("prayer_2", false)
                    .putBoolean("prayer_3", false)
                    .putBoolean("prayer_4", false)
                    .apply();
        }
    }

    private void loadToday() {
        for (int i = 0; i < prayerBoxes.length; i++) {
            boolean completed = preferences.getBoolean(
                    "prayer_" + i, false
            );
            prayerBoxes[i].setChecked(completed);
        }
    }

    private void saveTodayHistory() {
        saveHistoryForDate(today);
    }

    private void saveHistoryForDate(String date) {

        try {
            JSONArray history = new JSONArray();

            String oldHistory = preferences.getString(
                    "salah_history", "[]"
            );

            JSONArray existing = new JSONArray(oldHistory);

            // Keep existing records except the date being updated.
            for (int i = 0; i < existing.length(); i++) {
                JSONObject item = existing.getJSONObject(i);

                if (!item.getString("date").equals(date)) {
                    history.put(item);
                }
            }

            JSONObject record = new JSONObject();
            record.put("date", date);

            int completed = 0;

            for (int i = 0; i < 5; i++) {

                boolean status;

                if (date.equals(today)) {
                    status = preferences.getBoolean(
                            "prayer_" + i, false
                    );
                } else {
                    status = preferences.getBoolean(
                            "prayer_" + i, false
                    );
                }

                record.put("prayer_" + i, status);

                if (status) {
                    completed++;
                }
            }

            record.put("completed", completed);
            history.put(record);

            preferences.edit()
                    .putString("salah_history", history.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateProgress() {

        int completed = 0;

        for (CheckBox box : prayerBoxes) {
            if (box.isChecked()) {
                completed++;
            }
        }

        int percentage = (completed * 100) / 5;

        salahProgressBar.setProgress(percentage);

        tvSalahProgress.setText(
                completed + " out of 5 prayers completed (" +
                        percentage + "%)"
        );
    }
}
