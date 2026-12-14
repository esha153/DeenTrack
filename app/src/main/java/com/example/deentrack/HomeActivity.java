
package com.example.deentrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        LinearLayout cardSalah = findViewById(R.id.cardSalah);
        LinearLayout cardPrayerTimes = findViewById(R.id.cardPrayerTimes);
        LinearLayout cardQuran = findViewById(R.id.cardQuran);
        LinearLayout cardAzkar = findViewById(R.id.cardAzkar);
        LinearLayout cardProgress = findViewById(R.id.cardProgress);
        LinearLayout cardGoodDeeds = findViewById(R.id.cardGoodDeeds);
        LinearLayout cardQuiz = findViewById(R.id.cardQuiz);
        LinearLayout cardChallenge = findViewById(R.id.cardChallenge);
        LinearLayout cardReminder = findViewById(R.id.cardReminder);

        cardSalah.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, SalahActivity.class)));

        cardPrayerTimes.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, PrayerTimesActivity.class)));

        cardQuran.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, QuranActivity.class)));

        cardAzkar.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, AzkarActivity.class)));

        cardProgress.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ProgressActivity.class)));

        cardGoodDeeds.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, GoodDeedsActivity.class)));

        cardQuiz.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, QuizActivity.class)));

        cardChallenge.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ChallengeActivity.class)));

        cardReminder.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ReminderActivity.class)));
        LinearLayout cardCompleteQuran = findViewById(R.id.cardCompleteQuran);

        cardCompleteQuran.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, CompleteQuranActivity.class)));
        LinearLayout cardQibla = findViewById(R.id.cardQibla);

        cardQibla.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, QiblaActivity.class)));
    }



}
