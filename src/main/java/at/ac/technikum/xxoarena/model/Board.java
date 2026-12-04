
package at.ac.technikum.xxoarena.model;

public class Board {

    private final char[][] cells;

    public Board() {
        cells = new char[3][3];
        reset(); // Makes all cells empty
    }

    public char getCell(int row, int col) {
        return cells[row][col];
    }

    public boolean isCellEmpty(int row, int col) {
        return cells[row][col] == ' ';
    }

    public boolean placeMark(int row, int col, char mark) {
        if (row < 0 || row >= 3 || col < 0 || col >= 3) {
            return false;
        }

        if (mark != 'X' && mark != 'O') {
            return false;
        }

        if (!isCellEmpty(row, col)) {
            return false;
        }

        cells[row][col] = mark;
        return true;
    }

    public boolean isFull() {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (isCellEmpty(row, col)) {
                    return false;
                }
            }
        }
        return true;
    }

    public void reset() {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                cells[row][col] = ' ';
            }
        }
    }

}
