
package com.example.deentrack;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class ProgressActivity extends AppCompatActivity {

    TextView tvSalahSummary;
    TextView tvQuranSummary;
    TextView tvAzkarSummary;
    TextView tvWeeklySalah;
    TextView tvMonthlySalah;
    TextView tvQuranAnalytics;
    TextView tvConsistency;

    android.content.SharedPreferences salahPrefs;
    android.content.SharedPreferences quranPrefs;
    android.content.SharedPreferences azkarPrefs;

    SimpleDateFormat dateFormat =
            new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        tvSalahSummary = findViewById(R.id.tvSalahSummary);
        tvQuranSummary = findViewById(R.id.tvQuranSummary);
        tvAzkarSummary = findViewById(R.id.tvAzkarSummary);
        tvWeeklySalah = findViewById(R.id.tvWeeklySalah);
        tvMonthlySalah = findViewById(R.id.tvMonthlySalah);
        tvQuranAnalytics = findViewById(R.id.tvQuranAnalytics);
        tvConsistency = findViewById(R.id.tvConsistency);

        salahPrefs = getSharedPreferences(
                "DeenTrackSalah", MODE_PRIVATE
        );

        quranPrefs = getSharedPreferences(
                "DeenTrackQuran", MODE_PRIVATE
        );

        azkarPrefs = getSharedPreferences(
                "DeenTrackAzkar", MODE_PRIVATE
        );

        loadProgress();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProgress();
    }

    private void loadProgress() {

        HashMap<String, Integer> salahHistory = getSalahHistory();

        Calendar today = Calendar.getInstance();

        String todayDate = dateFormat.format(today.getTime());

        // Daily Salah
        int dailyCompleted = getTodaySalahCount();

        int dailyPercentage = (dailyCompleted * 100) / 5;

        tvSalahSummary.setText(
                "Today's Salah\n\n" +
                        dailyCompleted + " / 5 Prayers Completed\n" +
                        "Completion: " + dailyPercentage + "%"
        );

        // Weekly Salah - Last 7 days
        int weeklyCompleted = 0;

        Calendar weekStart = (Calendar) today.clone();
        weekStart.add(Calendar.DAY_OF_YEAR, -6);

        for (int i = 0; i < 7; i++) {

            String date = dateFormat.format(weekStart.getTime());

            if (date.equals(todayDate)) {
                weeklyCompleted += dailyCompleted;
            } else {
                weeklyCompleted += salahHistory.containsKey(date)
                        ? salahHistory.get(date) : 0;
            }

            weekStart.add(Calendar.DAY_OF_YEAR, 1);
        }

        int weeklyPercentage = (weeklyCompleted * 100) / 35;

        tvWeeklySalah.setText(
                "Last 7 Days\n\n" +
                        weeklyCompleted + " / 35 Prayers Completed\n" +
                        "Weekly Performance: " + weeklyPercentage + "%"
        );

        // Monthly Salah
        Calendar monthStart = (Calendar) today.clone();
        monthStart.set(Calendar.DAY_OF_MONTH, 1);

        int daysPassed = today.get(Calendar.DAY_OF_MONTH);
        int monthlyCompleted = 0;

        for (int i = 0; i < daysPassed; i++) {

            String date = dateFormat.format(monthStart.getTime());

            if (date.equals(todayDate)) {
                monthlyCompleted += dailyCompleted;
            } else {
                monthlyCompleted += salahHistory.containsKey(date)
                        ? salahHistory.get(date) : 0;
            }

            monthStart.add(Calendar.DAY_OF_MONTH, 1);
        }

        int possiblePrayers = daysPassed * 5;
        int monthlyPercentage = possiblePrayers == 0 ? 0 :
                (monthlyCompleted * 100) / possiblePrayers;

        tvMonthlySalah.setText(
                "Current Month\n\n" +
                        monthlyCompleted + " / " + possiblePrayers +
                        " Prayers Completed\n" +
                        "Monthly Performance: " + monthlyPercentage + "%"
        );

        // Quran Analytics
        loadQuranAnalytics();

        // Total Tasbeeh
        int tasbeehCount = azkarPrefs.getInt(
                "tasbeeh_count", 0
        );

        tvAzkarSummary.setText(
                "Total Tasbeeh\n\n" +
                        tasbeehCount + " Times"
        );

        // Overall consistency based on Salah completion
        int consistency = (dailyPercentage +
                weeklyPercentage + monthlyPercentage) / 3;

        tvConsistency.setText(
                "DeenTrack Consistency\n\n" +
                        consistency + "%\n\n" +
                        getConsistencyMessage(consistency)
        );
    }

    private HashMap<String, Integer> getSalahHistory() {

        HashMap<String, Integer> historyMap = new HashMap<>();

        try {

            JSONArray history = new JSONArray(
                    salahPrefs.getString("salah_history", "[]")
            );

            for (int i = 0; i < history.length(); i++) {

                JSONObject record = history.getJSONObject(i);

                String date = record.getString("date");

                int completed = record.optInt("completed", 0);

                historyMap.put(date, completed);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return historyMap;
    }

    private int getTodaySalahCount() {

        String savedDate = salahPrefs.getString("date", "");

        String today = dateFormat.format(new Date());

        if (!today.equals(savedDate)) {
            return 0;
        }

        int count = 0;

        for (int i = 0; i < 5; i++) {

            if (salahPrefs.getBoolean("prayer_" + i, false)) {
                count++;
            }
        }

        return count;
    }

    private void loadQuranAnalytics() {

        try {

            JSONArray history = new JSONArray(
                    quranPrefs.getString("reading_history", "[]")
            );

            int totalReadings = history.length();
            int weeklyReadings = 0;
            int monthlyReadings = 0;

            Calendar today = Calendar.getInstance();

            Calendar weekStart = (Calendar) today.clone();
            weekStart.add(Calendar.DAY_OF_YEAR, -6);
            weekStart.set(Calendar.HOUR_OF_DAY, 0);
            weekStart.set(Calendar.MINUTE, 0);
            weekStart.set(Calendar.SECOND, 0);
            weekStart.set(Calendar.MILLISECOND, 0);

            Calendar monthStart = (Calendar) today.clone();
            monthStart.set(Calendar.DAY_OF_MONTH, 1);
            monthStart.set(Calendar.HOUR_OF_DAY, 0);
            monthStart.set(Calendar.MINUTE, 0);
            monthStart.set(Calendar.SECOND, 0);
            monthStart.set(Calendar.MILLISECOND, 0);

            for (int i = 0; i < history.length(); i++) {

                JSONObject record = history.getJSONObject(i);

                String dateString = record.optString("date", "");

                try {

                    SimpleDateFormat quranDateFormat =
                            new SimpleDateFormat(
                                    "dd MMM yyyy",
                                    Locale.getDefault()
                            );

                    quranDateFormat.setLenient(false);

                    Date readingDate =
                            quranDateFormat.parse(dateString);

                    if (readingDate != null) {

                        if (!readingDate.before(weekStart.getTime())) {
                            weeklyReadings++;
                        }

                        if (!readingDate.before(monthStart.getTime())) {
                            monthlyReadings++;
                        }
                    }

                } catch (Exception ignored) {
                }
            }

            tvQuranSummary.setText(
                    "Quran Reading\n\n" +
                            "Total Reading Records: " + totalReadings
            );

            tvQuranAnalytics.setText(
                    "Quran Reading Analytics\n\n" +
                            "Last 7 Days: " + weeklyReadings + " Records\n\n" +
                            "Current Month: " + monthlyReadings + " Records"
            );

        } catch (Exception e) {

            tvQuranSummary.setText(
                    "Quran Reading\n\nNo reading records available."
            );

            tvQuranAnalytics.setText(
                    "Quran Reading Analytics\n\nNo data available."
            );
        }
    }

    private String getConsistencyMessage(int percentage) {

        if (percentage >= 90) {
            return "Excellent! Keep maintaining your consistency.";
        } else if (percentage >= 70) {
            return "Very Good! Keep improving your daily routine.";
        } else if (percentage >= 40) {
            return "Good effort! Try to stay more consistent.";
        } else {
            return "Every small step matters. Keep going!";
        }
    }
}
