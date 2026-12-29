package com.sarthak.tictactoepremium.models;

public class JoinRoomRequest {

    private String roomCode;
    private String playerId;
    private String playerName;

    public JoinRoomRequest(String roomCode, String playerId, String playerName) {
        this.roomCode = roomCode;
        this.playerId = playerId;
        this.playerName = playerName;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public String getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }
}
