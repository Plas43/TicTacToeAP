package com.ttt.domain.service.impl;

import com.ttt.datasource.repository.GameRepository;
import com.ttt.domain.model.Board;
import com.ttt.domain.model.Game;
import com.ttt.web.model.MoveRequest;
import org.springframework.stereotype.Service;

@Service
public class MinimaxService {

    private GameRepository gameRepository;

    public MinimaxService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public int isGameOver(Board board) {

        int[][] matrix = board.getMatrix();


        // [X][X][X]
        // [ ][O][ ]
        // [O][ ][ ]


        // проверка каждого ряда
        for (int row = 0; row < 3; row++) {
            if (matrix[row][0] != 0 &&
                    matrix[row][0] == matrix[row][1] &&
                    matrix[row][1] == matrix[row][2]) {
                if (matrix[row][0] == 1) {
                    return 1;
                } else  {
                    return -1;
                }
            }
        }

        //
        for (int col = 0; col < 3; col++) {
            if (matrix[0][col] != 0 &&
                    matrix[0][col] == matrix[1][col] &&
                    matrix[1][col] == matrix[2][col]) {
                if (matrix[0][col] == 1) {
                    return 1;
                } else  {
                    return -1;
                }
            }
        }

        if (matrix[0][0] != 0 &&
                matrix[0][0] == matrix[1][1] &&
                matrix[1][1] == matrix[2][2]) {
            if (matrix[0][0] == 1) {
                return 1;
            } else  {
                return -1;
            }
        }

        if (matrix[0][2] != 0 &&
                matrix[0][2] == matrix[1][1] &&
                matrix[1][1] == matrix[2][0]) {
            if (matrix[0][2] == 1) {
                return 1;
            } else  {
                return -1;
            }
        }


//        // если есть хотя бы одна пустая ячейка, игра ещё не завершена
//        for (int row = 0; row < 3; row++) {
//            for (int col = 0; col < 3; col++) {
//                if (matrix[row][col] == 0) {
//                    return 2;   // игра ещё не завершена
//                }
//            }
//        }

        if (!isFull(matrix)) {
            return 2;   // игра ещё не завершена
        }

        return 0;  // ничья
    }

    public boolean isNextMoveOk(Game game, MoveRequest moveRequest) {

        Board board = game.getBoard();
        int[][] matrix = board.getMatrix();

        int moveRow = moveRequest.getRow();
        int moveCol = moveRequest.getCol();


        // проверяем не все ячейки, а только ту, в которую мы хотим походить
        try {
            if (matrix[moveRow][moveCol] == 0) {
                return true;
            } else {
                return false;
            }
        } catch (IndexOutOfBoundsException e) {     // если за пределами матрицы ( >= 3)
            return false;
        }



    }

    public Game nextComputerMoveByMinimax(Game game) {

        int[][] matrix = game.getBoard().getMatrix();

        int[][] matrixAfterComputerMove = makeBestMove(matrix, -1);

        game.getBoard().setMatrix(matrixAfterComputerMove);

        return game;
    }

    public int[][] makeBestMove(int[][] board, int player) {
        int[][] copy = deepCopy(board);

        int bestScore = Integer.MIN_VALUE;
        int bestRow = -1;
        int bestCol = -1;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (copy[i][j] == 0) {
                    copy[i][j] = player;
                    int score = minimax(copy, false, player);
                    copy[i][j] = 0;

                    if (score > bestScore) {
                        bestScore = score;
                        bestRow = i;
                        bestCol = j;
                    }
                }
            }
        }

        if (bestRow != -1) {
            copy[bestRow][bestCol] = player;
        }

        return copy;
    }

    private int minimax(int[][] board, boolean isMaximizing, int aiPlayer) {
        int winner = getWinner(board);
        if (winner != 0) {      // если игра завершена
            if (winner == aiPlayer) {
                return 10;
            } else {
                return -10;
            }
        }
        if (isFull(board)) {    // если ничья
            return 0;
        }

        int currentPlayer = isMaximizing ? aiPlayer : -aiPlayer;


        // МАКСИмизируем шансы компьютера
        if (isMaximizing) {
            int best = Integer.MIN_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (board[i][j] == 0) {
                        board[i][j] = currentPlayer;
                        best = Math.max(best, minimax(board, false, aiPlayer));
                        board[i][j] = 0;
                    }
                }
            }
            return best;

            // МИНИмизируем шансы человека
        } else {
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (board[i][j] == 0) {
                        board[i][j] = currentPlayer;
                        best = Math.min(best, minimax(board, true, aiPlayer));
                        board[i][j] = 0;
                    }
                }
            }
            return best;
        }
    }

    private int getWinner(int[][] b) {
        for (int i = 0; i < 3; i++) {
            int row = b[i][0] + b[i][1] + b[i][2];
            if (row == 3) return 1;
            if (row == -3) return -1;
        }

        for (int j = 0; j < 3; j++) {
            int col = b[0][j] + b[1][j] + b[2][j];
            if (col == 3) return 1;
            if (col == -3) return -1;
        }

        int diagonal1 = b[0][0] + b[1][1] + b[2][2];
        int diagonal2 = b[0][2] + b[1][1] + b[2][0];

        if (diagonal1 == 3 || diagonal2 == 3) return 1;
        if (diagonal1 == -3 || diagonal2 == -3) return -1;

        return 0;  // НЕ НИЧЬЯ     // а ещё НЕТ победителя
    }

    private boolean isFull(int[][] board) {
        for (int[] row : board) {
            for (int cell : row) {
                if (cell == 0) return false;
            }
        }
        return true;
    }

    private int[][] deepCopy(int[][] board) {
        int[][] copy = new int[3][3];
        for (int i = 0; i < 3; i++) {
            System.arraycopy(board[i], 0, copy[i], 0, 3);
        }
        return copy;
    }
}
