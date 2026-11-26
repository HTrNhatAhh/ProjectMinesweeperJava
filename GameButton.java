import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.JButton;

/**
 * Nut hien thi cho mot Cell. Chi lo viec ve (chu va mau), khong chua luat choi.
 */
public class GameButton extends JButton {
    private static final Color COVERED = new Color(255, 255, 153);

    private final Cell cell;

    public GameButton(Cell cell) {
        this.cell = cell;
        setMargin(new Insets(0, 0, 0, 0));
        setFocusable(false);
        setOpaque(true);
        setFont(getFont().deriveFont(Font.BOLD, 14f));
    }

    public Cell getCell() {
        return cell;
    }

    /** Cap nhat chu va mau theo trang thai hien tai cua Cell. */
    public void update(boolean showMines) {
        switch (cell.getState()) {
            case Initial:
                setText("");
                setBackground(showMines && cell.isBomb() ? Color.MAGENTA : COVERED);
                break;
            case Marked:
                setText("\u00B6");
                setBackground(COVERED);
                break;
            case WrongMarked:
                setText("X");
                setBackground(Color.ORANGE);
                break;
            case Clicked:
                if (cell.isBomb()) {
                    setText("*");
                    setBackground(Color.RED);
                } else if (cell.getAdjacentBombs() > 0) {
                    setText(String.valueOf(cell.getAdjacentBombs()));
                    setBackground(Color.GREEN);
                } else {
                    setText("");
                    setBackground(Color.LIGHT_GRAY);
                }
                break;
            default:
                break;
        }
    }
}