
package com.sarthak.tictactoepremium.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateRoomRequest {

    @NotBlank(message = "Player ID is required")
    private String playerId;

    public CreateRoomRequest() {
    }

    public CreateRoomRequest(String playerId) {
        this.playerId = playerId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }
}
