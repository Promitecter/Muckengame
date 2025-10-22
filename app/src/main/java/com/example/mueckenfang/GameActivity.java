package com.example.mueckenfang;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private FrameLayout root;
    private ImageView mosquito;

    private TextView textScore, textTime;
    private int score = 0;

    private final Random rnd = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private static final long MOVE_INTERVAL_MS = 800L;

    private CountDownTimer roundTimer;

    private final Runnable moveTask = new Runnable() {
        @Override public void run() {
            moveMosquitoRandom();
            handler.postDelayed(this, MOVE_INTERVAL_MS);
        }
    };

    private String playerName = "Player";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        String extra = getIntent().getStringExtra("PLAYER_NAME");
        if (extra != null && !extra.trim().isEmpty()) playerName = extra.trim();

        root = findViewById(R.id.gameRoot);
        textScore = findViewById(R.id.textScore);
        textTime  = findViewById(R.id.textTime);

        // Initial anzeigen
        textScore.setText("Score: 0");
        textTime.setText("Zeit: 30");

        // Zurück-Button
        MaterialButton back = findViewById(R.id.buttonBack);
        back.setOnClickListener(v -> finish());

        // Insets fixen
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets sys = insets.getInsets(
                    WindowInsetsCompat.Type.statusBars() | WindowInsetsCompat.Type.displayCutout());
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) back.getLayoutParams();
            int extraPad = dp(16);
            lp.leftMargin = sys.left + extraPad;
            lp.topMargin  = sys.top  + extraPad;
            back.setLayoutParams(lp);
            return insets;
        });

        root.post(() -> {
            addMosquito();
            moveMosquitoRandom();
            handler.postDelayed(moveTask, MOVE_INTERVAL_MS);
            startRoundTimer();
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(moveTask);
        if (roundTimer != null) {
            roundTimer.cancel();
            roundTimer = null;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mosquito != null) {
            handler.postDelayed(moveTask, MOVE_INTERVAL_MS);
            startRoundTimer();
        }
    }

    // --- Spiellogik ---

    private void addMosquito() {
        mosquito = new ImageView(this);
        mosquito.setImageResource(R.drawable.mosquito);

        int sizePx = dp(64);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(sizePx, sizePx);
        mosquito.setLayoutParams(lp);

        mosquito.setOnClickListener(v -> {
            score++;
            textScore.setText("Score: " + score);
            moveMosquitoRandom();
        });

        root.addView(mosquito);
    }

    private void moveMosquitoRandom() {
        if (root.getWidth() == 0 ||
                root.getHeight() == 0 ||
                mosquito.getWidth() == 0 ||
                mosquito.getHeight() == 0) {
            root.post(this::moveMosquitoRandom);
            return;
        }

        int maxX = root.getWidth() - mosquito.getWidth();
        int maxY = root.getHeight() - mosquito.getHeight();

        float x = rnd.nextInt(Math.max(1, maxX + 1));
        float y = rnd.nextInt(Math.max(1, maxY + 1));

        mosquito.setX(x);
        mosquito.setY(y);
    }

    private void startRoundTimer() {
        // Bestehenden Timer stoppen, dann neu starten
        if (roundTimer != null) {
            roundTimer.cancel();
            roundTimer = null;
        }

        roundTimer = new CountDownTimer(30_000, 1000) {
            public void onTick(long millisUntilFinished) {
                int seconds = (int) (millisUntilFinished / 1000);
                textTime.setText("Zeit: " + seconds);
            }

            public void onFinish() {
                handler.removeCallbacks(moveTask);
                showGameOverDialog();
            }
        }.start();
    }

    // Score speichern + Dialog
    private void showGameOverDialog() {
        new HighscoreStore(this).addScore(playerName, score);

        new AlertDialog.Builder(this)
                .setTitle("Game Over")
                .setMessage("Dein Score: " + score)
                .setPositiveButton("Nochmal", (d, w) -> restartGame())
                .setNegativeButton("Beenden", (d, w) -> finish())
                .setCancelable(false)
                .show();
    }

    private void restartGame() {
        score = 0;
        textScore.setText("Score: 0");
        textTime.setText("Zeit: 30");

        handler.removeCallbacks(moveTask);
        handler.postDelayed(moveTask, MOVE_INTERVAL_MS);
        startRoundTimer();
    }

    private int dp(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }
}