package com.sarthak.tictactoepremium.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "match_history")
public class MatchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String roomCode;

    @Column(nullable = false)
    private String player1;

    @Column(nullable = false)
    private String player2;

    @Column(nullable = false)
    private String winner;

    @Column(nullable = false, length = 9)
    private String finalBoardState;

    @Column(nullable = false)
    private LocalDateTime completedAt;

    protected MatchHistory() {
    }

    public MatchHistory(
            String roomCode,
            String player1,
            String player2,
            String winner,
            String finalBoardState) {

        this.roomCode = roomCode;
        this.player1 = player1;
        this.player2 = player2;
        this.winner = winner;
        this.finalBoardState = finalBoardState;
        this.completedAt = LocalDateTime.now();
    }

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

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
