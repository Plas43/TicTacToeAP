package com.ttt.datasource.repository;

import com.ttt.datasource.model.GameEntity;
import com.ttt.datasource.model.PlayerRating;
import com.ttt.domain.model.Game;

import java.util.List;
import java.util.UUID;

public interface GameRepository {

    Game getGameByUUID(UUID uuid);

    void saveGame(Game game);

    List<Game> getAllGames();

    List<Game> getFinishedGamesByUUID(UUID uuid);

    List<PlayerRating> getTopPlayers(int N);
}
