package at.ac.technikum.xxoarena.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ComputerPlayer {

    private static final int[][][] LINES = {
            {{0, 0}, {0, 1}, {0, 2}},
            {{1, 0}, {1, 1}, {1, 2}},
            {{2, 0}, {2, 1}, {2, 2}},
            {{0, 0}, {1, 0}, {2, 0}},
            {{0, 1}, {1, 1}, {2, 1}},
            {{0, 2}, {1, 2}, {2, 2}},
            {{0, 0}, {1, 1}, {2, 2}},
            {{0, 2}, {1, 1}, {2, 0}}
    };

    private static final int[][] CORNERS = {{0, 0}, {0, 2}, {2, 0}, {2, 2}};

    private final char mark;
    private final char opponentMark;
    private final Difficulty difficulty;
    private final Random random = new Random();

    public ComputerPlayer(char mark, Difficulty difficulty) {
        this.mark = mark;
        this.opponentMark = mark == 'X' ? 'O' : 'X';
        this.difficulty = difficulty;
    }

    public char getMark() {
        return mark;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int[] chooseMove(Board board) {
        if (difficulty == Difficulty.EASY) {
            return randomMove(board);
        }

        int[] move = findWinningMove(board, mark);

        if (move == null) {
            move = findWinningMove(board, opponentMark);
        }

        if (move == null && board.isCellEmpty(1, 1)) {
            move = new int[]{1, 1};
        }

        if (move == null) {
            move = randomCorner(board);
        }

        if (move == null) {
            move = randomMove(board);
        }

        return move;
    }

    private int[] findWinningMove(Board board, char player) {
        for (int[][] line : LINES) {
            int count = 0;
            int[] emptyCell = null;

            for (int[] cell : line) {
                char value = board.getCell(cell[0], cell[1]);

                if (value == player) {
                    count++;
                } else if (value == ' ') {
                    emptyCell = cell;
                }
            }

            if (count == 2 && emptyCell != null) {
                return new int[]{emptyCell[0], emptyCell[1]};
            }
        }

        return null;
    }

    private int[] randomCorner(Board board) {
        List<int[]> freeCorners = new ArrayList<>();

        for (int[] corner : CORNERS) {
            if (board.isCellEmpty(corner[0], corner[1])) {
                freeCorners.add(new int[]{corner[0], corner[1]});
            }
        }

        if (freeCorners.isEmpty()) {
            return null;
        }

        return freeCorners.get(random.nextInt(freeCorners.size()));
    }

    private int[] randomMove(Board board) {
        List<int[]> freeCells = new ArrayList<>();

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (board.isCellEmpty(row, col)) {
                    freeCells.add(new int[]{row, col});
                }
            }
        }

        if (freeCells.isEmpty()) {
            return null;
        }

        return freeCells.get(random.nextInt(freeCells.size()));
    }
}
