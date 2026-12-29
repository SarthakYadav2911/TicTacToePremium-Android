package com.sarthak.tictactoepremium.screens;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.sarthak.tictactoepremium.R;
import com.sarthak.tictactoepremium.api.ApiClient;
import com.sarthak.tictactoepremium.models.MatchHistoryResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MatchHistoryActivity extends AppCompatActivity {

    private LinearLayout historyContainer;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private String playerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_history);

        historyContainer = findViewById(R.id.historyContainer);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        Button btnBack = findViewById(R.id.btnBack);
        Button btnRefresh = findViewById(R.id.btnRefresh);

        btnBack.setOnClickListener(v -> finish());
        btnRefresh.setOnClickListener(v -> loadMatchHistory());

        SharedPreferences preferences =
                getSharedPreferences("TicTacToePremium", MODE_PRIVATE);

        playerId = preferences.getString("playerId", null);

        if (playerId == null) {
            tvEmpty.setText("No player profile found. Play an online match first.");
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }

        loadMatchHistory();
    }

    private void loadMatchHistory() {

        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        historyContainer.removeAllViews();

        ApiClient.getRoomApi().getMatchHistory(playerId)
                .enqueue(new Callback<List<MatchHistoryResponse>>() {

                    @Override
                    public void onResponse(
                            Call<List<MatchHistoryResponse>> call,
                            Response<List<MatchHistoryResponse>> response) {

                        progressBar.setVisibility(View.GONE);

                        if (!response.isSuccessful() || response.body() == null) {
                            showMessage("Unable to load match history.");
                            return;
                        }

                        List<MatchHistoryResponse> matches = response.body();

                        if (matches.isEmpty()) {
                            showMessage("No completed online matches yet.");
                            return;
                        }

                        for (MatchHistoryResponse match : matches) {
                            addMatchCard(match);
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<MatchHistoryResponse>> call,
                            Throwable t) {

                        progressBar.setVisibility(View.GONE);
                        showMessage("Connection failed. Check your internet connection.");
                    }
                });
    }

    private void showMessage(String message) {
        tvEmpty.setText(message);
        tvEmpty.setVisibility(View.VISIBLE);
    }

    private void addMatchCard(MatchHistoryResponse match) {

        String result;
        int resultColor;

        if ("DRAW".equalsIgnoreCase(match.getWinner())) {
            result = "DRAW";
            resultColor = 0xFFFFC857;
        } else if (playerId.equals(match.getWinner())) {
            result = "YOU WON";
            resultColor = 0xFF36D9A0;
        } else {
            result = "YOU LOST";
            resultColor = 0xFFFF6B81;
        }

        String opponentId = playerId.equals(match.getPlayer1())
                ? match.getPlayer2()
                : match.getPlayer1();

        String opponent = formatPlayerName(opponentId);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        card.setBackgroundColor(0xFF151B35);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(14));
        card.setLayoutParams(cardParams);

        card.addView(createText(result, 20, resultColor, true));

        card.addView(createText(
                "Opponent: " + opponent,
                14, 0xFFFFFFFF, true
        ));

        card.addView(createText(
                "Room: " + match.getRoomCode(),
                12, 0xFFB5BBD0, false
        ));

        card.addView(createText(
                "Final Board: " + match.getFinalBoardState(),
                14, 0xFF8D7BFF, true
        ));

        String completedAt = match.getCompletedAt() == null
                ? "Unknown"
                : match.getCompletedAt().replace("T", " ");

        card.addView(createText(
                "Completed: " + completedAt,
                11, 0xFF8B94AD, false
        ));

        historyContainer.addView(card);
    }

    private String formatPlayerName(String id) {

        if (id == null || id.isEmpty()) {
            return "Unknown Player";
        }

        if (id.startsWith("PLAYER_")) {
            String shortId = id.substring(7);

            if (shortId.length() > 6) {
                shortId = shortId.substring(0, 6);
            }

            return "Opponent (" + shortId + ")";
        }

        return id;
    }

    private TextView createText(
            String value, int size, int color, boolean bold) {

        TextView textView = new TextView(this);
        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(color);
        textView.setGravity(Gravity.START);
        textView.setPadding(0, dp(5), 0, dp(5));

        if (bold) {
            textView.setTypeface(null, android.graphics.Typeface.BOLD);
        }

        return textView;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
