
package com.sarthak.tictactoepremium.screens;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.text.InputType;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.sarthak.tictactoepremium.R;
import com.sarthak.tictactoepremium.api.ApiClient;
import com.sarthak.tictactoepremium.api.RoomApi;
import com.sarthak.tictactoepremium.models.RoomResponse;
import com.sarthak.tictactoepremium.models.JoinRoomRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OnlineSetupActivity extends AppCompatActivity {

    private Button btnCreateRoom;
    private Button btnJoinRoom;
    private Button btnBack;

    private RoomApi roomApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_online_setup);

        btnCreateRoom = findViewById(R.id.btnCreateRoom);
        btnJoinRoom = findViewById(R.id.btnJoinRoom);
        btnBack = findViewById(R.id.btnBack);

        roomApi = ApiClient.getRoomApi();

        btnCreateRoom.setOnClickListener(v -> createRoom());

        btnJoinRoom.setOnClickListener(v -> showJoinRoomDialog());

        btnBack.setOnClickListener(v -> finish());
    }

    private void createRoom() {

        btnCreateRoom.setEnabled(false);
        btnCreateRoom.setText("CREATING ROOM...");

        roomApi.createRoom().enqueue(new Callback<RoomResponse>() {

            @Override
            public void onResponse(
                    Call<RoomResponse> call,
                    Response<RoomResponse> response) {

                btnCreateRoom.setEnabled(true);
                btnCreateRoom.setText("CREATE ROOM");

                if (response.isSuccessful() && response.body() != null) {

                    String roomCode = response.body().getRoomCode();

                    new AlertDialog.Builder(OnlineSetupActivity.this)
                            .setTitle("ROOM CREATED!")
                            .setMessage("Share this code with your friend:\n\n"
                                    + roomCode)
                            .setPositiveButton("GREAT", (dialog, which) ->
                                    dialog.dismiss())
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

        String playerId = "PLAYER_" + System.currentTimeMillis();

        btnJoinRoom.setEnabled(false);
        btnJoinRoom.setText("JOINING...");

        JoinRoomRequest request =
                new JoinRoomRequest(roomCode, playerId);

        roomApi.joinRoom(request).enqueue(new Callback<RoomResponse>() {

            @Override
            public void onResponse(
                    Call<RoomResponse> call,
                    Response<RoomResponse> response) {

                btnJoinRoom.setEnabled(true);
                btnJoinRoom.setText("JOIN ROOM");

                if (response.isSuccessful() && response.body() != null) {

                    new AlertDialog.Builder(OnlineSetupActivity.this)
                            .setTitle("ROOM JOINED!")
                            .setMessage("Room Code: " + roomCode
                                    + "\nYou have joined successfully!")
                            .setPositiveButton("OK", null)
                            .show();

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
