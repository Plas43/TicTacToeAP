package com.ttt.web.mapper;

import com.ttt.domain.model.Board;
import com.ttt.domain.model.Game;
import com.ttt.web.model.GameAsList;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class WebGameMapper {

    public GameAsList toGameAsList(Game game) {
        GameAsList response = new GameAsList();

        response.setUuid(game.getUUID().toString());
        response.setBoardAsList(convertFieldToList(game.getBoard().getMatrix()));

        return response;
    }

    public Game toGame(GameAsList gameAsList) {
        Game game = new Game();

        UUID uuid = UUID.fromString(gameAsList.getUuid());
        game.setUUID(uuid);

        int[][] matrix = convertListToField(gameAsList.getBoardAsList());
        Board board = new Board();
        board.setMatrix(matrix);
        game.setBoard(board);

        return game;
    }

    private List<List<String>> convertFieldToList(int[][] matrix) {
        List<List<String>> result = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            List<String> row = new ArrayList<>();
            for (int j = 0; j < 3; j++) {
                row.add(matrix[i][j] == 1 ? "X" : matrix[i][j] == -1 ? "O" : " ");
            }
            result.add(row);
        }
        return result;
    }

    private int[][] convertListToField(List<List<String>> list) {
        int[][] result = new int[3][3];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                String value = list.get(i).get(j);
                result[i][j] = "X".equals(value) ? 1 : "O".equals(value) ? -1 : 0;
            }
        }

        return result;
    }
}