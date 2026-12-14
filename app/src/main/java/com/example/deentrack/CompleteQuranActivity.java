package com.example.deentrack;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class CompleteQuranActivity extends AppCompatActivity {

    private Button btnJuz, btnSurah, btnOpenQuran;
    private Button btnPlayAudio, btnPauseAudio, btnStopAudio;

    private Spinner spinnerQuran;
    private TextView tvQuranStatus, tvAudioStatus;
    private ProgressBar progressQuran;
    private LinearLayout llAyahs;

    private boolean juzMode = true;

    private final ArrayList<String> selections = new ArrayList<>();

    private MediaPlayer mediaPlayer;
    private boolean audioPrepared = false;
    private boolean audioCompleted = false;
    private int currentAudioSurah = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complete_quran);

        btnJuz = findViewById(R.id.btnJuz);
        btnSurah = findViewById(R.id.btnSurah);
        btnOpenQuran = findViewById(R.id.btnOpenQuran);

        spinnerQuran = findViewById(R.id.spinnerQuran);
        tvQuranStatus = findViewById(R.id.tvQuranStatus);
        progressQuran = findViewById(R.id.progressQuran);
        llAyahs = findViewById(R.id.llAyahs);

        btnPlayAudio = findViewById(R.id.btnPlayAudio);
        btnPauseAudio = findViewById(R.id.btnPauseAudio);
        btnStopAudio = findViewById(R.id.btnStopAudio);
        tvAudioStatus = findViewById(R.id.tvAudioStatus);

        setJuzList();

        btnJuz.setOnClickListener(v -> {
            stopAudio();
            juzMode = true;
            setJuzList();
            updateTabs();
        });

        btnSurah.setOnClickListener(v -> {
            stopAudio();
            juzMode = false;
            setSurahList();
            updateTabs();
        });

        btnOpenQuran.setOnClickListener(v -> {
            int selected = spinnerQuran.getSelectedItemPosition() + 1;
            loadQuran(selected);
        });

        btnPlayAudio.setOnClickListener(v -> playAudio());

        btnPauseAudio.setOnClickListener(v -> pauseAudio());

        btnStopAudio.setOnClickListener(v -> stopAudio());
    }

    private void setJuzList() {
        selections.clear();

        for (int i = 1; i <= 30; i++) {
            selections.add("Para " + i);
        }

        setSpinner();
    }

    private void setSurahList() {
        selections.clear();

        for (int i = 1; i <= 114; i++) {
            selections.add("Surah " + i);
        }

        setSpinner();
    }

    private void setSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                selections
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerQuran.setAdapter(adapter);
    }

    private void updateTabs() {
        if (juzMode) {
            btnJuz.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.rgb(20, 36, 58)
                    )
            );

            btnJuz.setTextColor(Color.WHITE);

            btnSurah.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.rgb(233, 223, 200)
                    )
            );

            btnSurah.setTextColor(Color.rgb(20, 36, 58));

        } else {
            btnSurah.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.rgb(20, 36, 58)
                    )
            );

            btnSurah.setTextColor(Color.WHITE);

            btnJuz.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.rgb(233, 223, 200)
                    )
            );

            btnJuz.setTextColor(Color.rgb(20, 36, 58));
        }

        llAyahs.removeAllViews();

        tvQuranStatus.setText(
                "Select a " + (juzMode ? "Para" : "Surah")
        );
    }

    private void loadQuran(int number) {

        progressQuran.setVisibility(View.VISIBLE);
        btnOpenQuran.setEnabled(false);
        llAyahs.removeAllViews();

        tvQuranStatus.setText("Loading Quran...");

        new Thread(() -> {

            try {
                String type = juzMode ? "juz" : "surah";

                String arabicUrl =
                        "https://api.alquran.cloud/v1/"
                                + type + "/" + number + "/quran-uthmani";

                String urduUrl =
                        "https://api.alquran.cloud/v1/"
                                + type + "/" + number + "/ur.jalandhry";

                JSONObject arabicRoot = getJson(arabicUrl);
                JSONObject urduRoot = getJson(urduUrl);

                JSONObject arabicData =
                        arabicRoot.getJSONObject("data");

                JSONObject urduData =
                        urduRoot.getJSONObject("data");

                JSONArray arabicAyahs =
                        arabicData.getJSONArray("ayahs");

                JSONArray urduAyahs =
                        urduData.getJSONArray("ayahs");

                if (arabicAyahs.length() != urduAyahs.length()) {
                    throw new Exception("Quran data mismatch");
                }

                runOnUiThread(() -> {

                    try {
                        for (int i = 0; i < arabicAyahs.length(); i++) {

                            JSONObject arabic =
                                    arabicAyahs.getJSONObject(i);

                            JSONObject urdu =
                                    urduAyahs.getJSONObject(i);

                            String arabicText =
                                    arabic.getString("text");

                            String urduText =
                                    urdu.getString("text");

                            int ayahNumber =
                                    arabic.getInt("numberInSurah");

                            addAyahCard(
                                    ayahNumber,
                                    arabicText,
                                    urduText
                            );
                        }

                        String title = juzMode
                                ? "Para " + number
                                : arabicData.getJSONObject("surah")
                                .getString("englishName");

                        tvQuranStatus.setText(
                                title + " • " + arabicAyahs.length() + " Ayahs"
                        );

                    } catch (Exception e) {
                        tvQuranStatus.setText(
                                "Unable to display Quran data."
                        );
                    }

                    progressQuran.setVisibility(View.GONE);
                    btnOpenQuran.setEnabled(true);
                });

            } catch (Exception e) {

                runOnUiThread(() -> {
                    progressQuran.setVisibility(View.GONE);
                    btnOpenQuran.setEnabled(true);

                    tvQuranStatus.setText(
                            "Could not load Quran. Check internet and try again."
                    );
                });
            }

        }).start();
    }

    private JSONObject getJson(String address) throws Exception {

        URL url = new URL(address);

        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("GET");
        connection.setConnectTimeout(20000);
        connection.setReadTimeout(20000);

        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream())
            );

            StringBuilder result = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }

            reader.close();

            JSONObject response =
                    new JSONObject(result.toString());

            if (response.getInt("code") != 200) {
                throw new Exception("API error");
            }

            return response;

        } finally {
            connection.disconnect();
        }
    }

    private void addAyahCard(
            int number,
            String arabic,
            String urdu
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 18, 18, 18);

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(18);
        background.setStroke(1, Color.rgb(226, 215, 190));

        card.setBackground(background);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 6, 0, 12);
        card.setLayoutParams(cardParams);

        TextView ayahNumber = new TextView(this);
        ayahNumber.setText("Ayah " + number);
        ayahNumber.setTextColor(Color.rgb(177, 138, 59));
        ayahNumber.setTextSize(12);
        ayahNumber.setTypeface(null, Typeface.BOLD);

        TextView arabicText = new TextView(this);
        arabicText.setText(arabic);
        arabicText.setTextColor(Color.rgb(20, 36, 58));
        arabicText.setTextSize(25);
        arabicText.setGravity(Gravity.RIGHT);
        arabicText.setTextDirection(View.TEXT_DIRECTION_RTL);
        arabicText.setLineSpacing(12, 1.1f);
        arabicText.setPadding(0, 15, 0, 15);

        TextView urduText = new TextView(this);
        urduText.setText(urdu);
        urduText.setTextColor(Color.rgb(65, 58, 53));
        urduText.setTextSize(17);
        urduText.setGravity(Gravity.RIGHT);
        urduText.setTextDirection(View.TEXT_DIRECTION_RTL);
        urduText.setLineSpacing(6, 1.1f);

        card.addView(ayahNumber);
        card.addView(arabicText);
        card.addView(urduText);

        llAyahs.addView(card);
    }

    // QURAN AUDIO PLAYER

    private void playAudio() {

        if (juzMode) {
            tvAudioStatus.setText(
                    "Please select 114 Surahs to play audio."
            );
            return;
        }

        int surahNumber =
                spinnerQuran.getSelectedItemPosition() + 1;

        if (mediaPlayer != null
                && currentAudioSurah == surahNumber
                && audioPrepared) {

            try {
                if (audioCompleted) {
                    mediaPlayer.seekTo(0);
                    audioCompleted = false;
                }

                if (!mediaPlayer.isPlaying()) {
                    mediaPlayer.start();
                    tvAudioStatus.setText("Playing Surah " + surahNumber);
                }

            } catch (Exception e) {
                tvAudioStatus.setText("Unable to play audio.");
            }

            return;
        }

        releaseAudioPlayer();

        tvAudioStatus.setText("Loading recitation...");

        String audioUrl =
                "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/"
                        + surahNumber + ".mp3";

        try {
            mediaPlayer = new MediaPlayer();
            currentAudioSurah = surahNumber;
            audioPrepared = false;
            audioCompleted = false;

            mediaPlayer.setDataSource(audioUrl);

            mediaPlayer.setOnPreparedListener(mp -> {
                audioPrepared = true;
                mp.start();

                tvAudioStatus.setText(
                        "Playing Surah " + surahNumber
                                + " • Mishary Alafasy"
                );
            });

            mediaPlayer.setOnCompletionListener(mp -> {
                audioCompleted = true;
                tvAudioStatus.setText("Recitation completed.");
            });

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                tvAudioStatus.setText(
                        "Audio error. Please check internet and try again."
                );

                releaseAudioPlayer();
                return true;
            });

            mediaPlayer.prepareAsync();

        } catch (Exception e) {
            tvAudioStatus.setText("Unable to load audio.");
            releaseAudioPlayer();
        }
    }

    private void pauseAudio() {

        if (mediaPlayer != null
                && audioPrepared
                && mediaPlayer.isPlaying()) {

            mediaPlayer.pause();
            tvAudioStatus.setText("Recitation paused.");
        } else {
            tvAudioStatus.setText("No audio is currently playing.");
        }
    }

    private void stopAudio() {

        releaseAudioPlayer();
        tvAudioStatus.setText("Audio stopped.");
    }

    private void releaseAudioPlayer() {

        if (mediaPlayer != null) {
            try {
                mediaPlayer.release();
            } catch (Exception ignored) {
            }

            mediaPlayer = null;
        }

        audioPrepared = false;
        audioCompleted = false;
        currentAudioSurah = 0;
    }

    @Override
    protected void onDestroy() {
        releaseAudioPlayer();
        super.onDestroy();
    }
}
