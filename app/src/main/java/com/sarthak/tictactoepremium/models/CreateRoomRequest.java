package com.sarthak.tictactoepremium.models;

public class CreateRoomRequest {

    private String playerId;
    private String playerName;

    public CreateRoomRequest(String playerId, String playerName) {
        this.playerId = playerId;
        this.playerName = playerName;
    }

    public String getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }
}
