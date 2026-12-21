package com.ttt.domain.service.impl;

import com.ttt.datasource.model.MyUser;
import com.ttt.datasource.model.PlayerRating;
import com.ttt.datasource.repository.GameRepository;
import com.ttt.datasource.repository.UserRepository;
import com.ttt.domain.model.*;
import com.ttt.domain.service.GameService;
import com.ttt.exceptions.*;
import com.ttt.web.model.MoveRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.*;


public class GameServiceImpl implements GameService {

    private GameRepository gameRepository;
    private UserRepository userRepository;
    private MinimaxService minimaxService;

//    public GameServiceImpl(GameRepository gameRepository) {
//        this.gameRepository = gameRepository;
//    }


    public GameServiceImpl(GameRepository gameRepository, UserRepository userRepository, MinimaxService minimaxService) {
        this.gameRepository = gameRepository;
        this.userRepository = userRepository;
        this.minimaxService = minimaxService;
    }

    public List<PlayerRating> getTopPlayers(int N) {
        return gameRepository.getTopPlayers(N);
    }

    public List<Game> getFinishedGamesByUuid(UUID uuid) {
        List<Game> finishedGames = gameRepository.getFinishedGamesByUUID(uuid);
        return finishedGames;
    }

    @Override
    public void saveGame(Game game) {
        gameRepository.saveGame(game);
    }


    public UUID createGame(boolean isComputerGame, UUID userUuid) {
        UUID gameUuid;
        if (isComputerGame) {
            gameUuid = createGameWithComputer(userUuid);
        } else {
            gameUuid = createGamePvp();
        }
        return gameUuid;
    }

    public UUID createGameWithComputer(UUID playerId) {
        Game game = new Game();

        game.setCreationDate(LocalDate.now());

        game.setIsGameVsComputer(true);

        // todo ap 4/10 optional validation
        Optional<MyUser> optionalUser = userRepository.findById(playerId);
        MyUser myUser = optionalUser.get();
        game.setPlayer1(myUser);

        // vs computer, player2 = null by default


        game.setStatus(GameStatus.TURN_PLAYER1);

        // Symbol - enum
        game.setSymbolPlayer1(Symbol.X);
        game.setSymbolPlayer2(Symbol.O);

        // new UUID() for game
        game.setUUID(UUID.randomUUID());


        // Game > Board > matrix
        Board board = new Board();
        int[][] matrix = new int[3][3];
        board.setMatrix(matrix);

        game.setBoard(board);

        gameRepository.saveGame(game);
        // todo ap 3/10 validate?

        return game.getUUID();
    }

    public UUID createGamePvp() {
        Game game = new Game();

        game.setCreationDate(LocalDate.now());

        game.setIsGameVsComputer(false);
        game.setStatus(GameStatus.WAITING);

        game.setUUID(UUID.randomUUID());

        game.setSymbolPlayer1(Symbol.X);
        game.setSymbolPlayer2(Symbol.O);

        Board board = new Board();
        int[][] matrix = new int[3][3];
        board.setMatrix(matrix);

        game.setBoard(board);

        gameRepository.saveGame(game);
        // todo ap 3/10 validate?

        return game.getUUID();
    }


    // todo ap 5/10 mismatch between declared symbol in database and symbol in-game

    @Override
    public Game updateAndGetUpdatedGame(MoveRequest moveRequest) throws GameOverException, WrongMoveException, GameWaitingException, NotYourTurnException {


        Game gameFromDatabase = gameRepository.getGameByUUID(moveRequest.getGameUuid());





//        if (authWhoMadeRequest != null && authWhoMadeRequest.isAuthenticated()        // todo ap 4/10 needed?
//                && !(authWhoMadeRequest instanceof AnonymousAuthenticationToken)) {


        GameStatus status = gameFromDatabase.getStatus();
        if (status == GameStatus.WAITING) {
            throw new GameWaitingException();
        }


        // !!!  обращаемся к контексту чтобы узнать айди того, кто сделал запрос.
        // это ещё не проверка чего-либо
        Authentication authWhoMadeRequest = SecurityContextHolder.getContext().getAuthentication();
        Object playerInfo = authWhoMadeRequest.getPrincipal();
        UUID uuidWhoMadeRequest = (UUID) playerInfo;


        MyUser player1 = gameFromDatabase.getPlayer1();
//        SimpleUser simplePlayer1 = new SimpleUser(player1.getId(), player1.getLogin(), player1.getPassword());



        MyUser player2 = gameFromDatabase.getPlayer2();

//        SimpleUser simplePlayer2 = null;
//        if (player2 != null) {
//            simplePlayer2 = new SimpleUser(player2.getId(), player2.getLogin(), player2.getPassword());
//        }




//Проверка на допустимость хода
        if (!minimaxService.isNextMoveOk(gameFromDatabase, moveRequest)) {
            throw new WrongMoveException();
        }



        switch (status) {
            case VICTORY_PLAYER1:
                throw new GameOverException(gameFromDatabase, 1);
            case VICTORY_PLAYER2:
                throw new GameOverException(gameFromDatabase, -1);
            case DRAW:
                throw new GameOverException(gameFromDatabase, 0);

            case TURN_PLAYER1:

                UUID idPlayer1 = player1.getUUID();

                if (!uuidWhoMadeRequest.equals(idPlayer1)) {
                    throw new NotYourTurnException();
                }


                int row = moveRequest.getRow();
                int col = moveRequest.getCol();
                int[][] matrix = gameFromDatabase.getBoard().getMatrix();
                matrix[row][col] = 1; // то есть X // todo ap 4/10 game.getSymbolPlayer1()
                if (!gameFromDatabase.isComputerGame()) {
                    gameFromDatabase.setStatus(GameStatus.TURN_PLAYER2);
                }
                break;
            case TURN_PLAYER2:


                if (!uuidWhoMadeRequest.equals(player2.getUUID())) {
                    throw new NotYourTurnException();
                }


                gameFromDatabase.getBoard().getMatrix()[moveRequest.getRow()][moveRequest.getCol()] = -1;   // то есть O
                gameFromDatabase.setStatus(GameStatus.TURN_PLAYER1);
                break;
        }






        if (minimaxService.isGameOver(gameFromDatabase.getBoard()) == 1) {
            gameFromDatabase.setStatus(GameStatus.VICTORY_PLAYER1);
            gameRepository.saveGame(gameFromDatabase);
            throw new GameOverException(gameFromDatabase, 1);
        } else if (minimaxService.isGameOver(gameFromDatabase.getBoard()) == -1) {
            gameFromDatabase.setStatus(GameStatus.VICTORY_PLAYER2);
            gameRepository.saveGame(gameFromDatabase);
            throw new GameOverException(gameFromDatabase, -1);
        } else if (minimaxService.isGameOver(gameFromDatabase.getBoard()) == 0) {
            gameFromDatabase.setStatus(GameStatus.DRAW);
            gameRepository.saveGame(gameFromDatabase);
            throw new GameOverException(gameFromDatabase, 0);
        }

        // та же игра, новая переменная
        Game gameAfterMove = gameFromDatabase;

//        // todo ap 5/10 status null or other?
//        if (!game.isComputerGame()) {
//            if (game.getStatus() == GameStatus.TURN_PLAYER2) {
//                game.setStatus(GameStatus.TURN_PLAYER1);
//            } else if (game.getStatus() == GameStatus.TURN_PLAYER1) {
//                game.setStatus(GameStatus.TURN_PLAYER2);
//            }
//            saveGame(game);
//            return game;
//        }


        if (gameFromDatabase.isComputerGame()) {
            Game gameWithComputerMove = minimaxService.nextComputerMoveByMinimax(gameFromDatabase);

            if (minimaxService.isGameOver(gameWithComputerMove.getBoard()) == 1) {
                gameWithComputerMove.setStatus(GameStatus.VICTORY_PLAYER1);
                saveGame(gameWithComputerMove);
                throw new GameOverException(gameWithComputerMove, 1);
            } else if (minimaxService.isGameOver(gameWithComputerMove.getBoard()) == -1) {
                gameWithComputerMove.setStatus(GameStatus.VICTORY_PLAYER2);
                saveGame(gameWithComputerMove);
                throw new GameOverException(gameWithComputerMove, -1);
            } else if (minimaxService.isGameOver(gameWithComputerMove.getBoard()) == 0) {
                gameWithComputerMove.setStatus(GameStatus.DRAW);
                saveGame(gameWithComputerMove);
                throw new GameOverException(gameWithComputerMove, 0);
            }


            gameAfterMove = gameWithComputerMove;

        }

        saveGame(gameAfterMove);
        return gameAfterMove;

    }


    @Override
    public List<Game> getGamesList() {
        List<Game> games = gameRepository.getAllGames();
        return games;
    }

    @Override
    public Game getGameByUuid(String uuid) {
        return gameRepository.getGameByUUID(UUID.fromString(uuid));
    }

    // todo ap 5/10 дать обратную связь об успешном присоединении на фронте?
    @Override
    public void userJoinsGame(String userUuidAsString, String gameUuidAsString) throws CannotAddSecondPlayerToComputerGameException {


        // преобразовываем обычные строки в объекты uuid
        UUID userUuid = UUID.fromString(userUuidAsString);
        UUID gameUuid = UUID.fromString(gameUuidAsString);

        Game game = gameRepository.getGameByUUID(gameUuid);

        if (game.isComputerGame()) {
            throw new CannotAddSecondPlayerToComputerGameException();
        }

        Optional<MyUser> optional = userRepository.findById(userUuid);
        MyUser myUser = optional.get();        // todo ap 5/10 null check?

        if (game.getPlayer1() != null) {
            game.setPlayer2(myUser);
            game.setStatus(GameStatus.TURN_PLAYER1);
        } else if (game.getPlayer2() != null) {
            game.setPlayer1(myUser);
            game.setStatus(GameStatus.TURN_PLAYER1);
        } else {
            Random random = new Random();
            if (random.nextInt(2) == 0) {
                game.setPlayer1(myUser);
            } else {
                game.setPlayer2(myUser);
            }
        }   // todo ap 6/10 player1 and player2 != null

        gameRepository.saveGame(game);


        // todo ap 5/10 cascade to User

    }

}