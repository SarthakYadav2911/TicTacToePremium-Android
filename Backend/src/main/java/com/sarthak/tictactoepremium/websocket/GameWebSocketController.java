
package com.sarthak.tictactoepremium.websocket;

import com.sarthak.tictactoepremium.dto.GameMoveRequest;
import com.sarthak.tictactoepremium.service.GameMoveService;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
public class GameWebSocketController {

    private final GameMoveService gameMoveService;

    public GameWebSocketController(GameMoveService gameMoveService) {
        this.gameMoveService = gameMoveService;
    }

    @MessageMapping("/game.move")
    public void makeMove(@Payload GameMoveRequest request) {

        gameMoveService.processMove(request);
    }
}
