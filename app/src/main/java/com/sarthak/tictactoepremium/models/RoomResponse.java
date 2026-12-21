package com.sarthak.tictactoepremium.models;

public class RoomResponse {

    private Long id;
    private String roomCode;
    private String status;
    private String createdAt;
    private String player1;
    private String player2;
    private String boardState;
    private String currentTurn;
    private String winner;

    public Long getId() {
        return id;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getPlayer1() {
        return player1;
    }

    public String getPlayer2() {
        return player2;
    }

    public String getBoardState() {
        return boardState;
    }

    public String getCurrentTurn() {
        return currentTurn;
    }

    public String getWinner() {
        return winner;
    }
}
