
package com.example.deentrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class QuizActivity extends AppCompatActivity {

    TextView tvQuestionNumber, tvQuestion, tvFeedback;
    RadioGroup rgOptions;
    RadioButton rbOption1, rbOption2, rbOption3, rbOption4;
    Button btnNext;

    String[] questions = {
            "How many pillars of Islam are there?",
            "Which is the holy book of Islam?",
            "How many obligatory prayers are there daily?",
            "In which month do Muslims fast?",
            "Which city is the Kaaba located in?"
    };

    String[][] options = {
            {"Three", "Four", "Five", "Six"},
            {"Torah", "Quran", "Bible", "Psalms"},
            {"Three", "Four", "Five", "Six"},
            {"Muharram", "Ramadan", "Shawwal", "Rajab"},
            {"Madina", "Jerusalem", "Makkah", "Taif"}
    };

    int[] answers = {2, 1, 2, 1, 2};

    int currentQuestion = 0;
    int score = 0;
    boolean answered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvFeedback = findViewById(R.id.tvFeedback);

        rgOptions = findViewById(R.id.rgOptions);

        rbOption1 = findViewById(R.id.rbOption1);
        rbOption2 = findViewById(R.id.rbOption2);
        rbOption3 = findViewById(R.id.rbOption3);
        rbOption4 = findViewById(R.id.rbOption4);

        btnNext = findViewById(R.id.btnNext);

        loadQuestion();

        btnNext.setOnClickListener(v -> {
            if (!answered) {
                checkAnswer();
            } else {
                currentQuestion++;

                if (currentQuestion < questions.length) {
                    loadQuestion();
                } else {
                    showResult();
                }
            }
        });
    }

    private void loadQuestion() {
        answered = false;

        tvQuestionNumber.setText(
                "Question " + (currentQuestion + 1) + " of " + questions.length
        );

        tvQuestion.setText(questions[currentQuestion]);

        rbOption1.setText(options[currentQuestion][0]);
        rbOption2.setText(options[currentQuestion][1]);
        rbOption3.setText(options[currentQuestion][2]);
        rbOption4.setText(options[currentQuestion][3]);

        rgOptions.clearCheck();
        tvFeedback.setText("");
        btnNext.setText("Check Answer");
    }

    private void checkAnswer() {

        int selectedId = rgOptions.getCheckedRadioButtonId();

        if (selectedId == -1) {
            Toast.makeText(this, "Please select an answer",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selected = findViewById(selectedId);

        int selectedIndex = rgOptions.indexOfChild(selected);

        if (selectedIndex == answers[currentQuestion]) {
            score++;
            tvFeedback.setText("Correct Answer! Well Done.");
            tvFeedback.setTextColor(getColor(R.color.navy));
        } else {
            tvFeedback.setText("Incorrect! Correct answer: "
                    + options[currentQuestion][answers[currentQuestion]]);
            tvFeedback.setTextColor(0xFFB00020);
        }

        answered = true;
        btnNext.setText(
                currentQuestion == questions.length - 1
                        ? "View Result" : "Next Question"
        );
    }

    private void showResult() {

        tvQuestionNumber.setText("Quiz Completed");

        tvQuestion.setText(
                "Your Final Score\n\n" + score + " / " + questions.length
        );

        rgOptions.setVisibility(android.view.View.GONE);
        tvFeedback.setText("Keep learning and improving your Islamic knowledge!");
        btnNext.setText("Finish");
        btnNext.setOnClickListener(v -> finish());
    }
}
