package com.example.deentrack;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class QuranActivity extends AppCompatActivity {

    private EditText etSurah, etStartAyat, etEndAyat;
    private TextView tvReadingHistory;

    private SharedPreferences preferences;
    private JSONArray readingRecords;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quran);

        etSurah = findViewById(R.id.etSurah);
        etStartAyat = findViewById(R.id.etStartAyat);
        etEndAyat = findViewById(R.id.etEndAyat);

        Button btnSaveReading = findViewById(R.id.btnSaveReading);
        tvReadingHistory = findViewById(R.id.tvReadingHistory);

        preferences = getSharedPreferences(
                "DeenTrackQuran", MODE_PRIVATE
        );

        loadReadingHistory();

        btnSaveReading.setOnClickListener(v -> saveReading());
    }

    private void saveReading() {

        String surah = etSurah.getText().toString().trim();
        String start = etStartAyat.getText().toString().trim();
        String end = etEndAyat.getText().toString().trim();

        if (surah.isEmpty()) {
            etSurah.setError("Enter Surah name");
            etSurah.requestFocus();
            return;
        }

        if (start.isEmpty()) {
            etStartAyat.setError("Enter starting Ayat");
            etStartAyat.requestFocus();
            return;
        }

        if (end.isEmpty()) {
            etEndAyat.setError("Enter ending Ayat");
            etEndAyat.requestFocus();
            return;
        }

        try {
            int startAyat = Integer.parseInt(start);
            int endAyat = Integer.parseInt(end);

            if (startAyat < 1 || endAyat < startAyat) {
                etEndAyat.setError("Enter a valid Ayat range");
                etEndAyat.requestFocus();
                return;
            }

            String date = new SimpleDateFormat(
                    "dd MMM yyyy", Locale.getDefault()
            ).format(new Date());

            JSONObject record = new JSONObject();

            record.put("surah", surah);
            record.put("start", startAyat);
            record.put("end", endAyat);
            record.put("date", date);

            readingRecords.put(record);

            preferences.edit()
                    .putString("reading_history", readingRecords.toString())
                    .apply();

            Toast.makeText(
                    this,
                    "Quran reading saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            etSurah.setText("");
            etStartAyat.setText("");
            etEndAyat.setText("");

            displayReadingHistory();

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Unable to save reading",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void loadReadingHistory() {

        String savedData = preferences.getString(
                "reading_history", "[]"
        );

        try {
            readingRecords = new JSONArray(savedData);
        } catch (Exception e) {
            readingRecords = new JSONArray();
        }

        displayReadingHistory();
    }

    private void displayReadingHistory() {

        if (readingRecords.length() == 0) {
            tvReadingHistory.setText("No reading records yet.");
            return;
        }

        StringBuilder history = new StringBuilder();

        for (int i = readingRecords.length() - 1; i >= 0; i--) {

            try {
                JSONObject record = readingRecords.getJSONObject(i);

                history.append("Surah: ")
                        .append(record.getString("surah"))
                        .append("\n");

                history.append("Ayat: ")
                        .append(record.getInt("start"))
                        .append(" - ")
                        .append(record.getInt("end"))
                        .append("\n");

                history.append("Date: ")
                        .append(record.getString("date"))
                        .append("\n\n");

            } catch (Exception e) {
                // Skip invalid records
            }
        }

        tvReadingHistory.setText(history.toString());
    }
}
