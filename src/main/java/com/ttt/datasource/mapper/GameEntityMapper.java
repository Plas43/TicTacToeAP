package com.ttt.datasource.mapper;

import com.ttt.datasource.model.GameEntity;
import com.ttt.datasource.model.MyUser;
import com.ttt.domain.model.Board;
import com.ttt.domain.model.Game;
import com.ttt.domain.model.GameStatus;
import com.ttt.domain.model.Symbol;

import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;


public class GameEntityMapper {

    public GameEntity toEntity(Game game) {
        String uuid = game.getUUID().toString();
        String field = matrixToString(game.getBoard().getMatrix());

        String symbolPlayer1 = game.getSymbolPlayer1() == null ? null : game.getSymbolPlayer1().toString();
        String symbolPlayer2 = game.getSymbolPlayer2() == null ? null : game.getSymbolPlayer2().toString();
        boolean isComputerGame = game.isComputerGame();

        String status = game.getStatus() == null ? null : game.getStatus().toString();

        String creationDate = game.getCreationDate() == null ? null : game.getCreationDate().toString();

        GameEntity entity = new GameEntity(uuid, field, game.getPlayer1(), game.getPlayer2(), symbolPlayer1, symbolPlayer2, creationDate);
        entity.setStatus(status);
        entity.setComputerGame(isComputerGame);


        return entity;
    }

    public Game toGame(GameEntity entity) {
        UUID uuid = UUID.fromString(entity.getUuid());
        int[][] matrix = stringToMatrix(entity.getField());

        Board board = new Board();
        board.setMatrix(matrix);

        MyUser player1 = entity.getPlayer1();
        MyUser player2 = entity.getPlayer2();
        boolean isComputerGame= entity.isComputerGame();
        Symbol symbolPlayer1 = Symbol.valueOf(entity.getSymbolPlayer1());
        Symbol symbolPlayer2 = Symbol.valueOf(entity.getSymbolPlayer2());

        GameStatus gameStatus = null;

        if (entity.getStatus() != null) {

            switch (entity.getStatus()) {
                case "WAITING":
                    gameStatus = GameStatus.WAITING;
                    break;
                case "TURN_PLAYER1":
                    gameStatus = GameStatus.TURN_PLAYER1;
                    break;
                case "TURN_PLAYER2":
                    gameStatus = GameStatus.TURN_PLAYER2;
                    break;
                case "VICTORY_PLAYER1":
                    gameStatus = GameStatus.VICTORY_PLAYER1;
                    break;
                case "VICTORY_PLAYER2":
                    gameStatus = GameStatus.VICTORY_PLAYER2;
                    break;
                case "DRAW":
                    gameStatus = GameStatus.DRAW;
                    break;
            }
        }



    // и перекидываем все поля в объект Game

        Game game = new Game();
        game.setBoard(board);
        game.setUUID(uuid);
        game.setPlayer1(player1);
        game.setPlayer2(player2);
        game.setIsGameVsComputer(isComputerGame);
        game.setSymbolPlayer1(symbolPlayer1);
        game.setSymbolPlayer2(symbolPlayer2);

        game.setStatus(gameStatus);

        return game;
    }

    private String matrixToString(int[][] field) {
        // "1,0 1 -1 0 0 0 ..."
        return Arrays.stream(field)
                .flatMapToInt(Arrays::stream)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining(","));
    }

    private int[][] stringToMatrix(String str) {
        String[] parts = str.split(",");
        int[][] matrix = new int[3][3];
        for (int i = 0; i < 9; i++) {
            matrix[i/3][i%3] = Integer.parseInt(parts[i]);
        }
        return matrix;
    }
}