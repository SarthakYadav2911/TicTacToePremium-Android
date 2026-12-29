package com.sarthak.tictactoepremium.service;

import com.sarthak.tictactoepremium.dto.GameMoveRequest;
import com.sarthak.tictactoepremium.entity.GameRoom;
import com.sarthak.tictactoepremium.repository.GameRoomRepository;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GameMoveService {

    private final GameRoomRepository roomRepository;
    private final MatchHistoryService matchHistoryService;
    private final SimpMessagingTemplate messagingTemplate;

    public GameMoveService(
            GameRoomRepository roomRepository,
            MatchHistoryService matchHistoryService,
            SimpMessagingTemplate messagingTemplate) {

        this.roomRepository = roomRepository;
        this.matchHistoryService = matchHistoryService;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public void processMove(GameMoveRequest request) {

        String roomCode = request.getRoomCode();

        GameRoom room = roomRepository.findByRoomCode(roomCode)
                .orElseThrow(() ->
                        new RuntimeException("Room not found"));

        room.makeMove(
                request.getPlayerId(),
                request.getPosition()
        );

        GameRoom updatedRoom = roomRepository.save(room);

        if (updatedRoom.getStatus() == GameRoom.RoomStatus.COMPLETED) {
            matchHistoryService.saveCompletedMatch(updatedRoom);
        }

        messagingTemplate.convertAndSend(
                "/topic/rooms/" + roomCode,
                updatedRoom
        );
    }
}
