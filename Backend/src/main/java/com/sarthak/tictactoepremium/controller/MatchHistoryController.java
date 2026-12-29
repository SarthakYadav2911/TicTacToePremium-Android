package com.sarthak.tictactoepremium.controller;

import com.sarthak.tictactoepremium.entity.MatchHistory;
import com.sarthak.tictactoepremium.service.MatchHistoryService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/history")
@CrossOrigin(origins = "*")
public class MatchHistoryController {

    private final MatchHistoryService historyService;

    public MatchHistoryController(MatchHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/{playerId}")
    public List<MatchHistory> getPlayerHistory(
            @PathVariable String playerId) {

        return historyService.getPlayerHistory(playerId);
    }
}
