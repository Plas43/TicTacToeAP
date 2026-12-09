package com.ttt.domain.model;

import org.springframework.stereotype.Component;

@Component
public class Board {

    private int[][] matrix;

    public Board() {}

    public int[][] getMatrix() {
        return matrix;
    }

    public void setMatrix(int[][] matrix) {
        this.matrix = matrix;
    }
}
