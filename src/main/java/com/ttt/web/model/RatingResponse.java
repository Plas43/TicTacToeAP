    package com.ttt.web.model;

    import java.util.UUID;

    public class RatingResponse {
        private UUID uuid;
        private String login;
        private double rating;

        public RatingResponse(UUID uuid, String login, double rating) {
            this.uuid = uuid;
            this.login = login;
            this.rating = rating;
        }

        public UUID getUuid() {
            return uuid;
        }

        public void setUuid(UUID uuid) {
            this.uuid = uuid;
        }

        public String getLogin() {
            return login;
        }

        public void setLogin(String login) {
            this.login = login;
        }

        public double getRating() {
            return rating;
        }

        public void setRating(double rating) {
            this.rating = rating;
        }
    }
