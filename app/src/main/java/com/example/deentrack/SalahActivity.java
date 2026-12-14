
package com.example.deentrack;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;

public class SalahActivity extends AppCompatActivity {

    private CheckBox cbFajr, cbDhuhr, cbAsr, cbMaghrib, cbIsha;
    private TextView tvSalahProgress, tvSalahDate;
    private ProgressBar salahProgressBar;

    private android.content.SharedPreferences preferences;
    private CheckBox[] prayerBoxes;

    private String today;
    private boolean isLoadingCloud = false;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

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
                "DeenTrackSalah",
                MODE_PRIVATE
        );

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        prayerBoxes = new CheckBox[]{
                cbFajr, cbDhuhr, cbAsr, cbMaghrib, cbIsha
        };

        today = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(new Date());

        tvSalahDate.setText(new SimpleDateFormat(
                "EEEE, dd MMMM yyyy",
                Locale.getDefault()
        ).format(new Date()));

        prepareToday();
        loadToday();
        updateProgress();

        for (int i = 0; i < prayerBoxes.length; i++) {

            final int index = i;

            prayerBoxes[i].setOnCheckedChangeListener(
                    (buttonView, isChecked) -> {

                        if (isLoadingCloud) {
                            return;
                        }

                        preferences.edit()
                                .putBoolean("prayer_" + index, isChecked)
                                .apply();

                        saveTodayHistory();
                        updateProgress();
                        saveToFirebase();
                    }
            );
        }

        loadFromFirebase();
    }

    private void prepareToday() {

        String savedDate = preferences.getString("date", "");

        if (!savedDate.isEmpty() && !savedDate.equals(today)) {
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
                    "prayer_" + i,
                    false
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

            JSONArray existing = new JSONArray(
                    preferences.getString("salah_history", "[]")
            );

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

                boolean status = preferences.getBoolean(
                        "prayer_" + i,
                        false
                );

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

    private void saveToFirebase() {

        if (mAuth.getCurrentUser() == null) {
            return;
        }

        String uid = mAuth.getCurrentUser().getUid();

        Map<String, Object> record = new HashMap<>();

        record.put("date", today);

        int completed = 0;

        for (int i = 0; i < 5; i++) {

            boolean status = prayerBoxes[i].isChecked();

            record.put("prayer_" + i, status);

            if (status) {
                completed++;
            }
        }

        record.put("completed", completed);
        record.put("updatedAt", FieldValue.serverTimestamp());

        db.collection("users")
                .document(uid)
                .collection("salah_records")
                .document(today)
                .set(record)
                .addOnFailureListener(e ->
                        android.util.Log.e(
                                "SalahFirebase",
                                "Save failed: " + e.getMessage()
                        )
                );
    }

    private void loadFromFirebase() {

        if (mAuth.getCurrentUser() == null) {
            return;
        }

        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .collection("salah_records")
                .document(today)
                .get()
                .addOnSuccessListener(document -> {

                    if (!document.exists()) {
                        return;
                    }

                    isLoadingCloud = true;

                    for (int i = 0; i < 5; i++) {

                        boolean completed = Boolean.TRUE.equals(
                                document.getBoolean("prayer_" + i)
                        );

                        preferences.edit()
                                .putBoolean("prayer_" + i, completed)
                                .apply();

                        prayerBoxes[i].setChecked(completed);
                    }

                    isLoadingCloud = false;

                    saveTodayHistory();
                    updateProgress();
                })
                .addOnFailureListener(e ->
                        android.util.Log.e(
                                "SalahFirebase",
                                "Load failed: " + e.getMessage()
                        )
                );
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
