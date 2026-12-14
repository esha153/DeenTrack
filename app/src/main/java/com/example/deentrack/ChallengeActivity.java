
package com.example.deentrack;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ChallengeActivity extends AppCompatActivity {

    LinearLayout challengeList;
    TextView tvChallengeProgress;
    ProgressBar challengeProgressBar;
    Button btnResetChallenge;

    android.content.SharedPreferences preferences;

    String[] challenges = {
            "Perform all five daily prayers",
            "Read Quran for at least 10 minutes",
            "Recite morning or evening Azkar",
            "Read translation of 5 Quranic verses",
            "Make Dua for your parents",
            "Give charity, even a small amount",
            "Read one Hadith with understanding",
            "Avoid backbiting and negative speech",
            "Help someone without expecting anything",
            "Recite Durood Sharif 100 times",
            "Learn one new Islamic fact",
            "Make sincere Tawbah and Istighfar",
            "Read Surah Al-Mulk",
            "Offer extra voluntary prayer",
            "Remember Allah after every prayer",
            "Read Quran with translation",
            "Visit or call a family member",
            "Share beneficial Islamic knowledge",
            "Practice patience throughout the day",
            "Make Dua for the Ummah",
            "Wake up for Fajr on time",
            "Avoid wasting time on social media",
            "Memorize a short Quranic verse",
            "Read about the life of Prophet Muhammad ﷺ",
            "Perform an act of kindness",
            "Express gratitude to Allah",
            "Help with household responsibilities",
            "Spend time in sincere reflection",
            "Forgive someone and avoid grudges",
            "Review your spiritual progress"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenge);

        challengeList = findViewById(R.id.challengeList);
        tvChallengeProgress = findViewById(R.id.tvChallengeProgress);
        challengeProgressBar = findViewById(R.id.challengeProgressBar);
        btnResetChallenge = findViewById(R.id.btnResetChallenge);

        preferences = getSharedPreferences("DeenTrackChallenge", MODE_PRIVATE);

        createChallengeList();
        updateProgress();

        btnResetChallenge.setOnClickListener(v -> {
            preferences.edit().clear().apply();
            createChallengeList();
            updateProgress();
            Toast.makeText(this, "Challenge reset successfully",
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void createChallengeList() {

        challengeList.removeAllViews();

        for (int i = 0; i < challenges.length; i++) {

            final int index = i;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(15, 14, 15, 14);

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            cardParams.setMargins(0, 0, 0, 12);
            card.setLayoutParams(cardParams);
            card.setBackgroundResource(R.drawable.bg_card);
            card.setElevation(2);

            TextView day = new TextView(this);
            day.setText("Day " + (i + 1));
            day.setTextColor(getColor(R.color.gold));
            day.setTextSize(14);
            day.setTypeface(null, Typeface.BOLD);

            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(challenges[i]);
            checkBox.setTextColor(getColor(R.color.navy));
            checkBox.setTextSize(14);
            checkBox.setPadding(10, 5, 5, 5);
            checkBox.setButtonTintList(
                    android.content.res.ColorStateList.valueOf(
                            getColor(R.color.gold)
                    )
            );

            checkBox.setChecked(
                    preferences.getBoolean("day_" + i, false)
            );

            LinearLayout.LayoutParams dayParams =
                    new LinearLayout.LayoutParams(65,
                            LinearLayout.LayoutParams.WRAP_CONTENT);

            card.addView(day, dayParams);

            card.addView(checkBox, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1
            ));

            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                preferences.edit()
                        .putBoolean("day_" + index, isChecked)
                        .apply();

                updateProgress();
            });

            challengeList.addView(card);
        }
    }

    private void updateProgress() {

        int completed = 0;

        for (int i = 0; i < challenges.length; i++) {
            if (preferences.getBoolean("day_" + i, false)) {
                completed++;
            }
        }

        tvChallengeProgress.setText(
                completed + " / 30 Days Completed"
        );

        challengeProgressBar.setProgress(completed);
    }
}
