package com.sarthak.tictactoepremium.models;

public class JoinRoomRequest {

    private String roomCode;
    private String playerId;

    public JoinRoomRequest(String roomCode, String playerId) {
        this.roomCode = roomCode;
        this.playerId = playerId;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public String getPlayerId() {
        return playerId;
    }
}
