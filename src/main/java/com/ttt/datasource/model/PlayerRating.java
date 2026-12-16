package com.ttt.datasource.model;

import java.util.UUID;

public class PlayerRating {
    private UUID uuid;
    private double rating;

    public PlayerRating(UUID uuid, double rating) {
        this.uuid = uuid;
        this.rating = rating;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }
}
