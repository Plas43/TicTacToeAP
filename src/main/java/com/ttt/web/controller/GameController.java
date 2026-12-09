package com.ttt.web.controller;

import com.ttt.web.model.GameAsList;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

public interface GameController {

    @GetMapping(value = "/getAllGames")
    ResponseEntity<List<GameAsList>> getGamesList();

    @GetMapping(value = "/getGameByUuid/{uuid}")
    ResponseEntity<GameAsList> getGameByUuid(@PathVariable("uuid") String uuid);

    @PostMapping("/createNewGame")
    ResponseEntity<?> createGame(@RequestParam(name = "isComputerGame") boolean isComputerGame, @RequestParam(name = "userUuid") String userUuid);

    @PutMapping("/userJoinsGame")
    ResponseEntity<?> userJoinsGame(@RequestParam(name = "userUuid") String userUuid, @RequestParam(name = "gameUuid") String gameUuid);
}
