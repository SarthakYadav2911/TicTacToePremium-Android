package com.sarthak.tictactoepremium.screens;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.gson.Gson;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.sarthak.tictactoepremium.R;
import com.sarthak.tictactoepremium.api.ApiClient;
import com.sarthak.tictactoepremium.api.RoomApi;
import com.sarthak.tictactoepremium.models.CreateRoomRequest;
import com.sarthak.tictactoepremium.models.JoinRoomRequest;
import com.sarthak.tictactoepremium.models.RoomResponse;

import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OnlineSetupActivity extends AppCompatActivity {

    private Button btnCreateRoom;
    private Button btnJoinRoom;
    private Button btnBack;

    private EditText etPlayerName;

    private RoomApi roomApi;
    private String playerId;
    private String playerName;

    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_online_setup);

        btnCreateRoom = findViewById(R.id.btnCreateRoom);
        btnJoinRoom = findViewById(R.id.btnJoinRoom);
        btnBack = findViewById(R.id.btnBack);
        etPlayerName = findViewById(R.id.etPlayerName);

        roomApi = ApiClient.getRoomApi();

        preferences = getSharedPreferences(
                "TicTacToePremium", MODE_PRIVATE
        );

        playerId = preferences.getString("playerId", null);

        if (playerId == null) {
            playerId = "PLAYER_" + UUID.randomUUID();
            preferences.edit().putString("playerId", playerId).apply();
        }

        playerName = preferences.getString("playerName", "");
        etPlayerName.setText(playerName);

        btnCreateRoom.setOnClickListener(v -> {
            if (savePlayerName()) {
                createRoom();
            }
        });

        btnJoinRoom.setOnClickListener(v -> {
            if (savePlayerName()) {
                showJoinRoomDialog();
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private boolean savePlayerName() {

        playerName = etPlayerName.getText().toString().trim();

        if (playerName.isEmpty()) {
            etPlayerName.setError("Please enter your name");
            etPlayerName.requestFocus();
            return false;
        }

        if (playerName.length() < 2) {
            etPlayerName.setError("Name must contain at least 2 characters");
            etPlayerName.requestFocus();
            return false;
        }

        preferences.edit()
                .putString("playerName", playerName)
                .apply();

        return true;
    }

    private void openOnlineGame(RoomResponse room) {

        Intent intent = new Intent(
                OnlineSetupActivity.this,
                OnlineGameActivity.class
        );

        intent.putExtra("ROOM_CODE", room.getRoomCode());
        intent.putExtra("PLAYER_ID", playerId);
        intent.putExtra("PLAYER_NAME", playerName);
        intent.putExtra("ROOM_DATA", new Gson().toJson(room));

        startActivity(intent);
    }

    private void createRoom() {

        btnCreateRoom.setEnabled(false);
        btnCreateRoom.setText("CREATING ROOM...");

        CreateRoomRequest request = new CreateRoomRequest(playerId, playerName);

        roomApi.createRoom(request).enqueue(new Callback<RoomResponse>() {

            @Override
            public void onResponse(
                    Call<RoomResponse> call,
                    Response<RoomResponse> response) {

                btnCreateRoom.setEnabled(true);
                btnCreateRoom.setText("CREATE ROOM");

                if (response.isSuccessful() && response.body() != null) {

                    RoomResponse room = response.body();

                    new AlertDialog.Builder(OnlineSetupActivity.this)
                            .setTitle("ROOM CREATED!")
                            .setMessage("Share this code with your friend:\n\n"
                                    + room.getRoomCode())
                            .setPositiveButton("START WAITING", (dialog, which) ->
                                    openOnlineGame(room))
                            .setNegativeButton("CANCEL", null)
                            .show();

                } else {
                    Toast.makeText(OnlineSetupActivity.this,
                            "Unable to create room. Please try again.",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(
                    Call<RoomResponse> call,
                    Throwable t) {

                btnCreateRoom.setEnabled(true);
                btnCreateRoom.setText("CREATE ROOM");

                Toast.makeText(OnlineSetupActivity.this,
                        "Connection failed: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showJoinRoomDialog() {

        EditText input = new EditText(this);

        input.setHint("Enter 6-character room code");
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);

        new AlertDialog.Builder(this)
                .setTitle("JOIN ROOM")
                .setMessage("Enter your friend's room code")
                .setView(input)
                .setPositiveButton("JOIN", (dialog, which) -> {

                    String roomCode = input.getText()
                            .toString()
                            .trim()
                            .toUpperCase();

                    if (roomCode.length() != 6) {
                        Toast.makeText(this,
                                "Enter a valid 6-character room code",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    joinRoom(roomCode);
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void joinRoom(String roomCode) {

        btnJoinRoom.setEnabled(false);
        btnJoinRoom.setText("JOINING...");

        JoinRoomRequest request =
                new JoinRoomRequest(roomCode, playerId, playerName);
        roomApi.joinRoom(request).enqueue(new Callback<RoomResponse>() {

            @Override
            public void onResponse(
                    Call<RoomResponse> call,
                    Response<RoomResponse> response) {

                btnJoinRoom.setEnabled(true);
                btnJoinRoom.setText("JOIN ROOM");

                if (response.isSuccessful() && response.body() != null) {

                    openOnlineGame(response.body());

                } else {
                    Toast.makeText(OnlineSetupActivity.this,
                            "Unable to join room. Check the code or room status.",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(
                    Call<RoomResponse> call,
                    Throwable t) {

                btnJoinRoom.setEnabled(true);
                btnJoinRoom.setText("JOIN ROOM");

                Toast.makeText(OnlineSetupActivity.this,
                        "Connection failed: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
