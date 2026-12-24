
package com.sarthak.tictactoepremium.controller;

import com.sarthak.tictactoepremium.dto.CreateRoomRequest;
import com.sarthak.tictactoepremium.dto.JoinRoomRequest;
import com.sarthak.tictactoepremium.entity.GameRoom;
import com.sarthak.tictactoepremium.service.RoomService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public GameRoom createRoom(@Valid @RequestBody CreateRoomRequest request) {
        return roomService.createRoom(request.getPlayerId());
    }

    @PostMapping("/join")
    public GameRoom joinRoom(@Valid @RequestBody JoinRoomRequest request) {
        return roomService.joinRoom(
                request.getRoomCode(),
                request.getPlayerId()
        );
    }

    @PostMapping("/{roomCode}/rematch")
    public GameRoom acceptRematch(
            @PathVariable String roomCode,
            @RequestParam String playerId) {

        return roomService.acceptRematch(roomCode, playerId);
    }
}
