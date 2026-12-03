
package at.ac.technikum.xxoarena.model;

public class Game {

    private final Board board;
    private char currentPlayer;
    private GameStatus status;

    public Game() {
        board = new Board();
        currentPlayer = 'X';
        status = GameStatus.IN_PROGRESS;
    }

    public Board getBoard() {
        return board;
    }

    public char getCurrentPlayer() {
        return currentPlayer;
    }

    public GameStatus getStatus() {
        return status;
    }

    public boolean makeMove(int row, int col) {
        if (status != GameStatus.IN_PROGRESS) {
            return false;
        }

        if (!board.placeMark(row, col, currentPlayer)) {
            return false;
        }

        updateStatus();

        if (status == GameStatus.IN_PROGRESS) {
            currentPlayer = currentPlayer == 'X' ? 'O' : 'X';
        }

        return true;
    }

    private void updateStatus() {
        char winner = findWinner();

        if (winner == 'X') {
            status = GameStatus.X_WINS;
        } else if (winner == 'O') {
            status = GameStatus.O_WINS;
        } else if (board.isFull()) {
            status = GameStatus.DRAW;
        }
    }

    private char findWinner() {
        for (int i = 0; i < 3; i++) {
            if (board.getCell(i, 0) != ' ' &&

                    board.getCell(i, 0) == board.getCell(i, 1) &&
                    board.getCell(i, 1) == board.getCell(i, 2)) {
                return board.getCell(i, 0);
            }

            if (board.getCell(0, i) != ' ' &&
                    board.getCell(0, i) == board.getCell(1, i) &&
                    board.getCell(1, i) == board.getCell(2, i)) {
                return board.getCell(0, i);
            }
        }

        if (board.getCell(0, 0) != ' ' &&
                board.getCell(0, 0) == board.getCell(1, 1) &&
                board.getCell(1, 1) == board.getCell(2, 2)) {
            return board.getCell(0, 0);
        }

        if (board.getCell(0, 2) != ' ' &&
                board.getCell(0, 2) == board.getCell(1, 1) &&
                board.getCell(1, 1) == board.getCell(2, 0)) {
            return board.getCell(0, 2);
        }

        return ' ';
    }

    public void reset() {
        board.reset();
        currentPlayer = 'X';
        status = GameStatus.IN_PROGRESS;
    }
}
