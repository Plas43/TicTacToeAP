package com.ttt.datasource.model;

import java.util.UUID;

public class PlayerRating {
    private UUID uuid;
    private Double rating;

    public PlayerRating(UUID uuid, Double rating) {
        this.uuid = uuid;
        if (rating == null) {
            this.rating = 0.0;
        } else {
            this.rating = rating;
        }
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
