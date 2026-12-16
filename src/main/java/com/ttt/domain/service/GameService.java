package com.ttt.domain.service;

import com.ttt.datasource.model.PlayerRating;
import com.ttt.domain.model.Game;
import com.ttt.exceptions.*;
import com.ttt.web.model.MoveRequest;

import java.util.List;
import java.util.UUID;

public interface GameService {

    void saveGame(Game game);

    Game updateAndGetUpdatedGame(MoveRequest moveRequest) throws GameOverException, WrongMoveException, GameWaitingException, NotYourTurnException;

    List<Game> getGamesList();

    Game getGameByUuid(String uuid);

    void userJoinsGame(String userUUID, String gameUUIDAsString) throws CannotAddSecondPlayerToComputerGameException;

    UUID createGame(boolean isComputerGame, UUID userUuid);

    List<Game> getFinishedGamesByUuid(UUID uuid);

    List<PlayerRating> getTopPlayers(int N);
}


