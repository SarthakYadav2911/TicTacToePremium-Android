package com.sarthak.tictactoepremium;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.sarthak.tictactoepremium.screens.AISetupActivity;
import com.sarthak.tictactoepremium.screens.GameActivity;
import com.sarthak.tictactoepremium.screens.MatchHistoryActivity;
import com.sarthak.tictactoepremium.screens.OnlineSetupActivity;
import com.sarthak.tictactoepremium.screens.ProfileActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvHomePlayerName;
    private TextView tvHomeLevel;
    private TextView tvHomeWins;
    private TextView tvHomeMatches;
    private TextView tvHomeWinRate;

    private TextView tvHomeXp;
    private TextView tvXpNext;
    private ProgressBar progressXp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        View mainView = findViewById(R.id.main);

        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );

            return insets;
        });

        tvHomePlayerName = findViewById(R.id.tvHomePlayerName);
        tvHomeLevel = findViewById(R.id.tvHomeLevel);
        tvHomeWins = findViewById(R.id.tvHomeWins);
        tvHomeMatches = findViewById(R.id.tvHomeMatches);
        tvHomeWinRate = findViewById(R.id.tvHomeWinRate);

        tvHomeXp = findViewById(R.id.tvHomeXp);
        tvXpNext = findViewById(R.id.tvXpNext);
        progressXp = findViewById(R.id.progressXp);

        Button btnOffline = findViewById(R.id.btnOffline);
        Button btnAI = findViewById(R.id.btnAI);
        Button btnOnline = findViewById(R.id.btnOnline);
        Button btnMatchHistory = findViewById(R.id.btnMatchHistory);

        View tvProfile = findViewById(R.id.tvProfile);
        View navHistory = findViewById(R.id.navHistory);
        View navProfile = findViewById(R.id.navProfile);

        btnOffline.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, GameActivity.class))
        );

        btnAI.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AISetupActivity.class))
        );

        btnOnline.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, OnlineSetupActivity.class))
        );

        btnMatchHistory.setOnClickListener(v -> openMatchHistory());
        navHistory.setOnClickListener(v -> openMatchHistory());

        tvProfile.setOnClickListener(v -> openProfile());
        navProfile.setOnClickListener(v -> openProfile());

        startArenaAnimation(R.id.tvHeroX, 1.0f);
        startArenaAnimation(R.id.tvHeroO, 1.12f);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateHomeDashboard();
    }

    private void updateHomeDashboard() {

        String playerName = getSharedPreferences(
                "TicTacToePremium",
                MODE_PRIVATE
        ).getString("playerName", "PLAYER");

        if (playerName == null || playerName.trim().isEmpty()) {
            playerName = "PLAYER";
        }

        tvHomePlayerName.setText(playerName.toUpperCase());

        android.content.SharedPreferences preferences =
                getSharedPreferences("game_stats", MODE_PRIVATE);

        int wins = preferences.getInt("wins", 0);
        int losses = preferences.getInt("losses", 0);
        int draws = preferences.getInt("draws", 0);
        int totalXP = preferences.getInt("total_xp", 0);

        int totalMatches = wins + losses + draws;

        int winRate = totalMatches == 0
                ? 0
                : (wins * 100) / totalMatches;

        tvHomeWins.setText(String.valueOf(wins));
        tvHomeMatches.setText(String.valueOf(totalMatches));
        tvHomeWinRate.setText(winRate + "%");

        updateXPProgress(totalXP);
    }

    private void updateXPProgress(int totalXP) {

        int level = (totalXP / 100) + 1;
        int currentLevelXP = totalXP % 100;
        int xpRemaining = 100 - currentLevelXP;

        tvHomeLevel.setText(
                "LEVEL " + level + "  •  " + getLevelTitle(level)
        );

        tvHomeXp.setText(totalXP + " TOTAL XP");

        tvXpNext.setText(
                currentLevelXP + " / 100 XP  •  " +
                        xpRemaining + " XP TO NEXT LEVEL"
        );

        progressXp.setMax(100);
        progressXp.setProgress(currentLevelXP);

        checkForLevelUp(level);
    }

    private void checkForLevelUp(int currentLevel) {

        android.content.SharedPreferences preferences =
                getSharedPreferences("game_stats", MODE_PRIVATE);

        String currentRank = getLevelTitle(currentLevel);

        // First launch: save the current level as the starting point.
        // This prevents old levels from triggering unwanted popups.
        if (!preferences.contains("celebrated_level")) {

            preferences.edit()
                    .putInt("celebrated_level", currentLevel)
                    .putString("celebrated_rank", currentRank)
                    .apply();

            return;
        }

        int previousLevel = preferences.getInt(
                "celebrated_level",
                currentLevel
        );

        String previousRank = preferences.getString(
                "celebrated_rank",
                currentRank
        );

        if (currentLevel > previousLevel) {

            boolean rankUnlocked = !currentRank.equals(previousRank);

            // Save immediately so the same celebration does not repeat.
            preferences.edit()
                    .putInt("celebrated_level", currentLevel)
                    .putString("celebrated_rank", currentRank)
                    .apply();

            showLevelUpDialog(currentLevel, currentRank, rankUnlocked);
        }
    }

    private void showLevelUpDialog(
            int level,
            String rank,
            boolean rankUnlocked
    ) {

        String message = "Congratulations!\n\n" +
                "You have reached LEVEL " + level + "!";

        if (rankUnlocked) {
            message += "\n\n🏆 RANK UNLOCKED!\n" +
                    "Your new rank is " + rank + "!";
        } else {
            message += "\n\nKeep playing to unlock your next rank!";
        }

        new AlertDialog.Builder(this)
                .setTitle("🎉 LEVEL UP!")
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("LET'S PLAY!", (dialog, which) ->
                        dialog.dismiss()
                )
                .show();
    }

    private String getLevelTitle(int level) {

        if (level >= 30) {
            return "LEGEND";
        } else if (level >= 20) {
            return "MASTER";
        } else if (level >= 10) {
            return "VETERAN";
        } else if (level >= 5) {
            return "FIGHTER";
        } else {
            return "ROOKIE";
        }
    }

    private void startArenaAnimation(int viewId, float scale) {

        View view = findViewById(viewId);

        ObjectAnimator animator = ObjectAnimator.ofPropertyValuesHolder(
                view,
                android.animation.PropertyValuesHolder.ofFloat(
                        View.SCALE_X, 1.0f, scale
                ),
                android.animation.PropertyValuesHolder.ofFloat(
                        View.SCALE_Y, 1.0f, scale
                ),
                android.animation.PropertyValuesHolder.ofFloat(
                        View.ALPHA, 0.75f, 1.0f
                )
        );

        animator.setDuration(1400);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.start();
    }

    private void openMatchHistory() {
        startActivity(
                new Intent(MainActivity.this, MatchHistoryActivity.class)
        );
    }

    private void openProfile() {
        startActivity(
                new Intent(MainActivity.this, ProfileActivity.class)
        );
    }
}
