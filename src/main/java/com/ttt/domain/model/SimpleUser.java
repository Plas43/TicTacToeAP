package com.ttt.domain.model;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class SimpleUser extends User {
    private final UUID userId;

    public SimpleUser(UUID userId, String username, String password) {
        super(username, password, List.of(new SimpleGrantedAuthority("ROLE_USER")));
        this.userId = userId;
    }

    public UUID getId() { return userId; }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SimpleUser that = (SimpleUser) o;
        return Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), userId);
    }

    @Override
    public void eraseCredentials() {
        // намеренно не стираем пароль
    }
}
