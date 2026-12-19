package com.sentencesprint.app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "sentence_sprint_prefs";
    private static final String KEY_BEST_WPM = "best_wpm";
    private static final String KEY_STREAK = "streak";

    private final SentenceBank sentenceBank = new SentenceBank();
    private final TypingEngine engine = new TypingEngine();

    private SentenceBank.Mode currentMode = SentenceBank.Mode.QUICK;
    private SharedPreferences prefs;
    private int bestWpm = 0;
    private int streak = 0;
    private boolean suppressWatcher = false;

    private TextView tvWpm;
    private TextView tvAccuracy;
    private TextView tvBestWpm;
    private TextView tvStreak;
    private TextView tvTargetSentence;
    private LinearProgressIndicator progressBar;
    private MaterialCardView cardResult;
    private TextView tvResultMessage;
    private TextInputEditText etTypingInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ensure content never draws under the phone's top status bar, cutout, navigation bar, or keyboard.
        View rootContainer = findViewById(R.id.rootContainer);
        ViewCompat.setOnApplyWindowInsetsListener(rootContainer, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout()
                            | WindowInsetsCompat.Type.ime()
            );
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        bestWpm = prefs.getInt(KEY_BEST_WPM, 0);
        streak = prefs.getInt(KEY_STREAK, 0);

        bindViews();
        setupListeners();
        loadNewSentence();
    }

    private void bindViews() {
        tvWpm = findViewById(R.id.tvWpm);
        tvAccuracy = findViewById(R.id.tvAccuracy);
        tvBestWpm = findViewById(R.id.tvBestWpm);
        tvStreak = findViewById(R.id.tvStreak);
        tvTargetSentence = findViewById(R.id.tvTargetSentence);
        progressBar = findViewById(R.id.progressBar);
        cardResult = findViewById(R.id.cardResult);
        tvResultMessage = findViewById(R.id.tvResultMessage);
        etTypingInput = findViewById(R.id.etTypingInput);

        tvBestWpm.setText(String.valueOf(bestWpm));
        tvStreak.setText(String.valueOf(streak));
    }

    private void setupListeners() {
        MaterialButtonToggleGroup modeToggle = findViewById(R.id.modeToggleGroup);
        modeToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            if (checkedId == R.id.btnModeQuick) {
                currentMode = SentenceBank.Mode.QUICK;
            } else if (checkedId == R.id.btnModeStandard) {
                currentMode = SentenceBank.Mode.STANDARD;
            } else if (checkedId == R.id.btnModeChallenge) {
                currentMode = SentenceBank.Mode.CHALLENGE;
            }
            loadNewSentence();
        });

        MaterialButton btnReset = findViewById(R.id.btnReset);
        btnReset.setOnClickListener(v -> restartCurrentSentence());

        MaterialButton btnNext = findViewById(R.id.btnNext);
        btnNext.setOnClickListener(v -> loadNewSentence());

        etTypingInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (suppressWatcher) {
                    return;
                }
                long now = System.currentTimeMillis();
                boolean wasCompleted = engine.isCompleted();
                engine.onInputChanged(s.toString(), now);
                renderState(now);
                if (!wasCompleted && engine.isCompleted()) {
                    handleRoundCompleted(now);
                }
            }
        });
    }

    private void loadNewSentence() {
        engine.startRound(sentenceBank.nextSentence(currentMode));
        resetInputField();
        cardResult.setVisibility(View.GONE);
        renderState(System.currentTimeMillis());
    }

    private void restartCurrentSentence() {
        engine.startRound(engine.getTargetSentence());
        resetInputField();
        cardResult.setVisibility(View.GONE);
        renderState(System.currentTimeMillis());
    }

    private void resetInputField() {
        suppressWatcher = true;
        etTypingInput.setEnabled(true);
        etTypingInput.setText("");
        etTypingInput.requestFocus();
        suppressWatcher = false;
    }

    private void handleRoundCompleted(long nowMs) {
        etTypingInput.setEnabled(false);
        int wpm = engine.getWpm(nowMs);
        double seconds = engine.getElapsedSeconds(nowMs);

        streak++;
        boolean isNewBest = wpm > bestWpm;
        if (isNewBest) {
            bestWpm = wpm;
        }
        prefs.edit()
                .putInt(KEY_BEST_WPM, bestWpm)
                .putInt(KEY_STREAK, streak)
                .apply();

        tvBestWpm.setText(String.valueOf(bestWpm));
        tvStreak.setText(String.valueOf(streak));

        String title = isNewBest ? getString(R.string.status_new_best) : getString(R.string.status_completed);
        tvResultMessage.setText(String.format(
                Locale.US,
                "%s  %d WPM · %d%% accuracy · %.1fs",
                title,
                wpm,
                engine.getAccuracyPercent(),
                seconds
        ));
        cardResult.setVisibility(View.VISIBLE);
    }

    private void renderState(long nowMs) {
        tvWpm.setText(String.valueOf(engine.getWpm(nowMs)));
        tvAccuracy.setText(String.format(Locale.US, "%d%%", engine.getAccuracyPercent()));
        progressBar.setProgress(engine.getProgressPercent(), true);

        String target = engine.getTargetSentence();
        String typed = engine.getCurrentInput();
        SpannableStringBuilder builder = new SpannableStringBuilder(target);

        int colorCorrect = ContextCompat.getColor(this, R.color.typing_correct);
        int colorWrong = ContextCompat.getColor(this, R.color.typing_wrong);
        int colorWrongBg = ContextCompat.getColor(this, R.color.typing_wrong_bg);
        int colorCursorBg = ContextCompat.getColor(this, R.color.typing_cursor_bg);
        int colorMuted = ContextCompat.getColor(this, R.color.text_muted);

        int typedLen = Math.min(typed.length(), target.length());
        for (int i = 0; i < target.length(); i++) {
            if (i < typedLen) {
                if (typed.charAt(i) == target.charAt(i)) {
                    builder.setSpan(new ForegroundColorSpan(colorCorrect), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                } else {
                    builder.setSpan(new ForegroundColorSpan(colorWrong), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    builder.setSpan(new BackgroundColorSpan(colorWrongBg), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            } else if (i == typedLen && !engine.isCompleted()) {
                builder.setSpan(new ForegroundColorSpan(colorMuted), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                builder.setSpan(new BackgroundColorSpan(colorCursorBg), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else {
                builder.setSpan(new ForegroundColorSpan(colorMuted), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }

        tvTargetSentence.setText(builder);
    }
}
