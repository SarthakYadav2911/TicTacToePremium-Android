package com.sarthak.tictactoepremium.screens;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.sarthak.tictactoepremium.R;
import com.sarthak.tictactoepremium.api.ApiClient;
import com.sarthak.tictactoepremium.models.RoomResponse;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

import retrofit2.Call;
import retrofit2.Callback;

import java.util.concurrent.TimeUnit;

public class OnlineGameActivity extends AppCompatActivity {

    private Button[] cells = new Button[9];
    private TextView tvTurn;
    private Button btnRestart;

    private String roomCode;
    private String playerId;

    private char[] board = new char[9];
    private char mySymbol;

    private WebSocket webSocket;
    private OkHttpClient client;

    // Stores the latest room state received from the server.
    private RoomResponse latestRoom;

    private final Gson gson = new Gson();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    private volatile boolean connected = false;
    private boolean gameOver = false;
    private boolean rematchRequestInProgress = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        roomCode = getIntent().getStringExtra("ROOM_CODE");
        playerId = getIntent().getStringExtra("PLAYER_ID");

        if (roomCode == null || playerId == null) {
            Toast.makeText(this,
                    "Invalid room details",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        tvTurn = findViewById(R.id.tvTurn);

        int[] ids = {
                R.id.cell0, R.id.cell1, R.id.cell2,
                R.id.cell3, R.id.cell4, R.id.cell5,
                R.id.cell6, R.id.cell7, R.id.cell8
        };

        for (int i = 0; i < 9; i++) {

            final int position = i;

            cells[i] = findViewById(ids[i]);
            board[i] = '-';

            cells[i].setEnabled(false);

            cells[i].setOnClickListener(
                    v -> makeMove(position)
            );
        }

        btnRestart = findViewById(R.id.btnRestart);

        btnRestart.setText("BACK TO HOME");

        btnRestart.setOnClickListener(v -> {

            if (gameOver) {
                acceptRematch();
            } else {
                finish();
            }
        });

        tvTurn.setText("Connecting to room " + roomCode);

        String roomData =
                getIntent().getStringExtra("ROOM_DATA");

        if (roomData != null) {

            try {

                RoomResponse initialRoom =
                        gson.fromJson(roomData, RoomResponse.class);

                updateGame(initialRoom);

            } catch (Exception e) {

                Toast.makeText(this,
                        "Unable to load room data",
                        Toast.LENGTH_LONG).show();
            }
        }

        connectWebSocket();
    }

    // Connect to Spring Boot WebSocket.
    private void connectWebSocket() {

        client = new OkHttpClient.Builder()
                .readTimeout(0, TimeUnit.MILLISECONDS)
                .build();

        Request request = new Request.Builder()
                .url(ApiClient.getWebSocketUrl())
                .build();

        webSocket = client.newWebSocket(
                request,
                new WebSocketListener() {

                    @Override
                    public void onOpen(WebSocket socket, Response response) {

                        String connectFrame =
                                "CONNECT\n" +
                                        "accept-version:1.2\n\n" +
                                        "\u0000";

                        socket.send(connectFrame);
                    }

                    @Override
                    public void onMessage(WebSocket socket, String message) {

                        if (message.startsWith("CONNECTED")) {

                            connected = true;

                            String subscribeFrame =
                                    "SUBSCRIBE\n" +
                                            "id:sub-0\n" +
                                            "destination:/topic/rooms/" + roomCode +
                                            "\n\n" +
                                            "\u0000";

                            socket.send(subscribeFrame);

                            // Refresh the board after WebSocket connection.
                            mainHandler.post(() -> {

                                if (latestRoom != null) {
                                    updateGame(latestRoom);
                                } else {
                                    tvTurn.setText(
                                            "Connected to room " + roomCode
                                    );
                                }
                            });
                        }

                        else if (message.startsWith("MESSAGE")) {

                            int bodyStart = message.indexOf("\n\n");

                            if (bodyStart != -1) {

                                String body = message.substring(bodyStart + 2)
                                        .replace("\u0000", "")
                                        .trim();

                                try {

                                    RoomResponse room =
                                            gson.fromJson(body, RoomResponse.class);

                                    mainHandler.post(() -> updateGame(room));

                                } catch (Exception e) {

                                    mainHandler.post(() ->
                                            Toast.makeText(
                                                    OnlineGameActivity.this,
                                                    "Unable to read game update",
                                                    Toast.LENGTH_SHORT
                                            ).show()
                                    );
                                }
                            }
                        }

                        else if (message.startsWith("ERROR")) {

                            mainHandler.post(() ->
                                    Toast.makeText(
                                            OnlineGameActivity.this,
                                            "Server rejected the game request",
                                            Toast.LENGTH_LONG
                                    ).show()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            WebSocket socket,
                            Throwable t,
                            Response response) {

                        connected = false;

                        mainHandler.post(() -> {

                            if (!isFinishing() && !isDestroyed()) {

                                tvTurn.setText("Connection lost");

                                Toast.makeText(
                                        OnlineGameActivity.this,
                                        "WebSocket error: " + t.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        });
                    }

                    @Override
                    public void onClosed(
                            WebSocket socket,
                            int code,
                            String reason) {

                        connected = false;
                    }
                });
    }

    // Send a move to the backend.
    private void makeMove(int position) {

        if (!connected) {

            Toast.makeText(this,
                    "Not connected to server",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        if (gameOver || board[position] != '-') {
            return;
        }

        String moveJson =
                "{"
                        + "\"roomCode\":\"" + roomCode + "\","
                        + "\"playerId\":\"" + playerId + "\","
                        + "\"position\":" + position
                        + "}";

        String sendFrame =
                "SEND\n" +
                        "destination:/app/game.move\n" +
                        "content-type:application/json\n\n" +
                        moveJson +
                        "\u0000";

        webSocket.send(sendFrame);
    }

    // Player accepts a rematch.
    private void acceptRematch() {

        if (rematchRequestInProgress) {
            return;
        }

        rematchRequestInProgress = true;
        btnRestart.setEnabled(false);
        btnRestart.setText("PLEASE WAIT...");

        ApiClient.getRoomApi()
                .acceptRematch(roomCode, playerId)
                .enqueue(new Callback<RoomResponse>() {

                    @Override
                    public void onResponse(
                            Call<RoomResponse> call,
                            retrofit2.Response<RoomResponse> response) {

                        rematchRequestInProgress = false;

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        if (response.isSuccessful() && response.body() != null) {

                            updateGame(response.body());

                            Toast.makeText(
                                    OnlineGameActivity.this,
                                    "Rematch request sent!",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            btnRestart.setEnabled(true);
                            btnRestart.setText("PLAY AGAIN");

                            Toast.makeText(
                                    OnlineGameActivity.this,
                                    "Unable to accept rematch",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<RoomResponse> call,
                            Throwable t) {

                        rematchRequestInProgress = false;

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        btnRestart.setEnabled(true);
                        btnRestart.setText("PLAY AGAIN");

                        Toast.makeText(
                                OnlineGameActivity.this,
                                "Connection error: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // Update the board using the server's response.
    private void updateGame(RoomResponse room) {

        if (room == null || isFinishing() || isDestroyed()) {
            return;
        }

        // Always remember the latest server state.
        latestRoom = room;

        String player1 = room.getPlayer1();
        String player2 = room.getPlayer2();

        if (playerId.equals(player1)) {
            mySymbol = 'X';
        } else if (playerId.equals(player2)) {
            mySymbol = 'O';
        } else {
            tvTurn.setText("You are not a player in this room");
            return;
        }

        String boardState = room.getBoardState();

        if (boardState != null && boardState.length() == 9) {
            for (int i = 0; i < 9; i++) {
                board[i] = boardState.charAt(i);
                cells[i].setText(
                        board[i] == '-'
                                ? ""
                                : String.valueOf(board[i])
                );
            }
        }

        String status = room.getStatus();

        if ("COMPLETED".equals(status)) {

            gameOver = true;

            for (Button cell : cells) {
                cell.setEnabled(false);
            }

            String winner = room.getWinner();

            if ("DRAW".equals(winner)) {
                tvTurn.setText("GAME DRAW!");
            } else if (playerId.equals(winner)) {
                tvTurn.setText("YOU WON!");
            } else {
                tvTurn.setText("YOU LOST!");
            }

            boolean iAccepted;
            boolean opponentAccepted;

            if (playerId.equals(player1)) {
                iAccepted = room.isPlayer1RematchAccepted();
                opponentAccepted = room.isPlayer2RematchAccepted();
            } else {
                iAccepted = room.isPlayer2RematchAccepted();
                opponentAccepted = room.isPlayer1RematchAccepted();
            }

            if (iAccepted) {
                btnRestart.setText("WAITING FOR OPPONENT...");
                btnRestart.setEnabled(false);
                tvTurn.append("\nWaiting for opponent to accept...");
            } else {
                btnRestart.setText("PLAY AGAIN");
                btnRestart.setEnabled(!rematchRequestInProgress);

                if (opponentAccepted) {
                    tvTurn.append("\nOpponent wants a rematch!");
                }
            }

        } else if ("WAITING".equals(status)) {

            gameOver = false;

            for (Button cell : cells) {
                cell.setEnabled(false);
            }

            tvTurn.setText("WAITING FOR OPPONENT...");

            btnRestart.setText("BACK TO HOME");
            btnRestart.setEnabled(true);

        } else if ("PLAYING".equals(status)) {

            gameOver = false;
            rematchRequestInProgress = false;

            for (int i = 0; i < 9; i++) {
                cells[i].setEnabled(
                        connected &&
                                playerId.equals(room.getCurrentTurn()) &&
                                board[i] == '-'
                );
            }

            if (playerId.equals(room.getCurrentTurn())) {
                tvTurn.setText("YOUR TURN (" + mySymbol + ")");
            } else {
                tvTurn.setText("OPPONENT'S TURN");
            }

            btnRestart.setText("BACK TO HOME");
            btnRestart.setEnabled(true);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        connected = false;

        if (webSocket != null) {
            webSocket.close(1000, "Leaving game");
        }

        if (client != null) {
            client.dispatcher().executorService().shutdown();
        }

        mainHandler.removeCallbacksAndMessages(null);
    }
}
