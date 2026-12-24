package com.sarthak.tictactoepremium.models;

public class CreateRoomRequest {

    private String playerId;

    public CreateRoomRequest(String playerId) {
        this.playerId = playerId;
    }

    public String getPlayerId() {
        return playerId;
    }
}
