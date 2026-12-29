package com.sarthak.tictactoepremium.repository;

import com.sarthak.tictactoepremium.entity.MatchHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchHistoryRepository
        extends JpaRepository<MatchHistory, Long> {

    List<MatchHistory> findByPlayer1OrPlayer2OrderByCompletedAtDesc(
            String player1,
            String player2
    );

    boolean existsByRoomCode(String roomCode);
}
