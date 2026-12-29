package com.sarthak.tictactoepremium.service;

import com.sarthak.tictactoepremium.entity.GameRoom;
import com.sarthak.tictactoepremium.entity.MatchHistory;
import com.sarthak.tictactoepremium.repository.MatchHistoryRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MatchHistoryService {

    private final MatchHistoryRepository historyRepository;

    public MatchHistoryService(
            MatchHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public void saveCompletedMatch(GameRoom room) {

        if (room.getStatus() != GameRoom.RoomStatus.COMPLETED) {
            return;
        }

        if (historyRepository.existsByRoomCode(room.getRoomCode())) {
            return;
        }

        MatchHistory history = new MatchHistory(
                room.getRoomCode(),
                room.getPlayer1(),
                room.getPlayer2(),
                room.getWinner(),
                room.getBoardState()
        );

        historyRepository.save(history);
    }

    public List<MatchHistory> getPlayerHistory(String playerId) {

        return historyRepository
                .findByPlayer1OrPlayer2OrderByCompletedAtDesc(
                        playerId,
                        playerId
                );
    }
}