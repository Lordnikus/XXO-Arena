
package at.ac.technikum.xxoarena.controller;

import at.ac.technikum.xxoarena.model.Game;
import at.ac.technikum.xxoarena.model.GameStatus;
import at.ac.technikum.xxoarena.view.GameView;

public class GameController {

    private final Game game;
    private final GameView view;

    public GameController(Game game, GameView view) {
        this.game = game;
        this.view = view;

        setupEvents();
        updateView();
    }

    private void setupEvents() {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                final int r = row;
                final int c = col;

                view.getCellButton(row, col).setOnAction(event -> {
                    if (game.makeMove(r, c)) {
                        updateView();
                    }
                });
            }
        }

        view.getResetButton().setOnAction(event -> {
            game.reset();
            updateView();
        });
    }

    private void updateView() {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                char mark = game.getBoard().getCell(row, col);

                view.setCellText(row, col,
                        mark == ' ' ? "" : String.valueOf(mark));
            }
        }

        GameStatus status = game.getStatus();

        switch (status) {
            case IN_PROGRESS ->
                    view.setStatusText("Player " + game.getCurrentPlayer() + "'s turn");
            case X_WINS ->
                    view.setStatusText("Player X wins!");
            case O_WINS ->
                    view.setStatusText("Player O wins!");
            case DRAW ->
                    view.setStatusText("It's a draw!");
        }
    }
}
