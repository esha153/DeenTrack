
package com.example.deentrack;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class PrayerTimesActivity extends AppCompatActivity {

    private EditText etCity;

    private TextView tvPrayerDate, tvNextPrayer, tvCountdown;
    private TextView tvFajr, tvSunrise, tvDhuhr;
    private TextView tvAsr, tvMaghrib, tvIsha, tvPrayerMessage;

    private Button btnRefreshPrayer;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable countdownRunnable;

    private final ArrayList<Prayer> prayers = new ArrayList<>();
    private boolean dataLoaded = false;

    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prayer_times);

        preferences = getSharedPreferences("PrayerTimesOffline", MODE_PRIVATE);

        etCity = findViewById(R.id.etCity);
        tvPrayerDate = findViewById(R.id.tvPrayerDate);
        tvNextPrayer = findViewById(R.id.tvNextPrayer);
        tvCountdown = findViewById(R.id.tvCountdown);

        tvFajr = findViewById(R.id.tvFajr);
        tvSunrise = findViewById(R.id.tvSunrise);
        tvDhuhr = findViewById(R.id.tvDhuhr);
        tvAsr = findViewById(R.id.tvAsr);
        tvMaghrib = findViewById(R.id.tvMaghrib);
        tvIsha = findViewById(R.id.tvIsha);
        tvPrayerMessage = findViewById(R.id.tvPrayerMessage);

        btnRefreshPrayer = findViewById(R.id.btnRefreshPrayer);

        String savedCity = preferences.getString("city", "Islamabad");
        etCity.setText(savedCity);

        tvPrayerDate.setText(
                new SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
                        .format(new Date())
        );

        // Show saved timings immediately, even without internet.
        loadOfflinePrayerTimes();

        btnRefreshPrayer.setOnClickListener(v -> {
            String city = etCity.getText().toString().trim();

            if (city.isEmpty()) {
                etCity.setError("Please enter your city");
                return;
            }

            loadPrayerTimes(city);
        });

        // Automatically try to get fresh timings.
        loadPrayerTimes(savedCity);
    }

    private void loadOfflinePrayerTimes() {

        String city = preferences.getString("city", null);

        String fajr = preferences.getString("fajr", null);
        String sunrise = preferences.getString("sunrise", null);
        String dhuhr = preferences.getString("dhuhr", null);
        String asr = preferences.getString("asr", null);
        String maghrib = preferences.getString("maghrib", null);
        String isha = preferences.getString("isha", null);

        String savedDate = preferences.getString("saved_date", "");

        if (fajr == null || sunrise == null || dhuhr == null
                || asr == null || maghrib == null || isha == null) {

            tvPrayerMessage.setText(
                    "No saved timings available. Connect to internet to load prayer times."
            );
            return;
        }

        showPrayerTimes(
                city == null ? "Islamabad" : city,
                fajr, sunrise, dhuhr, asr, maghrib, isha
        );

        tvPrayerMessage.setText(
                "Offline Mode • Last saved timings: " + savedDate
        );
    }

    private void savePrayerTimes(
            String city,
            String fajr,
            String sunrise,
            String dhuhr,
            String asr,
            String maghrib,
            String isha
    ) {

        String currentDate = new SimpleDateFormat(
                "dd-MM-yyyy", Locale.US
        ).format(new Date());

        preferences.edit()
                .putString("city", city)
                .putString("fajr", fajr)
                .putString("sunrise", sunrise)
                .putString("dhuhr", dhuhr)
                .putString("asr", asr)
                .putString("maghrib", maghrib)
                .putString("isha", isha)
                .putString("saved_date", currentDate)
                .apply();
    }

    private void loadPrayerTimes(String city) {

        tvPrayerMessage.setText("Loading prayer timings...");
        btnRefreshPrayer.setEnabled(false);

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {
                String encodedCity = URLEncoder.encode(city, "UTF-8");

                String date = new SimpleDateFormat(
                        "dd-MM-yyyy", Locale.US
                ).format(new Date());

                String apiUrl =
                        "https://api.aladhan.com/v1/timingsByCity/"
                                + date
                                + "?city=" + encodedCity
                                + "&country=Pakistan"
                                + "&method=1"
                                + "&school=1";

                URL url = new URL(apiUrl);
                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                InputStream inputStream = connection.getInputStream();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(inputStream)
                );

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                inputStream.close();

                JSONObject root = new JSONObject(response.toString());

                if (root.getInt("code") != 200) {
                    throw new Exception("Prayer timings unavailable.");
                }

                JSONObject timings = root
                        .getJSONObject("data")
                        .getJSONObject("timings");

                String fajr = cleanTime(timings.getString("Fajr"));
                String sunrise = cleanTime(timings.getString("Sunrise"));
                String dhuhr = cleanTime(timings.getString("Dhuhr"));
                String asr = cleanTime(timings.getString("Asr"));
                String maghrib = cleanTime(timings.getString("Maghrib"));
                String isha = cleanTime(timings.getString("Isha"));

                // Save fresh timings for offline use.
                savePrayerTimes(
                        city, fajr, sunrise, dhuhr, asr, maghrib, isha
                );

                runOnUiThread(() -> {

                    etCity.setText(city);

                    showPrayerTimes(
                            city, fajr, sunrise, dhuhr, asr, maghrib, isha
                    );

                    btnRefreshPrayer.setEnabled(true);

                    tvPrayerMessage.setText(
                            "Timings for " + city
                                    + " • Karachi calculation method • Hanafi Asr"
                                    + " • Saved for offline use"
                    );
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    btnRefreshPrayer.setEnabled(true);

                    // Keep previously displayed timings if available.
                    if (dataLoaded) {
                        tvPrayerMessage.setText(
                                "deen track"
                        );
                    } else {
                        loadOfflinePrayerTimes();

                        if (!dataLoaded) {
                            tvPrayerMessage.setText(
                                    "Unable to load timings. Connect to internet at least once to save timings."
                            );
                        }
                    }
                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }

    private String cleanTime(String time) {
        return time.trim().substring(0, 5);
    }

    private void showPrayerTimes(
            String city,
            String fajr,
            String sunrise,
            String dhuhr,
            String asr,
            String maghrib,
            String isha
    ) {

        tvFajr.setText("Fajr                         " + to12Hour(fajr));
        tvSunrise.setText("Sunrise                    " + to12Hour(sunrise));
        tvDhuhr.setText("Dhuhr                       " + to12Hour(dhuhr));
        tvAsr.setText("Asr                            " + to12Hour(asr));
        tvMaghrib.setText("Maghrib                    " + to12Hour(maghrib));
        tvIsha.setText("Isha                           " + to12Hour(isha));

        prayers.clear();

        prayers.add(new Prayer("Fajr", fajr));
        prayers.add(new Prayer("Dhuhr", dhuhr));
        prayers.add(new Prayer("Asr", asr));
        prayers.add(new Prayer("Maghrib", maghrib));
        prayers.add(new Prayer("Isha", isha));

        dataLoaded = true;
        startCountdown();
    }

    private String to12Hour(String time) {
        try {
            SimpleDateFormat input = new SimpleDateFormat(
                    "HH:mm", Locale.US
            );

            SimpleDateFormat output = new SimpleDateFormat(
                    "hh:mm a", Locale.getDefault()
            );

            Date date = input.parse(time);
            return output.format(date);

        } catch (Exception e) {
            return time;
        }
    }

    private Calendar getPrayerCalendar(String time) {

        String[] parts = time.split(":");

        Calendar calendar = Calendar.getInstance();

        calendar.set(Calendar.HOUR_OF_DAY, Integer.parseInt(parts[0]));
        calendar.set(Calendar.MINUTE, Integer.parseInt(parts[1]));
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        return calendar;
    }

    private void startCountdown() {

        if (countdownRunnable != null) {
            handler.removeCallbacks(countdownRunnable);
        }

        countdownRunnable = new Runnable() {
            @Override
            public void run() {

                if (!dataLoaded || prayers.isEmpty()) {
                    return;
                }

                long now = System.currentTimeMillis();

                Prayer nextPrayer = null;
                Calendar nextTime = null;

                for (Prayer prayer : prayers) {

                    Calendar prayerTime =
                            getPrayerCalendar(prayer.time);

                    if (prayerTime.getTimeInMillis() > now) {
                        nextPrayer = prayer;
                        nextTime = prayerTime;
                        break;
                    }
                }

                if (nextPrayer == null) {
                    nextPrayer = prayers.get(0);
                    nextTime = getPrayerCalendar(nextPrayer.time);
                    nextTime.add(Calendar.DAY_OF_YEAR, 1);
                }

                long difference =
                        nextTime.getTimeInMillis() - now;

                long hours = difference / (1000 * 60 * 60);
                long minutes = (difference / (1000 * 60)) % 60;
                long seconds = (difference / 1000) % 60;

                tvNextPrayer.setText(
                        nextPrayer.name + " • " + to12Hour(nextPrayer.time)
                );

                tvCountdown.setText(
                        String.format(
                                Locale.getDefault(),
                                "%02d:%02d:%02d",
                                hours, minutes, seconds
                        )
                );

                handler.postDelayed(this, 1000);
            }
        };

        handler.post(countdownRunnable);
    }

    private static class Prayer {
        String name;
        String time;

        Prayer(String name, String time) {
            this.name = name;
            this.time = time;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (countdownRunnable != null) {
            handler.removeCallbacks(countdownRunnable);
        }
    }
}
