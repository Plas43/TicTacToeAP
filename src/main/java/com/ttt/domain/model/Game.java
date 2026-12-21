package com.ttt.domain.model;

import com.ttt.datasource.model.MyUser;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

@Component
public class Game {

    private UUID uuid;
    private Board board;
    private MyUser player1;
    private MyUser player2;
    private Symbol symbolPlayer1;
    private Symbol symbolPlayer2;
    private boolean isComputerGame;
    private GameStatus status;
    private LocalDate creationDate;

    public Game() {}

    public LocalDate getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDate creationDate) {
        this.creationDate = creationDate;
    }

    public UUID getUUID() {
        return uuid;
    }

    public void setUUID(UUID uuid) {
        this.uuid = uuid;
    }

    public void setBoard(Board board) {
        this.board = board;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public boolean isComputerGame() {
        return isComputerGame;
    }

    public void setIsGameVsComputer(boolean computerGame) {
        isComputerGame = computerGame;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public Board getBoard() {
        return board;
    }

    public MyUser getPlayer1() {
        return player1;
    }

    public void setPlayer1(MyUser player1) {
        this.player1 = player1;
    }

    public MyUser getPlayer2() {
        return player2;
    }

    public void setPlayer2(MyUser player2) {
        this.player2 = player2;
    }

    public void setSymbolPlayer1(Symbol symbolPlayer1) {
        this.symbolPlayer1 = symbolPlayer1;
    }

    public void setSymbolPlayer2(Symbol symbolPlayer2) {
        this.symbolPlayer2 = symbolPlayer2;
    }

    public Symbol getSymbolPlayer1() {
        return symbolPlayer1;
    }

    public Symbol getSymbolPlayer2() {
        return symbolPlayer2;
    }
}
