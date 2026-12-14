
package com.example.deentrack;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AzkarActivity extends AppCompatActivity {

    private TextView tvCount;
    private Button btnCount, btnReset;
    private EditText etSearchDua;
    private Spinner spinnerDuaCategory;
    private LinearLayout llDuaResults;

    private SharedPreferences preferences;
    private int count = 0;

    private final int NAVY = Color.rgb(15, 30, 55);
    private final int GOLD = Color.rgb(196, 158, 85);
    private final int TEXT = Color.rgb(40, 45, 55);

    private final List<Dua> duaList = new ArrayList<>();

    private final String[] categories = {
            "All Categories",
            "Daily Life",
            "Morning & Evening",
            "Sleep & Wake",
            "Quranic Duas",
            "Protection"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_azkar);

        preferences = getSharedPreferences(
                "DeenTrackAzkar",
                MODE_PRIVATE
        );

        tvCount = findViewById(R.id.tvCount);
        btnCount = findViewById(R.id.btnCount);
        btnReset = findViewById(R.id.btnReset);

        etSearchDua = findViewById(R.id.etSearchDua);
        spinnerDuaCategory = findViewById(R.id.spinnerDuaCategory);
        llDuaResults = findViewById(R.id.llDuaResults);

        count = preferences.getInt("tasbeeh_count", 0);
        updateCount();

        btnCount.setOnClickListener(v -> {
            count++;
            updateCount();
            saveCount();
        });

        btnReset.setOnClickListener(v -> {
            count = 0;
            updateCount();
            saveCount();
        });

        setupCategories();
        addDuas();
        showDuas();

        etSearchDua.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                showDuas();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        spinnerDuaCategory.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {
                        showDuas();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );
    }

    private void updateCount() {
        tvCount.setText(String.valueOf(count));
    }

    private void saveCount() {
        preferences.edit()
                .putInt("tasbeeh_count", count)
                .apply();
    }

    private void setupCategories() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerDuaCategory.setAdapter(adapter);
    }

    private void addDuas() {

        duaList.clear();

        // DAILY LIFE

        duaList.add(new Dua(
                "Before Eating",
                "Daily Life",
                "بِسْمِ اللَّهِ",
                "Bismillah",
                "In the name of Allah.",
                "Sahih al-Bukhari 5376"
        ));

        duaList.add(new Dua(
                "After Eating",
                "Daily Life",
                "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
                "Alhamdu lillahil-ladhi at'amani hadha wa razaqanihi min ghayri hawlin minni wa la quwwah.",
                "All praise is for Allah who fed me this and provided it for me without any power or strength from me.",
                "Sunan Abi Dawud 4023"
        ));

        duaList.add(new Dua(
                "Leaving Home",
                "Daily Life",
                "بِسْمِ اللَّهِ تَوَكَّلْتُ عَلَى اللَّهِ وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
                "Bismillahi tawakkaltu alallah, wa la hawla wa la quwwata illa billah.",
                "In the name of Allah. I place my trust in Allah. There is no power and no strength except with Allah.",
                "Sunan Abi Dawud 5095"
        ));

        duaList.add(new Dua(
                "Entering Bathroom",
                "Daily Life",
                "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْخُبُثِ وَالْخَبَائِثِ",
                "Allahumma inni a'udhu bika minal-khubuthi wal-khaba'ith.",
                "O Allah, I seek refuge in You from evil and impure beings.",
                "Sahih al-Bukhari 142"
        ));

        duaList.add(new Dua(
                "Leaving Bathroom",
                "Daily Life",
                "غُفْرَانَكَ",
                "Ghufranak.",
                "I seek Your forgiveness.",
                "Sunan Abi Dawud 30"
        ));

        // SLEEP & WAKE

        duaList.add(new Dua(
                "Before Sleeping",
                "Sleep & Wake",
                "اللَّهُمَّ بِاسْمِكَ أَمُوتُ وَأَحْيَا",
                "Bismika Allahumma amutu wa ahya.",
                "In Your name, O Allah, I die and I live.",
                "Sahih al-Bukhari 6324"
        ));

        duaList.add(new Dua(
                "After Waking Up",
                "Sleep & Wake",
                "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
                "Alhamdu lillahil-ladhi ahyana ba'da ma amatana wa ilayhin-nushur.",
                "All praise is for Allah who gave us life after causing us to die, and to Him is the resurrection.",
                "Sahih al-Bukhari 6312"
        ));

        // MORNING & EVENING

        duaList.add(new Dua(
                "Morning Remembrance",
                "Morning & Evening",
                "اللَّهُمَّ بِكَ أَصْبَحْنَا وَبِكَ أَمْسَيْنَا وَبِكَ نَحْيَا وَبِكَ نَمُوتُ وَإِلَيْكَ النُّشُورُ",
                "Allahumma bika asbahna wa bika amsayna wa bika nahya wa bika namutu wa ilaykan-nushur.",
                "O Allah, by You we enter the morning, by You we enter the evening, by You we live and die, and to You is the resurrection.",
                "Sunan Abi Dawud 5068"
        ));

        duaList.add(new Dua(
                "Evening Remembrance",
                "Morning & Evening",
                "اللَّهُمَّ بِكَ أَمْسَيْنَا وَبِكَ أَصْبَحْنَا وَبِكَ نَحْيَا وَبِكَ نَمُوتُ وَإِلَيْكَ الْمَصِيرُ",
                "Allahumma bika amsayna wa bika asbahna wa bika nahya wa bika namutu wa ilaykal-masir.",
                "O Allah, by You we enter the evening, by You we enter the morning, by You we live and die, and to You is the final return.",
                "Sunan Abi Dawud 5068"
        ));

        duaList.add(new Dua(
                "Sayyidul Istighfar",
                "Morning & Evening",
                "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ خَلَقْتَنِي وَأَنَا عَبْدُكَ",
                "Allahumma anta Rabbi la ilaha illa Anta, khalaqtani wa ana abduka.",
                "O Allah, You are my Lord. There is no deity worthy of worship except You. You created me and I am Your servant. This is the opening of the well-known supplication for forgiveness.",
                "Sahih al-Bukhari 6306"
        ));

        duaList.add(new Dua(
                "Three Quls for Protection",
                "Morning & Evening",
                "قُلْ هُوَ اللَّهُ أَحَدٌ",
                "Qul huwa Allahu ahad.",
                "Say: He is Allah, the One. Recite Surah Al-Ikhlas along with Surah Al-Falaq and Surah An-Nas three times in the morning and evening.",
                "Sunan Abi Dawud 5082"
        ));

        // QURANIC DUAS

        duaList.add(new Dua(
                "For Increase in Knowledge",
                "Quranic Duas",
                "رَبِّ زِدْنِي عِلْمًا",
                "Rabbi zidni ilma.",
                "My Lord, increase me in knowledge.",
                "Quran 20:114"
        ));

        duaList.add(new Dua(
                "For Parents",
                "Quranic Duas",
                "رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
                "Rabbir hamhuma kama rabbayani saghira.",
                "My Lord, have mercy upon them as they brought me up when I was small.",
                "Quran 17:24"
        ));

        // PROTECTION

        duaList.add(new Dua(
                "Dua of Prophet Yunus (AS)",
                "Protection",
                "لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
                "La ilaha illa anta subhanaka inni kuntu minaz-zalimin.",
                "There is no deity except You; glory be to You. Indeed, I have been among the wrongdoers.",
                "Quran 21:87"
        ));
    }

    private void showDuas() {

        if (llDuaResults == null || etSearchDua == null
                || spinnerDuaCategory == null) {
            return;
        }

        llDuaResults.removeAllViews();

        String search = etSearchDua.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        String selectedCategory =
                spinnerDuaCategory.getSelectedItem() == null
                        ? "All Categories"
                        : spinnerDuaCategory.getSelectedItem().toString();

        int resultCount = 0;

        for (Dua dua : duaList) {

            boolean matchesCategory =
                    selectedCategory.equals("All Categories")
                            || dua.category.equals(selectedCategory);

            String searchable = (
                    dua.title + " " +
                            dua.arabic + " " +
                            dua.transliteration + " " +
                            dua.translation + " " +
                            dua.category
            ).toLowerCase(Locale.ROOT);

            boolean matchesSearch = searchable.contains(search);

            if (matchesCategory && matchesSearch) {
                addDuaCard(dua);
                resultCount++;
            }
        }

        if (resultCount == 0) {
            TextView empty = new TextView(this);
            empty.setText("No duas found. Try another search.");
            empty.setTextColor(NAVY);
            empty.setTextSize(15);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(30), dp(16), dp(30));
            llDuaResults.addView(empty);
        }
    }

    private void addDuaCard(Dua dua) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(16));
        background.setStroke(dp(1), GOLD);

        card.setBackground(background);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(14));
        card.setLayoutParams(cardParams);

        TextView title = new TextView(this);
        title.setText(dua.title);
        title.setTextColor(NAVY);
        title.setTextSize(17);
        title.setTypeface(null, Typeface.BOLD);
        card.addView(title);

        TextView category = new TextView(this);
        category.setText(dua.category);
        category.setTextColor(GOLD);
        category.setTextSize(12);
        category.setPadding(0, dp(5), 0, dp(12));
        card.addView(category);

        TextView arabic = new TextView(this);
        arabic.setText(dua.arabic);
        arabic.setTextColor(NAVY);
        arabic.setTextSize(25);
        arabic.setGravity(Gravity.CENTER);
        arabic.setTextDirection(View.TEXT_DIRECTION_RTL);
        arabic.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        arabic.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        arabic.setIncludeFontPadding(true);
        arabic.setLineSpacing(dp(10), 1.15f);
        arabic.setPadding(dp(4), dp(12), dp(4), dp(16));
        card.addView(arabic);

        TextView transliteration = new TextView(this);
        transliteration.setText(
                "Pronunciation:\n" + dua.transliteration
        );
        transliteration.setTextColor(TEXT);
        transliteration.setTextSize(14);
        transliteration.setLineSpacing(dp(4), 1f);
        transliteration.setPadding(0, 0, 0, dp(12));
        card.addView(transliteration);

        TextView translation = new TextView(this);
        translation.setText(
                "Meaning:\n" + dua.translation
        );
        translation.setTextColor(TEXT);
        translation.setTextSize(14);
        translation.setLineSpacing(dp(4), 1f);
        translation.setPadding(0, 0, 0, dp(12));
        card.addView(translation);

        TextView reference = new TextView(this);
        reference.setText("Reference: " + dua.reference);
        reference.setTextColor(GOLD);
        reference.setTextSize(12);
        reference.setTypeface(null, Typeface.BOLD);
        card.addView(reference);

        llDuaResults.addView(card);
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private static class Dua {

        String title;
        String category;
        String arabic;
        String transliteration;
        String translation;
        String reference;

        Dua(
                String title,
                String category,
                String arabic,
                String transliteration,
                String translation,
                String reference
        ) {
            this.title = title;
            this.category = category;
            this.arabic = arabic;
            this.transliteration = transliteration;
            this.translation = translation;
            this.reference = reference;
        }
    }
}
