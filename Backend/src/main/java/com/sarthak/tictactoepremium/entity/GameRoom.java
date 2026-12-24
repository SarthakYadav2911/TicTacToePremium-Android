
package com.sarthak.tictactoepremium.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_rooms")
public class GameRoom {

    public enum RoomStatus {
        WAITING,
        PLAYING,
        COMPLETED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 6)
    private String roomCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private String player1;
    private String player2;

    @Column(nullable = false, length = 9)
    private String boardState = "---------";

    private String currentTurn;
    private String winner;

    @Column(nullable = false)
    private boolean player1RematchAccepted = false;

    @Column(nullable = false)
    private boolean player2RematchAccepted = false;

    protected GameRoom() {
    }

    public GameRoom(String roomCode) {
        this.roomCode = roomCode;
        this.status = RoomStatus.WAITING;
        this.createdAt = LocalDateTime.now();
    }

    public void addPlayer(String playerId) {
        if (player1 == null) {
            player1 = playerId;
            currentTurn = playerId;
        } else if (player2 == null) {
            player2 = playerId;
            status = RoomStatus.PLAYING;
        }
    }

    public void makeMove(String playerId, int position) {

        if (status != RoomStatus.PLAYING) {
            throw new RuntimeException("Game is not in progress");
        }

        if (!playerId.equals(player1) && !playerId.equals(player2)) {
            throw new RuntimeException("Player does not belong to this room");
        }

        if (!playerId.equals(currentTurn)) {
            throw new RuntimeException("Not your turn");
        }

        if (position < 0 || position > 8) {
            throw new RuntimeException("Invalid board position");
        }

        if (boardState.charAt(position) != '-') {
            throw new RuntimeException("Cell is already occupied");
        }

        char mark = playerId.equals(player1) ? 'X' : 'O';

        StringBuilder board = new StringBuilder(boardState);
        board.setCharAt(position, mark);
        boardState = board.toString();

        if (checkWinner(mark)) {
            winner = playerId;
            status = RoomStatus.COMPLETED;
            return;
        }

        if (!boardState.contains("-")) {
            winner = "DRAW";
            status = RoomStatus.COMPLETED;
            return;
        }

        currentTurn = playerId.equals(player1) ? player2 : player1;
    }

    public void acceptRematch(String playerId) {

        if (status != RoomStatus.COMPLETED) {
            throw new RuntimeException("Current game is not completed");
        }

        if (playerId.equals(player1)) {
            player1RematchAccepted = true;
        } else if (playerId.equals(player2)) {
            player2RematchAccepted = true;
        } else {
            throw new RuntimeException("Player does not belong to this room");
        }

        if (player1RematchAccepted && player2RematchAccepted) {
            resetGame();
        }
    }

    private void resetGame() {
        boardState = "---------";
        currentTurn = player1;
        winner = null;
        status = RoomStatus.PLAYING;

        player1RematchAccepted = false;
        player2RematchAccepted = false;
    }

    private boolean checkWinner(char mark) {

        int[][] winningCombinations = {
                {0, 1, 2},
                {3, 4, 5},
                {6, 7, 8},
                {0, 3, 6},
                {1, 4, 7},
                {2, 5, 8},
                {0, 4, 8},
                {2, 4, 6}
        };

        for (int[] combination : winningCombinations) {
            if (boardState.charAt(combination[0]) == mark &&
                    boardState.charAt(combination[1]) == mark &&
                    boardState.charAt(combination[2]) == mark) {
                return true;
            }
        }

        return false;
    }

    public Long getId() {
        return id;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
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
