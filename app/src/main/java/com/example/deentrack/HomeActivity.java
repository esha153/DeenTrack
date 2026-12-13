
package com.example.deentrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        LinearLayout cardSalah = findViewById(R.id.cardSalah);
        LinearLayout cardQuran = findViewById(R.id.cardQuran);
        LinearLayout cardAzkar = findViewById(R.id.cardAzkar);
        LinearLayout cardProgress = findViewById(R.id.cardProgress);

        // Open Salah Tracker
        cardSalah.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HomeActivity.this,
                    SalahActivity.class
            );
            startActivity(intent);
        });

        // Temporary messages for remaining features
        cardQuran.setOnClickListener(v ->
                showMessage("Quran Tracker coming next!")
        );

        cardAzkar.setOnClickListener(v ->
                showMessage("Azkar & Duas coming next!")
        );

        cardProgress.setOnClickListener(v ->
                showMessage("My Progress coming next!")
        );
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
