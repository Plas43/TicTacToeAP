package com.ttt.di.security.jwt;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.UUID;

public class JwtAuthentication implements Authentication {

    private final UUID userId;
    private final Collection<? extends GrantedAuthority> authorities;
    private boolean authenticated;
    private Object details;

    public JwtAuthentication(UUID userId,
                             Collection<? extends GrantedAuthority> authorities,
                             boolean authenticated) {
        this(userId, authorities, authenticated, null);
    }

    public JwtAuthentication(UUID userId,
                             Collection<? extends GrantedAuthority> authorities,
                             boolean authenticated,
                             Object details) {
        this.userId = userId;
        this.authorities = authorities;
        this.authenticated = authenticated;
        this.details = details;
    }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public Object getCredentials() { return null; }
    @Override public Object getDetails()     { return details; }   // ← required
    @Override public Object getPrincipal()   { return userId; }
    @Override public String getName()        { return userId.toString(); }      // todo ap 4/10 misnomer?
    @Override public boolean isAuthenticated() { return authenticated; }
    @Override public void setAuthenticated(boolean authenticated) { this.authenticated = authenticated; }

    public UUID getUserId() {
        return userId;
    }
}