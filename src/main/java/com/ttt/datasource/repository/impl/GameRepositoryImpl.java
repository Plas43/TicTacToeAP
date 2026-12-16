package com.ttt.datasource.repository.impl;

import com.ttt.datasource.mapper.GameEntityMapper;
import com.ttt.datasource.model.GameEntity;
import com.ttt.datasource.model.PlayerRating;
import com.ttt.datasource.repository.GameRepository;
import com.ttt.datasource.repository.GameRepositoryPostgre;
import com.ttt.domain.model.Game;
import org.hibernate.annotations.FetchProfileOverride;
import org.springframework.data.domain.PageRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;


public class GameRepositoryImpl implements GameRepository {


    private GameRepositoryPostgre gameRepositoryJpa;
    private GameEntityMapper mapper;


    public GameRepositoryImpl(GameRepositoryPostgre gameRepositoryJpa, GameEntityMapper mapper) {
        this.gameRepositoryJpa = gameRepositoryJpa;
        this.mapper = mapper;
    }

    @Override
    public Game getGameByUUID(UUID uuid)
    {
        GameEntity gameEntity = gameRepositoryJpa.findById(uuid.toString()).orElse(null); // todo ap 6/10 null?

        if (gameEntity == null) return null;
        if (gameEntity.getField() == null) return null; // todo ap

        Game game = mapper.toGame(gameEntity);

        return game;
    }

    @Override
    public List<Game> getFinishedGamesByUUID(UUID uuid) {
        List<GameEntity> finishedGameEntities = gameRepositoryJpa.findFinishedGamesByUserUuid(uuid.toString());

        List<Game> finishedGames = new ArrayList<>();

        for (GameEntity gameEntity : finishedGameEntities) {
            Game game = mapper.toGame(gameEntity);
            finishedGames.add(game);
        }

        return finishedGames;
    }

    @Override
    public void saveGame(Game game) {

        GameEntity gameEntity = mapper.toEntity(game);

        gameRepositoryJpa.save(gameEntity);
    }

    @Override
    public List<Game> getAllGames() {
        List<GameEntity> gameEntities = gameRepositoryJpa.findAll();
        List<Game> games = new ArrayList<>();
        for (GameEntity gameEntity : gameEntities) {
            Game game = mapper.toGame(gameEntity);
            games.add(game);
        }
        return games;
    }

    public List<PlayerRating> getTopPlayers(int N) {
        if (N <= 0) return List.of();
        return gameRepositoryJpa.getTopPlayers(PageRequest.of(0, N));
    }

    // Game game = repository.getGameByUUID(2);


    // 1 - game1
    // 2 - game2
    // 3 - game3

    // game1, game2, game3

}
