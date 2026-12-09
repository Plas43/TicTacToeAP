package com.ttt.web.controller.impl;


import com.ttt.domain.model.Game;
import com.ttt.domain.service.GameService;
import com.ttt.exceptions.*;
import com.ttt.web.controller.GameController;
import com.ttt.web.mapper.WebGameMapper;
import com.ttt.web.model.MoveRequest;
import com.ttt.web.model.GameAsList;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
public class GameControllerImpl implements GameController {

    private GameService gameService;
    private WebGameMapper mapper;

    public GameControllerImpl(GameService gameService, WebGameMapper mapper) {
        this.gameService = gameService;
        this.mapper = mapper;
    }

    // todo add to interface
    @PostMapping("/createNewGame")
    public ResponseEntity<?> createGame(@RequestParam(name = "isComputerGame") boolean isComputerGame, @RequestParam(name = "userUuid") String userUuid) {
        UUID gameUuid = gameService.createGame(isComputerGame, UUID.fromString(userUuid));

        return new ResponseEntity<>(gameUuid.toString(), HttpStatus.OK);
    }

    @PutMapping("/userJoinsGame")
    @Override
    public ResponseEntity<?> userJoinsGame(@RequestParam(name = "userUuid") String userUuid, @RequestParam(name = "gameUuid") String gameUuid) {
        try {
            gameService.userJoinsGame(userUuid, gameUuid);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (CannotAddSecondPlayerToComputerGameException e) {
            return new ResponseEntity<>("НЕЛЬЗЯ ДОБАВЛЯТЬ ИГРОКОВ В ИГРУ ПРОТИВ КОМПЬЮТЕРА!", HttpStatus.BAD_REQUEST);
        }
    }



    @GetMapping(value = "/getAllGames")
    @Override
    public ResponseEntity<List<GameAsList>> getGamesList() {
        List<Game> allGames = gameService.getGamesList();

        List<GameAsList> finalList = new ArrayList<>();
        for (Game game : allGames) {
            GameAsList gameAsList = mapper.toGameAsList(game);
            finalList.add(gameAsList);
        }

        return new ResponseEntity<>(finalList, HttpStatus.OK);
    }

    @GetMapping(value = "/getGameByUuid/{uuid}")
    @Override
    public ResponseEntity<GameAsList> getGameByUuid(@PathVariable("uuid") String uuid) {


        Game game = gameService.getGameByUuid(uuid);

        GameAsList gameAsList = mapper.toGameAsList(game);

        return new ResponseEntity<>(gameAsList, HttpStatus.OK);
    }


    @PutMapping(value = "makeMove")
    public ResponseEntity<?> updateGame(@RequestBody MoveRequest moveRequest) {
        try {
            Game updatedGameAfterComputerMove = gameService.updateAndGetUpdatedGame(moveRequest);

            GameAsList updatedGameAsList = mapper.toGameAsList(updatedGameAfterComputerMove);

            return new ResponseEntity<>(updatedGameAsList, HttpStatus.OK);

        } catch (GameOverException e) {
            Game gameAfterGameOver = e.getGame();
            GameAsList updatedGameAsList = mapper.toGameAsList(gameAfterGameOver);

            if (e.getWinner() == 1) {
                updatedGameAsList.setMessage("Игрок 1 победил!");
            } else if (e.getWinner() == -1) {
                if (gameAfterGameOver.isComputerGame()) {
                    updatedGameAsList.setMessage("Компьютер победил!");
                } else {
                    updatedGameAsList.setMessage("Игрок 2 победил!");
                }
            } else if (e.getWinner() == 0) {
                updatedGameAsList.setMessage("Ничья!");
            }

            return new ResponseEntity<>(updatedGameAsList, HttpStatus.OK);
        } catch (WrongMoveException e) {
            return new ResponseEntity<>("ХОД ЗАПРЕЩЁН!", HttpStatus.BAD_REQUEST);
        } catch (GameWaitingException e) {
            return new ResponseEntity<>("В ИГРЕ ДОЛЖНЫ БЫТЬ ДВА ИГРОКА!", HttpStatus.BAD_REQUEST);
        } catch (NotYourTurnException e) {
            return new ResponseEntity<>("ДОЛЖЕН ХОДИТЬ ДРУГОЙ ИГРОК!", HttpStatus.BAD_REQUEST);
        }
    }
}
