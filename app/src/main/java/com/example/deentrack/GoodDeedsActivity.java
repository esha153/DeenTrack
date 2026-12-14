
package com.example.deentrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class GoodDeedsActivity extends AppCompatActivity {

    EditText etGoodDeed;
    Button btnSaveDeed;
    TextView tvDeedHistory;

    android.content.SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_good_deeds);

        etGoodDeed = findViewById(R.id.etGoodDeed);
        btnSaveDeed = findViewById(R.id.btnSaveDeed);
        tvDeedHistory = findViewById(R.id.tvDeedHistory);

        preferences = getSharedPreferences("DeenTrackGoodDeeds", MODE_PRIVATE);

        loadDeeds();

        btnSaveDeed.setOnClickListener(v -> saveDeed());
    }

    private void saveDeed() {

        String deed = etGoodDeed.getText().toString().trim();

        if (deed.isEmpty()) {
            etGoodDeed.setError("Please write a good deed");
            return;
        }

        try {
            String oldData = preferences.getString("deed_history", "[]");
            JSONArray deeds = new JSONArray(oldData);

            String date = new SimpleDateFormat(
                    "dd MMM yyyy",
                    Locale.getDefault()
            ).format(new Date());

            String entry = date + "\n" + deed;

            deeds.put(entry);

            preferences.edit()
                    .putString("deed_history", deeds.toString())
                    .apply();

            etGoodDeed.setText("");

            loadDeeds();

            Toast.makeText(
                    this,
                    "Good deed saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (JSONException e) {
            Toast.makeText(this, "Unable to save deed", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadDeeds() {

        String data = preferences.getString("deed_history", "[]");

        try {
            JSONArray deeds = new JSONArray(data);

            StringBuilder history = new StringBuilder();

            for (int i = deeds.length() - 1; i >= 0; i--) {
                history.append("✦  ")
                        .append(deeds.getString(i))
                        .append("\n\n");
            }

            if (history.length() == 0) {
                tvDeedHistory.setText("Your saved good deeds will appear here.");
            } else {
                tvDeedHistory.setText(history.toString().trim());
            }

        } catch (JSONException e) {
            tvDeedHistory.setText("Unable to load deed history.");
        }
    }
}
