
package com.example.deentrack;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AzkarActivity extends AppCompatActivity {

    private TextView tvCount;
    private int count = 0;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_azkar);

        tvCount = findViewById(R.id.tvCount);
        Button btnCount = findViewById(R.id.btnCount);
        Button btnReset = findViewById(R.id.btnReset);

        preferences = getSharedPreferences(
                "DeenTrackAzkar", MODE_PRIVATE
        );

        count = preferences.getInt("tasbeeh_count", 0);
        updateCount();

        btnCount.setOnClickListener(v -> {
            count++;
            saveCount();
            updateCount();
        });

        btnReset.setOnClickListener(v -> {
            count = 0;
            saveCount();
            updateCount();
        });
    }

    private void updateCount() {
        tvCount.setText(String.valueOf(count));
    }

    private void saveCount() {
        preferences.edit()
                .putInt("tasbeeh_count", count)
                .apply();
    }
}
