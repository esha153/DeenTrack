package com.example.deentrack;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

public class ProgressActivity extends AppCompatActivity {

    private TextView tvSalahSummary;
    private TextView tvQuranSummary;
    private TextView tvAzkarSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        tvSalahSummary = findViewById(R.id.tvSalahSummary);
        tvQuranSummary = findViewById(R.id.tvQuranSummary);
        tvAzkarSummary = findViewById(R.id.tvAzkarSummary);

        loadProgress();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (tvSalahSummary != null) {
            loadProgress();
        }
    }

    private void loadProgress() {

        // Salah Progress
        SharedPreferences salahPrefs =
                getSharedPreferences("DeenTrackSalah", MODE_PRIVATE);

        int salahCompleted = 0;

        String today = new java.text.SimpleDateFormat(
                "yyyy-MM-dd",
                java.util.Locale.getDefault()
        ).format(new java.util.Date());

        String savedDate = salahPrefs.getString("date", "");

        if (today.equals(savedDate)) {
            for (int i = 0; i < 5; i++) {
                if (salahPrefs.getBoolean("prayer_" + i, false)) {
                    salahCompleted++;
                }
            }
        }

        tvSalahSummary.setText(
                "Salah Completed: " + salahCompleted + " / 5"
        );

        // Quran Progress
        SharedPreferences quranPrefs =
                getSharedPreferences("DeenTrackQuran", MODE_PRIVATE);

        String savedData = quranPrefs.getString(
                "reading_history", "[]"
        );

        int quranRecords = 0;

        try {
            JSONArray records = new JSONArray(savedData);
            quranRecords = records.length();
        } catch (Exception e) {
            quranRecords = 0;
        }

        tvQuranSummary.setText(
                "Quran Reading Records: " + quranRecords
        );

        // Azkar Progress
        SharedPreferences azkarPrefs =
                getSharedPreferences("DeenTrackAzkar", MODE_PRIVATE);

        int tasbeehCount = azkarPrefs.getInt(
                "tasbeeh_count", 0
        );

        tvAzkarSummary.setText(
                "Tasbeeh Count: " + tasbeehCount
        );
    }
}
