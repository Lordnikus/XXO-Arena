package at.ac.technikum.xxoarena.controller;

import at.ac.technikum.xxoarena.model.ComputerPlayer;
import at.ac.technikum.xxoarena.model.Difficulty;
import at.ac.technikum.xxoarena.model.Game;
import at.ac.technikum.xxoarena.model.GameStatus;
import at.ac.technikum.xxoarena.view.GameView;

public class ComputerGameController {

    private final Game game;
    private final GameView view;
    private final ComputerPlayer computer;

    public ComputerGameController(Game game, GameView view, Difficulty difficulty) {
        this.game = game;
        this.view = view;
        this.computer = new ComputerPlayer('O', difficulty);

        setupEvents();
        updateView();
    }

    private void setupEvents() {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                final int r = row;
                final int c = col;

                view.getCellButton(row, col).setOnAction(event -> handlePlayerMove(r, c));
            }
        }

        view.getResetButton().setOnAction(event -> {
            game.reset();
            updateView();
        });
    }

    private void handlePlayerMove(int row, int col) {
        if (!game.makeMove(row, col)) {
            return;
        }

        if (game.getStatus() == GameStatus.IN_PROGRESS) {
            int[] move = computer.chooseMove(game.getBoard());
            game.makeMove(move[0], move[1]);
        }

        updateView();
    }

    private void updateView() {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                char mark = game.getBoard().getCell(row, col);

                view.setCellText(row, col,
                        mark == ' ' ? "" : String.valueOf(mark));
            }
        }

        switch (game.getStatus()) {
            case IN_PROGRESS ->
                    view.setStatusText("Your turn (X)");
            case X_WINS ->
                    view.setStatusText("You win!");
            case O_WINS ->
                    view.setStatusText("Computer wins!");
            case DRAW ->
                    view.setStatusText("It's a draw!");
        }
    }
}
