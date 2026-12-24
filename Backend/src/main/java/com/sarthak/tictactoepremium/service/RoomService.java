
package com.sarthak.tictactoepremium.service;

import com.sarthak.tictactoepremium.entity.GameRoom;
import com.sarthak.tictactoepremium.repository.GameRoomRepository;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class RoomService {

    private final GameRoomRepository roomRepository;
    private final SimpMessagingTemplate messagingTemplate;

    private final Random random = new Random();

    public RoomService(
            GameRoomRepository roomRepository,
            SimpMessagingTemplate messagingTemplate) {

        this.roomRepository = roomRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public GameRoom createRoom(String playerId) {

        String roomCode;

        do {
            roomCode = generateRoomCode();
        } while (roomRepository.existsByRoomCode(roomCode));

        GameRoom room = new GameRoom(roomCode);
        room.addPlayer(playerId);

        return roomRepository.save(room);
    }

    public GameRoom joinRoom(String roomCode, String playerId) {

        GameRoom room = roomRepository.findByRoomCode(roomCode)
                .orElseThrow(() ->
                        new RuntimeException("Room not found"));

        if (room.getStatus() != GameRoom.RoomStatus.WAITING) {
            throw new RuntimeException(
                    "Room is already full or game has started");
        }

        if (playerId.equals(room.getPlayer1()) ||
                playerId.equals(room.getPlayer2())) {
            throw new RuntimeException(
                    "You have already joined this room");
        }

        room.addPlayer(playerId);

        GameRoom updatedRoom = roomRepository.save(room);

        messagingTemplate.convertAndSend(
                "/topic/rooms/" + roomCode,
                updatedRoom
        );

        return updatedRoom;
    }

    public GameRoom acceptRematch(String roomCode, String playerId) {

        GameRoom room = roomRepository.findByRoomCode(roomCode)
                .orElseThrow(() ->
                        new RuntimeException("Room not found"));

        room.acceptRematch(playerId);

        GameRoom updatedRoom = roomRepository.save(room);

        messagingTemplate.convertAndSend(
                "/topic/rooms/" + roomCode,
                updatedRoom
        );

        return updatedRoom;
    }

    private String generateRoomCode() {

        String characters = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

        StringBuilder code = new StringBuilder();

        for (int i = 0; i < 6; i++) {
            int index = random.nextInt(characters.length());
            code.append(characters.charAt(index));
        }

        return code.toString();
    }
}
