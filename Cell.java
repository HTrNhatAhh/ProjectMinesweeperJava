/**

 */
public class Cell {
    private final int row;
    private final int column;
    private boolean bomb = false;
    private int adjacentBombs = 0;
    private State state = State.Initial;

    public Cell(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public boolean isBomb() {
        return bomb;
    }

    public void setBomb(boolean bomb) {
        this.bomb = bomb;
    }

    public int getAdjacentBombs() {
        return adjacentBombs;
    }

    public void setAdjacentBombs(int adjacentBombs) {
        this.adjacentBombs = adjacentBombs;
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    /** Dua o ve trang thai ban dau (giu nguyen doi tuong de GameButton van tro dung). */
    public void reset() {
        bomb = false;
        adjacentBombs = 0;
        state = State.Initial;
    }
}