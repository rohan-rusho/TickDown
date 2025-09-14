package gbstorysaver.gbtoolkit.gbwhatdownload.latestgb.newsaver;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class MainActivity extends AppCompatActivity {

    private EditText inputSeconds;
    private TextView timerDisplay, timerPlaceholder;
    private AppCompatButton btnStart, btnPause, btnResume, btnStop, btnReset;

    private CountDownTimer countDownTimer;
    private long timeLeftInMillis = 0;
    private boolean isPaused = false;
    private boolean isRunning = false;
    private MediaPlayer beepPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputSeconds = findViewById(R.id.inputSeconds);
        timerDisplay = findViewById(R.id.timerDisplay);
        timerPlaceholder = findViewById(R.id.timerPlaceholder);
        btnStart = findViewById(R.id.btnStart);
        btnPause = findViewById(R.id.btnPause);
        btnResume = findViewById(R.id.btnResume);
        btnStop = findViewById(R.id.btnStop);
        btnReset = findViewById(R.id.btnReset);

        btnPause.setVisibility(View.GONE);
        btnResume.setVisibility(View.GONE);
        btnStop.setVisibility(View.GONE);

        btnStart.setOnClickListener(v -> startTimer());
        btnPause.setOnClickListener(v -> pauseTimer());
        btnResume.setOnClickListener(v -> resumeTimer());
        btnStop.setOnClickListener(v -> stopTimer());

        btnReset.setOnClickListener(v -> showResetConfirmation());
    }

    private void startTimer() {
        String input = inputSeconds.getText().toString().trim();
        if (TextUtils.isEmpty(input)) {
            Toast.makeText(this, "Please enter seconds", Toast.LENGTH_SHORT).show();
            return;
        }
        long seconds = Long.parseLong(input);
        if (seconds <= 0) {
            Toast.makeText(this, "Enter a value greater than 0", Toast.LENGTH_SHORT).show();
            return;
        }
        timeLeftInMillis = seconds * 1000;
        updateTimerDisplay();
        timerPlaceholder.setText("Counting down...");
        btnStart.setVisibility(View.GONE);
        btnPause.setVisibility(View.VISIBLE);
        btnResume.setVisibility(View.GONE);
        btnStop.setVisibility(View.VISIBLE);
        inputSeconds.setEnabled(false);
        isPaused = false;
        isRunning = true;
        startCountDown();
    }

    private void startCountDown() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerDisplay();
            }
            public void onFinish() {
                timeLeftInMillis = 0;
                updateTimerDisplay();
                timerPlaceholder.setText("Time's up!");
                playBeep();
                btnPause.setVisibility(View.GONE);
                btnResume.setVisibility(View.GONE);
                btnStop.setVisibility(View.GONE);
                btnStart.setVisibility(View.VISIBLE);
                inputSeconds.setEnabled(true);
                isRunning = false;
            }
        }.start();
    }

    private void pauseTimer() {
        if (isRunning) {
            countDownTimer.cancel();
            isPaused = true;
            isRunning = false;
            btnPause.setVisibility(View.GONE);
            btnResume.setVisibility(View.VISIBLE);
            timerPlaceholder.setText("Paused");
        }
    }

    private void resumeTimer() {
        if (isPaused) {
            isPaused = false;
            isRunning = true;
            btnPause.setVisibility(View.VISIBLE);
            btnResume.setVisibility(View.GONE);
            timerPlaceholder.setText("Counting down...");
            startCountDown();
        }
    }

    private void stopTimer() {
        if (isRunning || isPaused) {
            if (countDownTimer != null) countDownTimer.cancel();
            isRunning = false;
            isPaused = false;
            timeLeftInMillis = 0;
            timerDisplay.setText("");
            timerPlaceholder.setText("Timer stopped");
            btnPause.setVisibility(View.GONE);
            btnResume.setVisibility(View.GONE);
            btnStop.setVisibility(View.GONE);
            btnStart.setVisibility(View.VISIBLE);
            inputSeconds.setEnabled(true);
        }
    }

    private void resetAll() {
        if (countDownTimer != null) countDownTimer.cancel();
        timerDisplay.setText("");
        timerPlaceholder.setText("Timer will appear here");
        inputSeconds.setText("");
        inputSeconds.setEnabled(true);
        btnStart.setVisibility(View.VISIBLE);
        btnPause.setVisibility(View.GONE);
        btnResume.setVisibility(View.GONE);
        btnStop.setVisibility(View.GONE);
        isPaused = false;
        isRunning = false;
        timeLeftInMillis = 0;
    }

    private void showResetConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Reset Timer")
                .setMessage("Are you sure you want to reset everything?")
                .setPositiveButton("Yes", (dialog, which) -> resetAll())
                .setNegativeButton("No", null)
                .show();
    }

    private void updateTimerDisplay() {
        int seconds = (int) (timeLeftInMillis / 1000);
        int mins = seconds / 60;
        int secs = seconds % 60;
        String time = String.format("%02d:%02d", mins, secs);
        timerDisplay.setText(time);
    }

    private void playBeep() {
        try {
            beepPlayer = MediaPlayer.create(this, android.provider.Settings.System.DEFAULT_NOTIFICATION_URI);
            beepPlayer.start();
        } catch (Exception ignored) { }
    }

    @Override
    protected void onDestroy() {
        if (beepPlayer != null) {
            beepPlayer.release();
            beepPlayer = null;
        }
        if (countDownTimer != null) countDownTimer.cancel();
        super.onDestroy();
    }
}