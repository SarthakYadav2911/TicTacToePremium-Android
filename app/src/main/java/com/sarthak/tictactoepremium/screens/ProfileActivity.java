
package com.sarthak.tictactoepremium.screens;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.sarthak.tictactoepremium.R;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvWins, tvLosses, tvDraws;
    private TextView tvWinRate, tvMatches, tvLevel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvWins = findViewById(R.id.tvWins);
        tvLosses = findViewById(R.id.tvLosses);
        tvDraws = findViewById(R.id.tvDraws);
        tvWinRate = findViewById(R.id.tvWinRate);
        tvMatches = findViewById(R.id.tvMatches);
        tvLevel = findViewById(R.id.tvLevel);

        Button btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        loadPlayerStats();
    }

    private void loadPlayerStats() {

        SharedPreferences preferences =
                getSharedPreferences("game_stats", MODE_PRIVATE);

        int wins = preferences.getInt("wins", 0);
        int losses = preferences.getInt("losses", 0);
        int draws = preferences.getInt("draws", 0);

        int totalMatches = wins + losses + draws;

        int winRate = totalMatches == 0
                ? 0
                : (wins * 100) / totalMatches;

        tvWins.setText(String.valueOf(wins));
        tvLosses.setText(String.valueOf(losses));
        tvDraws.setText(String.valueOf(draws));

        tvWinRate.setText(winRate + "%");
        tvMatches.setText(String.valueOf(totalMatches));

        int level = (wins / 5) + 1;
        tvLevel.setText("LEVEL " + level);
    }
}
