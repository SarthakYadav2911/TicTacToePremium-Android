
package com.sarthak.tictactoepremium.screens;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.sarthak.tictactoepremium.R;

public class GameActivity extends AppCompatActivity {

    private Button[] cells = new Button[9];
    private TextView tvTurn;

    private char[] board = new char[9];

    private boolean xTurn = true;
    private boolean gameOver = false;

    // All 8 possible winning combinations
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

        // Connect all 9 buttons
        cells[0] = findViewById(R.id.cell0);
        cells[1] = findViewById(R.id.cell1);
        cells[2] = findViewById(R.id.cell2);
        cells[3] = findViewById(R.id.cell3);
        cells[4] = findViewById(R.id.cell4);
        cells[5] = findViewById(R.id.cell5);
        cells[6] = findViewById(R.id.cell6);
        cells[7] = findViewById(R.id.cell7);
        cells[8] = findViewById(R.id.cell8);

        // Handle cell clicks
        for (int i = 0; i < 9; i++) {

            final int position = i;

            cells[i].setOnClickListener(v -> makeMove(position));
        }

        // Restart button
        Button btnRestart = findViewById(R.id.btnRestart);

        btnRestart.setOnClickListener(v -> restartGame());
    }

    // Handle a player's move
    private void makeMove(int position) {

        // Ignore invalid moves
        if (gameOver || board[position] != '\0') {
            return;
        }

        char currentPlayer = xTurn ? 'X' : 'O';

        board[position] = currentPlayer;

        cells[position].setText(String.valueOf(currentPlayer));

        // Different colors for X and O
        if (currentPlayer == 'X') {
            cells[position].setTextColor(Color.parseColor("#A78BFA"));
        } else {
            cells[position].setTextColor(Color.parseColor("#38BDF8"));
        }

        // Check winner
        if (checkWinner()) {

            tvTurn.setText("PLAYER " + currentPlayer + " WINS!");

            gameOver = true;
            return;
        }

        // Check draw
        if (checkDraw()) {

            tvTurn.setText("IT'S A DRAW!");

            gameOver = true;
            return;
        }

        // Switch player
        xTurn = !xTurn;

        if (xTurn) {
            tvTurn.setText("PLAYER X'S TURN");
        } else {
            tvTurn.setText("PLAYER O'S TURN");
        }
    }

    // Check all winning combinations
    private boolean checkWinner() {

        for (int[] combination : winningCombinations) {

            int a = combination[0];
            int b = combination[1];
            int c = combination[2];

            if (board[a] != '\0' &&
                    board[a] == board[b] &&
                    board[b] == board[c]) {

                return true;
            }
        }

        return false;
    }

    // Check whether the board is full
    private boolean checkDraw() {

        for (int i = 0; i < 9; i++) {

            if (board[i] == '\0') {
                return false;
            }
        }

        return true;
    }

    // Restart the game
    private void restartGame() {

        board = new char[9];

        xTurn = true;
        gameOver = false;

        for (int i = 0; i < 9; i++) {

            cells[i].setText("");
            cells[i].setEnabled(true);
        }

        tvTurn.setText("PLAYER X'S TURN");
    }
}
