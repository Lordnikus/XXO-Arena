package at.ac.technikum.xxoarena.network;

import at.ac.technikum.xxoarena.model.GameStatus;

public record GameState(String cells, char currentPlayer, GameStatus status) {

    public char cellAt(int row, int col) {
        return cells.charAt(row * 3 + col);
    }

    public boolean isCellEmpty(int row, int col) {
        return cellAt(row, col) == Protocol.EMPTY_CELL;
    }
}
