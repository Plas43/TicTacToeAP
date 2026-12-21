package com.ttt.datasource.model;

import jakarta.persistence.*;

@Entity
@Table(name = "game_entities")
public class GameEntity {
    @Id
    @Column(name = "uuid")
    private String uuid;
    @Column(name = "field")
    private String field;
    @Column(name = "status")
    private String status;

    @Column(name = "is_computer_game")
    private boolean isComputerGame;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "player1_id")
    private MyUser player1;
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "player2_id")
    private MyUser player2;

    @Column(name = "symbol_player_1")
    private String symbolPlayer1;
    @Column(name = "symbol_player_2")
    private String symbolPlayer2;

    @Column(name = "creation_date")
    private String creationDate;

    public GameEntity(String uuid, String field, MyUser player1, MyUser player2, String symbolPlayer1, String symbolPlayer2, String creationDate) {
        this.uuid = uuid;
        this.field = field;
        this.player1 = player1;
        this.player2 = player2;
        this.symbolPlayer1 = symbolPlayer1;
        this.symbolPlayer2 = symbolPlayer2;
        this.creationDate = creationDate;
    }

    public GameEntity() {}

    public String getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(String creationDate) {
        this.creationDate = creationDate;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public MyUser getPlayer1() {
        return player1;
    }

    public MyUser getPlayer2() {
        return player2;
    }

    public String getSymbolPlayer1() {
        return symbolPlayer1;
    }

    public String getSymbolPlayer2() {
        return symbolPlayer2;
    }

    public void setPlayer1(MyUser player1) {
        this.player1 = player1;
    }

    public void setPlayer2(MyUser player2) {
        this.player2 = player2;
    }

    public void setSymbolPlayer1(String symbolPlayer1) {
        this.symbolPlayer1 = symbolPlayer1;
    }

    public void setSymbolPlayer2(String symbolPlayer2) {
        this.symbolPlayer2 = symbolPlayer2;
    }

    public boolean isComputerGame() {
        return isComputerGame;
    }

    public void setComputerGame(boolean computerGame) {
        isComputerGame = computerGame;
    }
}
