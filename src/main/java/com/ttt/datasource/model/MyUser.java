package com.ttt.datasource.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "users")
public class MyUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true)
    private String login;


    @Column
    private String password;

    public MyUser() {
    }

    public MyUser(String login, String password) {
        this.login = login;
        this.password = password;
    }

    public UUID getUUID() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}