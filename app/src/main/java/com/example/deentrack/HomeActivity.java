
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
        LinearLayout cardCompleteQuran = findViewById(R.id.cardCompleteQuran);
        LinearLayout cardQibla = findViewById(R.id.cardQibla);
        LinearLayout cardCalendar = findViewById(R.id.cardCalendar);

        cardSalah.setOnClickListener(v ->
                startActivity(new Intent(this, SalahActivity.class)));

        cardPrayerTimes.setOnClickListener(v ->
                startActivity(new Intent(this, PrayerTimesActivity.class)));

        cardQuran.setOnClickListener(v ->
                startActivity(new Intent(this, QuranActivity.class)));

        cardAzkar.setOnClickListener(v ->
                startActivity(new Intent(this, AzkarActivity.class)));

        cardProgress.setOnClickListener(v ->
                startActivity(new Intent(this, ProgressActivity.class)));

        cardGoodDeeds.setOnClickListener(v ->
                startActivity(new Intent(this, GoodDeedsActivity.class)));

        cardQuiz.setOnClickListener(v ->
                startActivity(new Intent(this, QuizActivity.class)));

        cardChallenge.setOnClickListener(v ->
                startActivity(new Intent(this, ChallengeActivity.class)));

        cardReminder.setOnClickListener(v ->
                startActivity(new Intent(this, ReminderActivity.class)));

        cardCompleteQuran.setOnClickListener(v ->
                startActivity(new Intent(this, CompleteQuranActivity.class)));

        cardQibla.setOnClickListener(v ->
                startActivity(new Intent(this, QiblaActivity.class)));

        cardCalendar.setOnClickListener(v ->
                startActivity(new Intent(this, IslamicCalendarActivity.class)));
    }
}
