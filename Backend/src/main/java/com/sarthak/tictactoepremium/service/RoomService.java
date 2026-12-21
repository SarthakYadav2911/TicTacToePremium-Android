
package com.sarthak.tictactoepremium.service;

import com.sarthak.tictactoepremium.entity.GameRoom;
import com.sarthak.tictactoepremium.repository.GameRoomRepository;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class RoomService {

    private final GameRoomRepository roomRepository;
    private final Random random = new Random();

    public RoomService(GameRoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public GameRoom createRoom(String playerId) {

        String roomCode;

        do {
            roomCode = generateRoomCode();
        } while (roomRepository.existsByRoomCode(roomCode));

        GameRoom room = new GameRoom(roomCode);

        // Register the room creator as Player 1
        room.addPlayer(playerId);

        return roomRepository.save(room);
    }

    public GameRoom joinRoom(String roomCode, String playerId) {

        GameRoom room = roomRepository.findByRoomCode(roomCode)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        if (room.getStatus() != GameRoom.RoomStatus.WAITING) {
            throw new RuntimeException("Room is already full or game has started");
        }

        if (playerId.equals(room.getPlayer1())) {
            throw new RuntimeException("You have already joined this room");
        }

        if (playerId.equals(room.getPlayer2())) {
            throw new RuntimeException("You have already joined this room");
        }

        room.addPlayer(playerId);

        return roomRepository.save(room);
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

