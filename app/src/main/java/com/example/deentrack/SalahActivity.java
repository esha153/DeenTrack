
package com.example.deentrack;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SalahActivity extends AppCompatActivity {

    private CheckBox cbFajr, cbDhuhr, cbAsr, cbMaghrib, cbIsha;
    private TextView tvSalahProgress;
    private ProgressBar salahProgressBar;

    private SharedPreferences preferences;

    private CheckBox[] prayerBoxes;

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
        salahProgressBar = findViewById(R.id.salahProgressBar);

        TextView tvSalahDate = findViewById(R.id.tvSalahDate);

        String today = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.getDefault()
        ).format(new Date());

        tvSalahDate.setText("Prayer Record: " + today);

        preferences = getSharedPreferences(
                "DeenTrackSalah", MODE_PRIVATE
        );

        prayerBoxes = new CheckBox[]{
                cbFajr, cbDhuhr, cbAsr, cbMaghrib, cbIsha
        };

        String savedDate = preferences.getString("date", "");

        if (!today.equals(savedDate)) {
            preferences.edit().clear().putString("date", today).apply();
        }

        loadPrayerStatus();

        for (int i = 0; i < prayerBoxes.length; i++) {

            final int index = i;

            prayerBoxes[i].setOnCheckedChangeListener(
                    (buttonView, isChecked) -> {

                        preferences.edit()
                                .putBoolean("prayer_" + index, isChecked)
                                .apply();

                        updateProgress();
                    }
            );
        }

        updateProgress();
    }

    private void loadPrayerStatus() {

        for (int i = 0; i < prayerBoxes.length; i++) {

            boolean isChecked = preferences.getBoolean(
                    "prayer_" + i, false
            );

            prayerBoxes[i].setChecked(isChecked);
        }
    }

    private void updateProgress() {

        int completed = 0;

        for (CheckBox prayer : prayerBoxes) {
            if (prayer.isChecked()) {
                completed++;
            }
        }

        salahProgressBar.setProgress(completed);

        tvSalahProgress.setText(
                completed + " out of 5 prayers completed"
        );
    }
}
