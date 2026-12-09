package com.ttt.exceptions;

import com.ttt.domain.model.Game;

public class GameOverException extends Exception {

    private Game game;
    private int winner;

    public GameOverException(Game game, int winner) {
        this.game = game;
        this.winner = winner;
    }

    public Game getGame() {
        return game;
    }

    public int getWinner() {
        return winner;
    }
}
