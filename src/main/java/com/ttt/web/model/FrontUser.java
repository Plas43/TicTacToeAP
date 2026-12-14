package com.ttt.web.model;

import com.ttt.domain.model.Role;

import java.util.HashSet;

public class FrontUser {
    private String uuidAsString;
    private String login;
    private HashSet<Role> roles;

    public FrontUser(String uuidAsString, String login, HashSet<Role> roles) {
        this.uuidAsString = uuidAsString;
        this.login = login;
        this.roles = roles;
    }

    @Override
    public String toString() {
        return "FrontUser{" +
                "uuidAsString='" + uuidAsString + '\'' +
                ", login='" + login + '\'' +
                ", roles=" + roles +
                '}';
    }

    public HashSet<Role> getRoles() {
        return roles;
    }

    public String getUuidAsString() {
        return uuidAsString;
    }

    public String getLogin() {
        return login;
    }
}
