package at.ac.technikum.xxoarena.controller;

import at.ac.technikum.xxoarena.model.GameStatus;
import at.ac.technikum.xxoarena.network.GameClient;
import at.ac.technikum.xxoarena.network.GameClientListener;
import at.ac.technikum.xxoarena.network.GameState;
import at.ac.technikum.xxoarena.network.NetworkException;
import at.ac.technikum.xxoarena.view.GameView;
import javafx.application.Platform;

public class NetworkGameController implements GameClientListener {

    private final GameView view;
    private final GameClient client;
    private char myMark = ' ';
    private GameState state;
    private boolean gameEnded;

    public NetworkGameController(GameView view) {
        this.view = view;
        this.client = new GameClient(this);
        setupEvents();
        view.setStatusText("Connecting...");
    }

    public void connect(String host, int port) throws NetworkException {
        client.connect(host, port);
    }

    public void disconnect() {
        client.close();
    }

    private void setupEvents() {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                final int r = row;
                final int c = col;
                view.getCellButton(row, col).setOnAction(event -> handleCellClick(r, c));
            }
        }
        view.getResetButton().setOnAction(event -> {
            if (!gameEnded) {
                client.sendReset();
            }
        });

        view.getSendButton().setOnAction(event -> sendChatMessage());
        view.getChatInput().setOnAction(event -> sendChatMessage());
    }

    private void handleCellClick(int row, int col) {
        if (gameEnded || state == null || !isMyTurn() || !state.isCellEmpty(row, col)) {
            return;
        }
        client.sendMove(row, col);
    }

    private boolean isMyTurn() {
        return state.status() == GameStatus.IN_PROGRESS && state.currentPlayer() == myMark;
    }

    @Override
    public void onAssigned(char mark) {
        Platform.runLater(() -> {
            myMark = mark;
            view.setStatusText("You are " + mark);
        });
    }

    @Override
    public void onWaitingForOpponent() {
        Platform.runLater(() -> view.setStatusText("You are " + myMark + " - waiting for opponent..."));
    }

    @Override
    public void onStateChanged(GameState newState) {
        Platform.runLater(() -> {
            state = newState;
            render();
        });
    }

    @Override
    public void onServerError(String message) {
        Platform.runLater(() -> view.setStatusText("Error: " + message));
    }

    @Override
    public void onOpponentLeft() {
        Platform.runLater(() -> endGame("Your opponent left the game"));
    }

    @Override
    public void onConnectionLost() {
        Platform.runLater(() -> endGame("Connection to server lost"));
    }

    private void endGame(String message) {
        if (gameEnded) {
            return;
        }
        gameEnded = true;
        view.setStatusText(message);
        view.getResetButton().setDisable(true);
        client.close();
    }

    private void render() {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                view.setCellText(row, col, state.isCellEmpty(row, col) ? "" : String.valueOf(state.cellAt(row, col)));
            }
        }
        view.setStatusText(statusText());
    }

    private String statusText() {
        return switch (state.status()) {
            case IN_PROGRESS -> isMyTurn()
                    ? "Your turn (" + myMark + ")"
                    : "Opponent's turn (" + state.currentPlayer() + ")";
            case X_WINS -> myMark == 'X' ? "You win!" : "You lose!";
            case O_WINS -> myMark == 'O' ? "You win!" : "You lose!";
            case DRAW -> "It's a draw!";
        };
    }


    private void sendChatMessage() {
        String message = view.getChatInput().getText().trim();

        if (message.isEmpty()) {
            return;
        }

        client.sendChatMessage(message);
        view.getChatInput().clear();
    }

    @Override
    public void onChatMessage(String message) {
        Platform.runLater(() -> view.addChatMessage(message));
    }
}
