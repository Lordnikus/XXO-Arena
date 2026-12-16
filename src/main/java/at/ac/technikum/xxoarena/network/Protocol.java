package at.ac.technikum.xxoarena.network;

import at.ac.technikum.xxoarena.model.Board;
import at.ac.technikum.xxoarena.model.Game;
import at.ac.technikum.xxoarena.model.GameStatus;

public final class Protocol {

    public static final String WELCOME = "WELCOME";
    public static final String WAITING = "WAITING";
    public static final String STATE = "STATE";
    public static final String ERROR = "ERROR";
    public static final String OPPONENT_LEFT = "OPPONENT_LEFT";
    public static final String MOVE = "MOVE";
    public static final String RESET = "RESET";

    static final char EMPTY_CELL = '-';
    private static final int CELL_COUNT = 9;
    static final String CHAT = "CHAT";
    private Protocol() {
    }

    static String encodeState(Game game) {
        Board board = game.getBoard();
        StringBuilder cells = new StringBuilder(CELL_COUNT);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                char mark = board.getCell(row, col);
                cells.append(mark == ' ' ? EMPTY_CELL : mark);
            }
        }
        return STATE + " " + cells + " " + game.getCurrentPlayer() + " " + game.getStatus().name();
    }

    static GameState decodeState(String payload) throws NetworkException {
        String[] parts = payload.trim().split(" ");
        if (parts.length != 3 || parts[0].length() != CELL_COUNT || parts[1].length() != 1) {
            throw new NetworkException("Invalid game state received: " + payload);
        }
        try {
            GameStatus status = GameStatus.valueOf(parts[2]);
            return new GameState(parts[0], parts[1].charAt(0), status);
        } catch (IllegalArgumentException e) {
            throw new NetworkException("Unknown game status received: " + parts[2], e);
        }
    }
}
