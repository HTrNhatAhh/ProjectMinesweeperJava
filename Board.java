import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Luat choi Do min. Lop nay khong biet gi ve Swing,
 * nen co the test bang System.out.println ma khong can mo cua so.
 */
public class Board {
    private final int rows;
    private final int columns;
    private final int bombCount;
    private final Cell[][] cells;

    private GameState gameState;
    private boolean won;
    private int flagsLeft;

    public Board(int rows, int columns, int bombCount) {
        this.rows = rows;
        this.columns = columns;
        this.bombCount = bombCount;
        this.cells = new Cell[rows][columns];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                cells[r][c] = new Cell(r, c);
            }
        }
        reset();
    }

    // ------------------------------------------------------------ Getters

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public Cell getCell(int row, int column) {
        return cells[row][column];
    }

    public GameState getGameState() {
        return gameState;
    }

    public boolean isWon() {
        return won;
    }

    public int getFlagsLeft() {
        return flagsLeft;
    }

    // -------------------------------------------------------------- Rules

    public void reset() {
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                cell.reset();
            }
        }
        gameState = GameState.NotStarted;
        won = false;
        flagsLeft = bombCount;
    }

    /** Mo mot o. Lan mo dau tien se dat min (tranh o do va cac o xung quanh). */
    public void reveal(int row, int column) {
        if (gameState == GameState.Finished) {
            return;
        }
        Cell cell = cells[row][column];
        if (cell.getState() != State.Initial) {
            return; // da mo hoac dang cam co
        }
        if (gameState == GameState.NotStarted) {
            placeMines(cell);
            gameState = GameState.Playing;
        }
        if (cell.isBomb()) {
            lose();
            return;
        }
        floodReveal(cell);
        if (checkWin()) {
            win();
        }
    }

    /** Cam / go co. */
    public void toggleFlag(int row, int column) {
        if (gameState == GameState.Finished) {
            return;
        }
        Cell cell = cells[row][column];
        if (cell.getState() == State.Marked) {
            cell.setState(State.Initial);
            flagsLeft++;
        } else if (cell.getState() == State.Initial) {
            cell.setState(State.Marked);
            flagsLeft--;
        }
    }

    /** Phim tat F12: thang ngay (chi khi dang choi, vi luc do min da duoc dat). */
    public void cheatWin() {
        if (gameState != GameState.Playing) {
            return;
        }
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                if (!cell.isBomb()) {
                    cell.setState(State.Clicked);
                }
            }
        }
        win();
    }

    public List<Cell> getNeighbors(Cell cell) {
        List<Cell> list = new ArrayList<>();
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) {
                    continue;
                }
                int r = cell.getRow() + dr;
                int c = cell.getColumn() + dc;
                if (r >= 0 && r < rows && c >= 0 && c < columns) {
                    list.add(cells[r][c]);
                }
            }
        }
        return list;
    }

    // ------------------------------------------------------------ Internals

    private void placeMines(Cell first) {
        List<Cell> candidates = new ArrayList<>();
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                boolean nearFirst = Math.abs(cell.getRow() - first.getRow()) <= 1
                        && Math.abs(cell.getColumn() - first.getColumn()) <= 1;
                if (!nearFirst) {
                    candidates.add(cell);
                }
            }
        }
        Collections.shuffle(candidates);
        int count = Math.min(bombCount, candidates.size());
        for (int i = 0; i < count; i++) {
            candidates.get(i).setBomb(true);
        }

        for (Cell[] row : cells) {
            for (Cell cell : row) {
                int adjacent = 0;
                for (Cell neighbor : getNeighbors(cell)) {
                    if (neighbor.isBomb()) {
                        adjacent++;
                    }
                }
                cell.setAdjacentBombs(adjacent);
            }
        }
    }

    /** Mo o va "loang" ra cac o trong. Dung ngan xep nen khong lo tran stack. */
    private void floodReveal(Cell start) {
        Deque<Cell> stack = new ArrayDeque<>();
        stack.push(start);
        while (!stack.isEmpty()) {
            Cell cell = stack.pop();
            if (cell.getState() != State.Initial || cell.isBomb()) {
                continue;
            }
            cell.setState(State.Clicked);
            if (cell.getAdjacentBombs() == 0) {
                for (Cell neighbor : getNeighbors(cell)) {
                    stack.push(neighbor);
                }
            }
        }
    }

    private boolean checkWin() {
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                if (!cell.isBomb() && cell.getState() != State.Clicked) {
                    return false;
                }
            }
        }
        return true;
    }

    private void win() {
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                if (cell.isBomb()) {
                    cell.setState(State.Marked);
                }
            }
        }
        flagsLeft = 0;
        won = true;
        gameState = GameState.Finished;
    }

    private void lose() {
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                if (cell.isBomb() && cell.getState() != State.Marked) {
                    cell.setState(State.Clicked); // lo min
                } else if (!cell.isBomb() && cell.getState() == State.Marked) {
                    cell.setState(State.WrongMarked); // cam co sai
                }
            }
        }
        won = false;
        gameState = GameState.Finished;
    }
}