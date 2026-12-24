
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

    private boolean player1RematchAccepted;
    private boolean player2RematchAccepted;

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

    public boolean isPlayer1RematchAccepted() {
        return player1RematchAccepted;
    }

    public boolean isPlayer2RematchAccepted() {
        return player2RematchAccepted;
    }
}
