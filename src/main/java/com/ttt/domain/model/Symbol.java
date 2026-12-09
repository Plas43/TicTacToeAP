package com.ttt.domain.model;

public enum Symbol {
    X,
    O;

    @Override
    public String toString() {
        return name();
    }
}
