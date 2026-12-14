
package com.example.deentrack;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Environment;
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
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;

public class CompleteQuranActivity extends AppCompatActivity {

    private Button btnJuz, btnSurah, btnOpenQuran;
    private Button btnPlayAudio, btnPauseAudio, btnStopAudio;
    private Button btnDownloadSelected, btnDownloadAll;
    private Button btnPauseDownload, btnResumeDownload, btnDeleteAudio;

    private Spinner spinnerQuran;

    private TextView tvQuranStatus, tvAudioStatus, tvDownloadStatus;
    private ProgressBar progressQuran, progressAudioDownload;

    private LinearLayout llAyahs;

    private boolean juzMode = true;

    private final ArrayList<String> selections = new ArrayList<>();

    private MediaPlayer mediaPlayer;
    private boolean audioPrepared = false;
    private boolean audioCompleted = false;
    private int currentAudioSurah = 0;

    private volatile boolean pauseRequested = false;
    private volatile boolean cancelRequested = false;

    private Thread downloadThread;

    private boolean downloadAllMode = false;
    private int singleDownloadSurah = 0;

    private File audioDirectory;

    private static final String AUDIO_BASE_URL =
            "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complete_quran);

        btnJuz = findViewById(R.id.btnJuz);
        btnSurah = findViewById(R.id.btnSurah);
        btnOpenQuran = findViewById(R.id.btnOpenQuran);

        spinnerQuran = findViewById(R.id.spinnerQuran);

        tvQuranStatus = findViewById(R.id.tvQuranStatus);
        tvAudioStatus = findViewById(R.id.tvAudioStatus);
        tvDownloadStatus = findViewById(R.id.tvDownloadStatus);

        progressQuran = findViewById(R.id.progressQuran);
        progressAudioDownload = findViewById(R.id.progressAudioDownload);

        llAyahs = findViewById(R.id.llAyahs);

        btnPlayAudio = findViewById(R.id.btnPlayAudio);
        btnPauseAudio = findViewById(R.id.btnPauseAudio);
        btnStopAudio = findViewById(R.id.btnStopAudio);

        btnDownloadSelected = findViewById(R.id.btnDownloadSelected);
        btnDownloadAll = findViewById(R.id.btnDownloadAll);
        btnPauseDownload = findViewById(R.id.btnPauseDownload);
        btnResumeDownload = findViewById(R.id.btnResumeDownload);
        btnDeleteAudio = findViewById(R.id.btnDeleteAudio);

        // Existing audio folder. Do not change this folder.
        audioDirectory = new File(
                getExternalFilesDir(Environment.DIRECTORY_MUSIC),
                "DeenTrackQuran"
        );

        if (!audioDirectory.exists()) {
            audioDirectory.mkdirs();
        }

        setJuzList();
        updateTabs();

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

        btnDownloadSelected.setOnClickListener(v -> {
            if (juzMode) {
                tvDownloadStatus.setText("Please select Surah mode first.");
                return;
            }

            int number = spinnerQuran.getSelectedItemPosition() + 1;
            startDownload(false, number);
        });

        btnDownloadAll.setOnClickListener(v -> {
            startDownload(true, 0);
        });

        btnPauseDownload.setOnClickListener(v -> {
            pauseRequested = true;
            tvDownloadStatus.setText("Pausing download...");
        });

        btnResumeDownload.setOnClickListener(v -> {
            if (downloadThread != null && downloadThread.isAlive()) {
                tvDownloadStatus.setText(
                        "Download is still stopping. Please wait."
                );
                return;
            }

            startDownload(downloadAllMode, singleDownloadSurah);
        });

        btnDeleteAudio.setOnClickListener(v -> {
            if (juzMode) {
                tvDownloadStatus.setText("Please select Surah mode first.");
                return;
            }

            int number = spinnerQuran.getSelectedItemPosition() + 1;
            deleteSurahAudio(number);
        });

        updateSelectedAudioStatus();
    }

    // JUZ AND SURAH LISTS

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

        spinnerQuran.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        if (!juzMode) {
                            updateSelectedAudioStatus();
                        }
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent
                    ) {
                    }
                }
        );
    }

    // TAB DESIGN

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

        updateSelectedAudioStatus();
    }

    // COMPLETE OFFLINE QURAN SYSTEM

    private void loadQuran(int number) {

        final boolean selectedJuzMode = juzMode;

        progressQuran.setVisibility(View.VISIBLE);
        progressQuran.setIndeterminate(true);
        btnOpenQuran.setEnabled(false);
        llAyahs.removeAllViews();

        tvQuranStatus.setText("Preparing offline Quran...");

        new Thread(() -> {

            try {
                JSONObject arabicRoot = null;
                JSONObject urduRoot = null;
                // Separate internal folder for Quran text.
                // Existing audio folder is not touched.
                File folder = new File(
                        getFilesDir(),
                        "QuranTextOffline"
                );

                if (!folder.exists() && !folder.mkdirs()) {
                    throw new Exception("Could not create Quran storage.");
                }

                File arabicFile = new File(folder, "arabic.json");
                File urduFile = new File(folder, "urdu.json");

                boolean useSavedData = false;

                // Check previously saved Quran data.
                if (arabicFile.exists() && urduFile.exists()) {

                    try {
                        arabicRoot = readOfflineJson(arabicFile);
                        urduRoot = readOfflineJson(urduFile);

                        useSavedData =
                                arabicRoot.getJSONObject("data")
                                        .getJSONArray("surahs").length() == 114
                                        &&
                                        urduRoot.getJSONObject("data")
                                                .getJSONArray("surahs").length() == 114;

                    } catch (Exception ignored) {
                        useSavedData = false;
                    }

                } else {
                    useSavedData = false;
                }

                // First-time download of complete Quran.
                if (!useSavedData) {

                    runOnUiThread(() ->
                            tvQuranStatus.setText(
                                    "Downloading complete Arabic Quran..."
                            )
                    );

                    arabicRoot = getJson(
                            "https://api.alquran.cloud/v1/quran/quran-uthmani"
                    );

                    runOnUiThread(() ->
                            tvQuranStatus.setText(
                                    "Downloading complete Urdu translation..."
                            )
                    );

                    urduRoot = getJson(
                            "https://api.alquran.cloud/v1/quran/ur.jalandhry"
                    );

                    if (arabicRoot.getJSONObject("data")
                            .getJSONArray("surahs").length() != 114
                            ||
                            urduRoot.getJSONObject("data")
                                    .getJSONArray("surahs").length() != 114) {

                        throw new Exception("Incomplete Quran data.");
                    }

                    saveOfflineJson(arabicFile, arabicRoot);
                    saveOfflineJson(urduFile, urduRoot);
                }

                JSONObject arabicData =
                        arabicRoot.getJSONObject("data");

                JSONObject urduData =
                        urduRoot.getJSONObject("data");

                JSONArray arabicSurahs =
                        arabicData.getJSONArray("surahs");

                JSONArray urduSurahs =
                        urduData.getJSONArray("surahs");

                // Match Urdu translation with Arabic ayahs.
                HashMap<Integer, String> urduMap = new HashMap<>();

                for (int s = 0; s < urduSurahs.length(); s++) {

                    JSONArray ayahs = urduSurahs.getJSONObject(s)
                            .getJSONArray("ayahs");

                    for (int a = 0; a < ayahs.length(); a++) {

                        JSONObject ayah = ayahs.getJSONObject(a);

                        urduMap.put(
                                ayah.getInt("number"),
                                ayah.getString("text")
                        );
                    }
                }

                ArrayList<JSONObject> selectedAyahs =
                        new ArrayList<>();

                if (selectedJuzMode) {

                    for (int s = 0; s < arabicSurahs.length(); s++) {

                        JSONArray ayahs = arabicSurahs.getJSONObject(s)
                                .getJSONArray("ayahs");

                        for (int a = 0; a < ayahs.length(); a++) {

                            JSONObject ayah = ayahs.getJSONObject(a);

                            if (ayah.getInt("juz") == number) {
                                selectedAyahs.add(ayah);
                            }
                        }
                    }

                } else {

                    if (number < 1 || number > 114) {
                        throw new Exception("Invalid Surah number.");
                    }

                    JSONArray ayahs = arabicSurahs
                            .getJSONObject(number - 1)
                            .getJSONArray("ayahs");

                    for (int a = 0; a < ayahs.length(); a++) {
                        selectedAyahs.add(ayahs.getJSONObject(a));
                    }
                }

                if (selectedAyahs.isEmpty()) {
                    throw new Exception("No Quran ayahs found.");
                }

                runOnUiThread(() -> {

                    try {
                        llAyahs.removeAllViews();

                        for (JSONObject arabic : selectedAyahs) {

                            int globalNumber =
                                    arabic.getInt("number");

                            int ayahNumber =
                                    arabic.getInt("numberInSurah");

                            String arabicText =
                                    arabic.getString("text");

                            String urduText =
                                    urduMap.get(globalNumber);

                            if (urduText == null) {
                                throw new Exception(
                                        "Urdu translation missing."
                                );
                            }

                            addAyahCard(
                                    ayahNumber,
                                    arabicText,
                                    urduText
                            );
                        }

                        String title;

                        if (selectedJuzMode) {
                            title = "Para " + number;
                        } else {
                            title = arabicSurahs
                                    .getJSONObject(number - 1)
                                    .getString("englishName");
                        }

                        tvQuranStatus.setText(
                                title + " • " + selectedAyahs.size()
                                        + " Ayahs • Offline Ready"
                        );

                    } catch (Exception e) {

                        tvQuranStatus.setText(
                                "Unable to display Quran data."
                        );
                    }

                    progressQuran.setIndeterminate(false);
                    progressQuran.setVisibility(View.GONE);
                    btnOpenQuran.setEnabled(true);
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    progressQuran.setIndeterminate(false);
                    progressQuran.setVisibility(View.GONE);
                    btnOpenQuran.setEnabled(true);

                    tvQuranStatus.setText(
                            "Could not prepare Quran. Connect internet and retry."
                    );
                });
            }

        }).start();
    }

    // READ SAVED QURAN JSON

    private JSONObject readOfflineJson(File file) throws Exception {

        StringBuilder result = new StringBuilder();

        try (
                FileInputStream input = new FileInputStream(file);

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(input, "UTF-8")
                )
        ) {

            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }
        }

        return new JSONObject(result.toString());
    }

    // SAVE QURAN JSON

    private void saveOfflineJson(
            File file,
            JSONObject data
    ) throws Exception {

        try (
                FileOutputStream output =
                        new FileOutputStream(file, false)
        ) {

            output.write(
                    data.toString().getBytes("UTF-8")
            );

            output.flush();
        }
    }

    // GET QURAN DATA FROM INTERNET

    private JSONObject getJson(String address) throws Exception {

        URL url = new URL(address);

        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("GET");
        connection.setConnectTimeout(60000);
        connection.setReadTimeout(60000);

        try {

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            connection.getInputStream(),
                            "UTF-8"
                    )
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

    // AYAH DISPLAY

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

    // AUDIO PLAYBACK - EXISTING SYSTEM PRESERVED

    private File getSurahFile(int number) {
        return new File(audioDirectory, "surah_" + number + ".mp3");
    }

    private void playAudio() {

        if (juzMode) {
            tvAudioStatus.setText(
                    "Please select Surah mode to play audio."
            );
            return;
        }

        int surahNumber =
                spinnerQuran.getSelectedItemPosition() + 1;

        File localFile = getSurahFile(surahNumber);

        releaseAudioPlayer();

        tvAudioStatus.setText("Loading recitation...");

        try {

            mediaPlayer = new MediaPlayer();

            currentAudioSurah = surahNumber;
            audioPrepared = false;
            audioCompleted = false;

            if (localFile.exists() && localFile.length() > 0) {

                mediaPlayer.setDataSource(
                        localFile.getAbsolutePath()
                );

                tvAudioStatus.setText(
                        "Playing downloaded Surah..."
                );

            } else {

                String audioUrl = AUDIO_BASE_URL
                        + surahNumber + ".mp3";

                mediaPlayer.setDataSource(audioUrl);
            }

            mediaPlayer.setOnPreparedListener(mp -> {

                audioPrepared = true;
                mp.start();

                String source = localFile.exists()
                        ? "Offline"
                        : "Online";

                tvAudioStatus.setText(
                        "Playing Surah " + surahNumber
                                + " • Mishary Alafasy • " + source
                );
            });

            mediaPlayer.setOnCompletionListener(mp -> {

                audioCompleted = true;
                tvAudioStatus.setText("Recitation completed.");
            });

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {

                tvAudioStatus.setText(
                        "Audio error. Check internet or download the Surah."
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

            tvAudioStatus.setText(
                    "No audio is currently playing."
            );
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

    // OFFLINE AUDIO DOWNLOAD SYSTEM - PRESERVED

    private void startDownload(boolean all, int selectedNumber) {

        if (downloadThread != null && downloadThread.isAlive()) {

            tvDownloadStatus.setText(
                    "A download is already running. Pause it first."
            );

            return;
        }

        if (!audioDirectory.exists() && !audioDirectory.mkdirs()) {

            tvDownloadStatus.setText(
                    "Could not create audio storage folder."
            );

            return;
        }

        downloadAllMode = all;
        singleDownloadSurah = selectedNumber;

        pauseRequested = false;
        cancelRequested = false;

        btnDownloadAll.setEnabled(false);
        btnDownloadSelected.setEnabled(false);

        progressAudioDownload.setVisibility(View.VISIBLE);

        tvDownloadStatus.setText("Starting download...");

        downloadThread = new Thread(() -> {

            try {

                if (downloadAllMode) {

                    for (int i = 1; i <= 114; i++) {

                        if (pauseRequested || cancelRequested) {
                            break;
                        }

                        File file = getSurahFile(i);

                        if (file.exists() && file.length() > 0) {

                            final int completed = i;

                            runOnUiThread(() -> {

                                progressAudioDownload.setProgress(
                                        (completed * 100) / 114
                                );

                                tvDownloadStatus.setText(
                                        "Checking Surah " + completed + " of 114"
                                );
                            });

                            continue;
                        }

                        if (!downloadOneSurah(i)) {
                            break;
                        }
                    }

                } else {

                    downloadOneSurah(singleDownloadSurah);
                }

                if (pauseRequested) {

                    runOnUiThread(() ->
                            tvDownloadStatus.setText(
                                    "Download paused. Press Resume to continue."
                            )
                    );

                } else if (!cancelRequested) {

                    runOnUiThread(() -> {

                        if (downloadAllMode) {

                            tvDownloadStatus.setText(
                                    "All 114 Surahs downloaded successfully!"
                            );

                            progressAudioDownload.setProgress(100);

                        } else {

                            tvDownloadStatus.setText(
                                    "Surah " + singleDownloadSurah
                                            + " downloaded successfully!"
                            );

                            progressAudioDownload.setProgress(100);
                        }
                    });
                }

            } catch (Exception e) {

                runOnUiThread(() ->
                        tvDownloadStatus.setText(
                                "Download failed. Please try again."
                        )
                );

            } finally {

                downloadThread = null;

                runOnUiThread(() -> {

                    btnDownloadAll.setEnabled(true);
                    btnDownloadSelected.setEnabled(true);
                });
            }

        });

        downloadThread.start();
    }

    private boolean downloadOneSurah(int number) {

        HttpURLConnection connection = null;

        File file = getSurahFile(number);

        try {

            long existingBytes = file.exists()
                    ? file.length()
                    : 0;

            URL url = new URL(
                    AUDIO_BASE_URL + number + ".mp3"
            );

            connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(30000);

            if (existingBytes > 0) {

                connection.setRequestProperty(
                        "Range",
                        "bytes=" + existingBytes + "-"
                );
            }

            int responseCode = connection.getResponseCode();

            boolean append = responseCode == 206;

            if (responseCode != 200 && responseCode != 206) {
                throw new Exception(
                        "Server response: " + responseCode
                );
            }

            if (!append) {
                existingBytes = 0;
            }

            long contentLength =
                    connection.getContentLengthLong();

            long totalBytes = contentLength > 0
                    ? contentLength + existingBytes
                    : -1;

            try (
                    InputStream input = connection.getInputStream();

                    FileOutputStream output =
                            new FileOutputStream(file, append)
            ) {

                byte[] buffer = new byte[8192];

                int bytesRead;
                long downloadedBytes = existingBytes;
                long lastUpdate = 0;

                runOnUiThread(() ->
                        tvDownloadStatus.setText(
                                "Downloading Surah " + number + "..."
                        )
                );

                while ((bytesRead = input.read(buffer)) != -1) {

                    if (pauseRequested || cancelRequested) {
                        return false;
                    }

                    output.write(buffer, 0, bytesRead);
                    downloadedBytes += bytesRead;

                    long now = System.currentTimeMillis();

                    if (totalBytes > 0 && now - lastUpdate > 250) {

                        int percent = (int) (
                                (downloadedBytes * 100) / totalBytes
                        );

                        final int progress =
                                Math.min(percent, 100);

                        runOnUiThread(() -> {

                            progressAudioDownload.setProgress(progress);

                            tvDownloadStatus.setText(
                                    "Downloading Surah " + number
                                            + " • " + progress + "%"
                            );
                        });

                        lastUpdate = now;
                    }
                }

                output.flush();
            }

            if (totalBytes > 0 && file.length() != totalBytes) {
                throw new Exception("Incomplete audio file");
            }

            if (file.length() == 0) {
                throw new Exception("Empty audio file");
            }

            runOnUiThread(() -> {

                tvDownloadStatus.setText(
                        "Surah " + number + " downloaded."
                );

                updateSelectedAudioStatus();
            });

            return true;

        } catch (Exception e) {

            if (!pauseRequested && !cancelRequested) {

                runOnUiThread(() ->
                        tvDownloadStatus.setText(
                                "Download failed for Surah " + number
                                        + ". Check internet and retry."
                        )
                );
            }

            return false;

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void deleteSurahAudio(int number) {

        File file = getSurahFile(number);

        if (file.exists() && file.delete()) {

            tvDownloadStatus.setText(
                    "Surah " + number + " audio deleted."
            );

        } else {

            tvDownloadStatus.setText(
                    "No downloaded audio found for this Surah."
            );
        }

        updateSelectedAudioStatus();
    }

    private void updateSelectedAudioStatus() {

        if (juzMode || tvDownloadStatus == null) {
            return;
        }

        int number =
                spinnerQuran.getSelectedItemPosition() + 1;

        File file = getSurahFile(number);

        if (file.exists() && file.length() > 0) {

            tvAudioStatus.setText(
                    "Surah " + number + " is available offline."
            );

        } else {

            tvAudioStatus.setText(
                    "Surah " + number + " is not downloaded yet."
            );
        }
    }

    @Override
    protected void onDestroy() {

        cancelRequested = true;
        pauseRequested = true;

        releaseAudioPlayer();

        super.onDestroy();
    }
}
