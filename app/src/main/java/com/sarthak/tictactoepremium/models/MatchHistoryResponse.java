package com.sarthak.tictactoepremium.models;

public class MatchHistoryResponse {

    private Long id;
    private String roomCode;
    private String player1;
    private String player2;
    private String winner;
    private String finalBoardState;
    private String completedAt;

    public Long getId() {
        return id;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public String getPlayer1() {
        return player1;
    }

    public String getPlayer2() {
        return player2;
    }

    public String getWinner() {
        return winner;
    }

    public String getFinalBoardState() {
        return finalBoardState;
    }

    public String getCompletedAt() {
        return completedAt;
    }
}
