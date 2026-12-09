package com.ttt.web.model;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MoveRequest {
    private UUID gameUuid;
    private int row;
    private int col;

    public UUID getGameUuid() {
        return gameUuid;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }
}
