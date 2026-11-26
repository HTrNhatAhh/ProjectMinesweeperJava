import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/**
 * Giao dien: noi chuot/phim voi Board va cap nhat man hinh.
 * Chuot trai: mo o | Chuot phai: cam/go co
 * F1: thong tin | F2: choi lai | F3: hien/an min (cheat) | F12: thang ngay
 */
public class MineSweeper extends JPanel implements ActionListener {

    private static final int ROWS = 9;
    private static final int COLUMNS = 9;
    private static final int MAX_BOMB_COUNT = 10;

    private final JLabel lblBombCount = new JLabel("", JLabel.CENTER);
    private final JLabel lblTimer = new JLabel("0", JLabel.CENTER);
    private final JButton btnReset = new JButton("Reset");
    private final JPanel pnlMain = new JPanel(new GridLayout(ROWS, COLUMNS));

    private final GameTimer gameTimer = new GameTimer(lblTimer);
    private final Board board = new Board(ROWS, COLUMNS, MAX_BOMB_COUNT);
    private final GameButton[][] buttons = new GameButton[ROWS][COLUMNS];
    private boolean showMines = false;

    public MineSweeper() {
        setLayout(new BorderLayout());
        add(pnlMain, BorderLayout.CENTER);
        addControlPanel();
        createButtons();
        bindKey(KeyEvent.VK_F1, this::showAbout);
        bindKey(KeyEvent.VK_F2, this::restartGame);
        bindKey(KeyEvent.VK_F3, this::toggleShowMines);
        bindKey(KeyEvent.VK_F12, this::cheatWin);
        refreshAll();
    }

    private void addControlPanel() {
        btnReset.setToolTipText("<html>Nhan <b>F2</b> de choi lai</html>");
        btnReset.setFocusable(false);
        btnReset.addActionListener(this);

        JPanel resetPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        resetPanel.add(btnReset);

        JPanel topPanel = new JPanel(new GridLayout(1, 3));
        topPanel.add(lblBombCount);
        topPanel.add(resetPanel);
        topPanel.add(lblTimer);
        add(topPanel, BorderLayout.NORTH);
    }

    private void createButtons() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLUMNS; c++) {
                final GameButton button = new GameButton(board.getCell(r, c));
                button.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseReleased(MouseEvent e) {
                        // chi tinh khi nha chuot van nam tren o nay
                        if (button.contains(e.getPoint())) {
                            handleClick(button.getCell(), e.getButton());
                        }
                    }
                });
                buttons[r][c] = button;
                pnlMain.add(button);
            }
        }
    }

    private void bindKey(int keyCode, Runnable action) {
        String name = "key" + keyCode;
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyCode, 0), name);
        getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private void handleClick(Cell cell, int mouseButton) {
        if (board.getGameState() == GameState.Finished) {
            return;
        }
        if (mouseButton == MouseEvent.BUTTON1) {
            boolean firstClick = board.getGameState() == GameState.NotStarted;
            board.reveal(cell.getRow(), cell.getColumn());
            if (firstClick && board.getGameState() == GameState.Playing) {
                gameTimer.start();
            }
        } else if (mouseButton == MouseEvent.BUTTON3) {
            board.toggleFlag(cell.getRow(), cell.getColumn());
        }
        afterMove();
    }

    private void cheatWin() {
        board.cheatWin();
        afterMove();
    }

    private void afterMove() {
        refreshAll();
        if (board.getGameState() == GameState.Finished) {
            gameTimer.stop();
            String message = board.isWon() ? "You win!" : "You lose the game :(";
            String title = board.isWon() ? "Congrats" : "Game Over";
            int type = board.isWon() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE;
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, message, title, type));
        }
    }

    private void restartGame() {
        gameTimer.reset();
        board.reset();
        refreshAll();
    }

    private void toggleShowMines() {
        showMines = !showMines;
        refreshAll();
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this, "Minesweeper 9x9 - Java Swing", "About",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshAll() {
        for (GameButton[] row : buttons) {
            for (GameButton button : row) {
                button.update(showMines);
            }
        }
        lblBombCount.setText(String.valueOf(board.getFlagsLeft()));
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == btnReset) {
            restartGame();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("MineSweeper");
            frame.setLayout(new BorderLayout());
            frame.add(new MineSweeper());
            frame.setResizable(false);
            frame.setSize(300, 380);
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}