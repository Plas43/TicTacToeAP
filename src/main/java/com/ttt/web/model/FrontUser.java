package com.ttt.web.model;

public class FrontUser {
    private String uuidAsString;
    private String login;

    public FrontUser(String uuidAsString, String login) {
        this.uuidAsString = uuidAsString;
        this.login = login;
    }

    @Override
    public String toString() {
        return "FrontUser{" +
                "uuidAsString='" + uuidAsString + '\'' +
                ", login='" + login + '\'' +
                '}';
    }

    public String getUuidAsString() {
        return uuidAsString;
    }

    public String getLogin() {
        return login;
    }
}
