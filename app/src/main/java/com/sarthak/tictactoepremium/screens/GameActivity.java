package com.sarthak.tictactoepremium.screens;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.sarthak.tictactoepremium.R;

import java.util.ArrayList;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private Button[] cells = new Button[9];
    private TextView tvTurn;

    private char[] board = new char[9];

    private boolean xTurn = true;
    private boolean gameOver = false;
    private boolean isAIThinking = false;
    private boolean resultRecorded = false;

    private String gameMode;
    private String aiDifficulty;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private final int[][] winningCombinations = {
            {0, 1, 2},
            {3, 4, 5},
            {6, 7, 8},
            {0, 3, 6},
            {1, 4, 7},
            {2, 5, 8},
            {0, 4, 8},
            {2, 4, 6}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        tvTurn = findViewById(R.id.tvTurn);

        gameMode = getIntent().getStringExtra("GAME_MODE");
        aiDifficulty = getIntent().getStringExtra("AI_DIFFICULTY");

        if (gameMode == null) {
            gameMode = "OFFLINE";
        }

        if (aiDifficulty == null) {
            aiDifficulty = "EASY";
        }

        cells[0] = findViewById(R.id.cell0);
        cells[1] = findViewById(R.id.cell1);
        cells[2] = findViewById(R.id.cell2);
        cells[3] = findViewById(R.id.cell3);
        cells[4] = findViewById(R.id.cell4);
        cells[5] = findViewById(R.id.cell5);
        cells[6] = findViewById(R.id.cell6);
        cells[7] = findViewById(R.id.cell7);
        cells[8] = findViewById(R.id.cell8);

        for (int i = 0; i < 9; i++) {
            final int position = i;
            cells[i].setOnClickListener(v -> makeMove(position));
        }

        Button btnRestart = findViewById(R.id.btnRestart);
        btnRestart.setOnClickListener(v -> restartGame());

        updateTurnText();
    }

    private void makeMove(int position) {

        if (gameOver || isAIThinking || board[position] != '\0') {
            return;
        }

        if (gameMode.equals("AI") && !xTurn) {
            return;
        }

        char currentPlayer = xTurn ? 'X' : 'O';

        placeMove(position, currentPlayer);

        if (checkWinner()) {
            finishGame(currentPlayer);
            return;
        }

        if (checkDraw()) {
            finishDraw();
            return;
        }

        xTurn = !xTurn;

        if (gameMode.equals("AI")) {
            startAIMove();
        } else {
            updateTurnText();
        }
    }

    private void placeMove(int position, char player) {

        board[position] = player;

        cells[position].setText(String.valueOf(player));

        if (player == 'X') {
            cells[position].setTextColor(Color.parseColor("#A78BFA"));
        } else {
            cells[position].setTextColor(Color.parseColor("#38BDF8"));
        }
    }

    private void startAIMove() {

        isAIThinking = true;
        tvTurn.setText("AI IS THINKING...");

        for (Button cell : cells) {
            cell.setEnabled(false);
        }

        handler.postDelayed(() -> {

            if (gameOver || isFinishing()) {
                return;
            }

            int aiPosition;

            switch (aiDifficulty) {
                case "HARD":
                    aiPosition = findBestMove();
                    break;

                case "MEDIUM":
                    aiPosition = findMediumMove();
                    break;

                default:
                    aiPosition = findRandomMove();
                    break;
            }

            if (aiPosition != -1) {
                placeMove(aiPosition, 'O');
            }

            isAIThinking = false;

            if (checkWinner()) {
                finishGame('O');
                return;
            }

            if (checkDraw()) {
                finishDraw();
                return;
            }

            xTurn = true;

            updateTurnText();
            enableEmptyCells();

        }, 500);
    }

    // EASY: Random move.
    private int findRandomMove() {

        ArrayList<Integer> availableMoves = new ArrayList<>();

        for (int i = 0; i < 9; i++) {
            if (board[i] == '\0') {
                availableMoves.add(i);
            }
        }

        if (availableMoves.isEmpty()) {
            return -1;
        }

        return availableMoves.get(
                random.nextInt(availableMoves.size())
        );
    }

    // MEDIUM: Win, block or play randomly.
    private int findMediumMove() {

        int winningMove = findWinningMove('O');

        if (winningMove != -1) {
            return winningMove;
        }

        int blockingMove = findWinningMove('X');

        if (blockingMove != -1) {
            return blockingMove;
        }

        return findRandomMove();
    }

    private int findWinningMove(char player) {

        for (int i = 0; i < 9; i++) {

            if (board[i] == '\0') {

                board[i] = player;

                boolean wins = hasWinner(player);

                board[i] = '\0';

                if (wins) {
                    return i;
                }
            }
        }

        return -1;
    }

    // HARD: Minimax algorithm.
    private int findBestMove() {

        int bestScore = Integer.MIN_VALUE;
        int bestMove = -1;

        for (int i = 0; i < 9; i++) {

            if (board[i] == '\0') {

                board[i] = 'O';

                int score = minimax(false);

                board[i] = '\0';

                if (score > bestScore) {
                    bestScore = score;
                    bestMove = i;
                }
            }
        }

        return bestMove;
    }

    private int minimax(boolean maximizing) {

        if (hasWinner('O')) {
            return 10;
        }

        if (hasWinner('X')) {
            return -10;
        }

        if (checkDraw()) {
            return 0;
        }

        if (maximizing) {

            int bestScore = Integer.MIN_VALUE;

            for (int i = 0; i < 9; i++) {

                if (board[i] == '\0') {

                    board[i] = 'O';

                    int score = minimax(false);

                    board[i] = '\0';

                    bestScore = Math.max(bestScore, score);
                }
            }

            return bestScore;

        } else {

            int bestScore = Integer.MAX_VALUE;

            for (int i = 0; i < 9; i++) {

                if (board[i] == '\0') {

                    board[i] = 'X';

                    int score = minimax(true);

                    board[i] = '\0';

                    bestScore = Math.min(bestScore, score);
                }
            }

            return bestScore;
        }
    }

    private boolean hasWinner(char player) {

        for (int[] combination : winningCombinations) {

            int a = combination[0];
            int b = combination[1];
            int c = combination[2];

            if (board[a] == player &&
                    board[b] == player &&
                    board[c] == player) {
                return true;
            }
        }

        return false;
    }

    private boolean checkWinner() {
        return hasWinner('X') || hasWinner('O');
    }

    private boolean checkDraw() {

        for (int i = 0; i < 9; i++) {
            if (board[i] == '\0') {
                return false;
            }
        }

        return true;
    }

    // Save statistics and XP.
    private void recordGameResult(String result) {

        if (resultRecorded) {
            return;
        }

        resultRecorded = true;

        android.content.SharedPreferences preferences =
                getSharedPreferences("game_stats", MODE_PRIVATE);

        String modePrefix = gameMode.equals("AI") ? "ai_" : "offline_";

        int total = preferences.getInt(result, 0);
        int modeTotal = preferences.getInt(modePrefix + result, 0);

        // Calculate XP reward.
        int xpReward;

        if (result.equals("wins")) {
            xpReward = 50;
        } else if (result.equals("draws")) {
            xpReward = 30;
        } else {
            xpReward = 20;
        }

        // Read existing XP.
        int currentXP = preferences.getInt("total_xp", 0);

        // Save everything together.
        preferences.edit()
                .putInt(result, total + 1)
                .putInt(modePrefix + result, modeTotal + 1)
                .putInt("total_xp", currentXP + xpReward)
                .apply();
    }

    private void finishGame(char winner) {

        gameOver = true;
        isAIThinking = false;

        if (winner == 'X') {
            recordGameResult("wins");
        } else {
            recordGameResult("losses");
        }

        if (gameMode.equals("AI")) {

            if (winner == 'X') {
                tvTurn.setText("YOU WIN! +50 XP");
            } else {
                tvTurn.setText("AI WINS! +20 XP");
            }

        } else {
            tvTurn.setText("PLAYER " + winner + " WINS!");
        }

        disableAllCells();
    }

    private void finishDraw() {

        gameOver = true;
        isAIThinking = false;

        recordGameResult("draws");

        tvTurn.setText("IT'S A DRAW! +30 XP");

        disableAllCells();
    }

    private void updateTurnText() {

        if (gameMode.equals("AI")) {
            tvTurn.setText("YOUR TURN (X)");
        } else {
            tvTurn.setText(
                    xTurn ? "PLAYER X'S TURN" : "PLAYER O'S TURN"
            );
        }
    }

    private void enableEmptyCells() {

        for (int i = 0; i < 9; i++) {
            cells[i].setEnabled(board[i] == '\0');
        }
    }

    private void disableAllCells() {

        for (Button cell : cells) {
            cell.setEnabled(false);
        }
    }

    private void restartGame() {

        handler.removeCallbacksAndMessages(null);

        board = new char[9];

        xTurn = true;
        gameOver = false;
        isAIThinking = false;
        resultRecorded = false;

        for (int i = 0; i < 9; i++) {
            cells[i].setText("");
            cells[i].setEnabled(true);
            cells[i].setTextColor(Color.WHITE);
        }

        updateTurnText();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
