package com.example.tictactoe;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.BounceInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    // Grid cells (using TextView instead of Button for cleaner styling)
    TextView btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9;
    TextView[] cells;

    // UI elements
    TextView tvTurn, tvScoreX, tvScoreO, tvScoreDraw;
    ConfettiView confettiView;

    // Game state
    int flag = 0;       // 0 = X turn, 1 = O turn
    int count = 0;
    boolean gameOver = false;

    // Scores
    int scoreX = 0;
    int scoreO = 0;
    int scoreDraw = 0;

    // Series tracking
    private static final int TOTAL_GAMES = 7;
    private int gamesPlayed = 0;

    // Sound
    private MediaPlayer mp;

    // Colors
    private static final String COLOR_X = "#FF6B6B";
    private static final String COLOR_O = "#4ECDC4";

    // Winning combos: indices into cells[] (0-based)
    private static final int[][] WIN_COMBOS = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8}, // rows
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, // columns
            {0, 4, 8}, {2, 4, 6}              // diagonals
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        init();
    }

    private void init() {
        btn1 = findViewById(R.id.btn1);
        btn2 = findViewById(R.id.btn2);
        btn3 = findViewById(R.id.btn3);
        btn4 = findViewById(R.id.btn4);
        btn5 = findViewById(R.id.btn5);
        btn6 = findViewById(R.id.btn6);
        btn7 = findViewById(R.id.btn7);
        btn8 = findViewById(R.id.btn8);
        btn9 = findViewById(R.id.btn9);

        cells = new TextView[]{btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9};

        tvTurn = findViewById(R.id.tvTurn);
        tvScoreX = findViewById(R.id.tvScoreX);
        tvScoreO = findViewById(R.id.tvScoreO);
        tvScoreDraw = findViewById(R.id.tvScoreDraw);

        confettiView = findViewById(R.id.confettiView);

        mp = MediaPlayer.create(this, R.raw.click_sound);

        updateTurnIndicator();
    }

    public void Check(View view) {
        if (gameOver) return;

        TextView cell = (TextView) view;

        // Only allow tap on empty cell
        if (!cell.getText().toString().isEmpty()) return;

        if (mp != null) mp.start();

        count++;

        String symbol;
        if (flag == 0) {
            symbol = "X";
            cell.setTextColor(Color.parseColor(COLOR_X));
            flag = 1;
        } else {
            symbol = "O";
            cell.setTextColor(Color.parseColor(COLOR_O));
            flag = 0;
        }

        cell.setText(symbol);

        // Pop animation on cell tap
        animateCellPop(cell);

        updateTurnIndicator();

        // Check result after minimum 5 moves
        if (count >= 5) {
            int[] winCombo = getWinCombo();
            if (winCombo != null) {
                String winner = cells[winCombo[0]].getText().toString();
                gameOver = true;
                highlightWinningCells(winCombo);
                updateScore(winner);
                showWinCelebration(winner);
                onGameCompleted(3800);
            } else if (count == 9) {
                // Draw
                gameOver = true;
                scoreDraw++;
                tvScoreDraw.setText(String.valueOf(scoreDraw));
                animateScorePop(tvScoreDraw);
                tvTurn.setText("🤝 It's a Draw!");
                onGameCompleted(2200);
            }
        }
    }

    /** Returns the winning combo array if there's a winner, null otherwise. */
    private int[] getWinCombo() {
        for (int[] combo : WIN_COMBOS) {
            String a = cells[combo[0]].getText().toString();
            String b = cells[combo[1]].getText().toString();
            String c = cells[combo[2]].getText().toString();
            if (!a.isEmpty() && a.equals(b) && b.equals(c)) {
                return combo;
            }
        }
        return null;
    }

    private void updateScore(String winner) {
        if (winner.equals("X")) {
            scoreX++;
            tvScoreX.setText(String.valueOf(scoreX));
            animateScorePop(tvScoreX);
        } else {
            scoreO++;
            tvScoreO.setText(String.valueOf(scoreO));
            animateScorePop(tvScoreO);
        }
    }

    private void highlightWinningCells(int[] combo) {
        for (int idx : combo) {
            cells[idx].setBackground(getDrawable(R.drawable.cell_win_bg));
            animateCellPop(cells[idx]);
        }
    }

    private void showWinCelebration(String winner) {
        String emoji = winner.equals("X") ? "🎉" : "🏆";
        tvTurn.setText(emoji + " Player " + winner + " Wins! " + emoji);

        // Scale-pulse the turn indicator
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(tvTurn, "scaleX", 1f, 1.3f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(tvTurn, "scaleY", 1f, 1.3f, 1f);
        AnimatorSet pulse = new AnimatorSet();
        pulse.playTogether(scaleX, scaleY);
        pulse.setDuration(600);
        pulse.setInterpolator(new OvershootInterpolator());
        pulse.start();

        // Launch confetti
        confettiView.post(() -> confettiView.startConfetti());
    }

    private void scheduleNewGame(long delayMs) {
        new Handler(Looper.getMainLooper()).postDelayed(this::newGame, delayMs);
    }

    public void onNewGame(View view) {
        confettiView.stopConfetti();
        resetScores();
        newGame();
    }

    private void newGame() {
        for (TextView cell : cells) {
            cell.setText("");
            cell.setBackground(getDrawable(R.drawable.cell_ripple));
            cell.setTextColor(Color.WHITE);
        }
        count = 0;
        flag = 0;
        gameOver = false;
        updateTurnIndicator();
    }

    private void onGameCompleted(long delayMs) {
        gamesPlayed++;
        if (gamesPlayed >= TOTAL_GAMES) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                confettiView.stopConfetti();
                showFinalResult();
            }, delayMs);
        } else {
            scheduleNewGame(delayMs);
        }
    }

    private void showFinalResult() {
        String message;
        if (scoreX > scoreO) {
            message = "🏆 Player X Wins the Series! 🏆";
        } else if (scoreO > scoreX) {
            message = "🏆 Player O Wins the Series! 🏆";
        } else {
            message = "🤝 Series Draw! 🤝";
        }
        tvTurn.setText(message);
        tvTurn.setTextColor(Color.WHITE);

        confettiView.post(() -> confettiView.startConfetti());

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            resetScores();
            newGame();
            confettiView.stopConfetti();
        }, 4000);
    }

    private void resetScores() {
        scoreX = 0;
        scoreO = 0;
        scoreDraw = 0;
        gamesPlayed = 0;
        tvScoreX.setText("0");
        tvScoreO.setText("0");
        tvScoreDraw.setText("0");
    }

    private void updateTurnIndicator() {
        if (gameOver) return;
        if (flag == 0) {
            tvTurn.setText("✦ Player X's Turn");
            tvTurn.setTextColor(Color.parseColor(COLOR_X));
        } else {
            tvTurn.setText("✦ Player O's Turn");
            tvTurn.setTextColor(Color.parseColor(COLOR_O));
        }
    }

    // ── Animations ──────────────────────────────────────────────────────────

    private void animateCellPop(View view) {
        ObjectAnimator sx = ObjectAnimator.ofFloat(view, "scaleX", 0.5f, 1.15f, 1f);
        ObjectAnimator sy = ObjectAnimator.ofFloat(view, "scaleY", 0.5f, 1.15f, 1f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(sx, sy);
        set.setDuration(300);
        set.setInterpolator(new BounceInterpolator());
        set.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mp != null) {
            mp.release();
            mp = null;
        }
    }

    private void animateScorePop(View view) {
        ObjectAnimator sx = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.5f, 1f);
        ObjectAnimator sy = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.5f, 1f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(sx, sy);
        set.setDuration(400);
        set.setInterpolator(new OvershootInterpolator());
        set.start();
    }
}
