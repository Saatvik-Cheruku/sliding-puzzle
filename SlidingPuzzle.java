import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class SlidingPuzzle extends JFrame {
    private static final int SIZE = 3;
    private JButton[][] buttons = new JButton[SIZE][SIZE];
    private int[][] board = new int[SIZE][SIZE];
    private int blankRow, blankCol;
    private JButton shuffleButton, themeButton, hintButton, undoButton;
    private JLabel moveLabel;
    private int moveCount = 0;
    private java.util.Stack<int[][]> undoStack = new java.util.Stack<>();
    private enum Theme {
        LIGHT(Color.WHITE, Color.LIGHT_GRAY, Color.BLACK),
        DARK(new Color(60,63,65), new Color(43,43,43), Color.WHITE);
        final Color tileColor, blankColor, textColor;
        Theme(Color tileColor, Color blankColor, Color textColor) {
            this.tileColor = tileColor;
            this.blankColor = blankColor;
            this.textColor = textColor;
        }
    }
    private Theme currentTheme = Theme.LIGHT;

    public SlidingPuzzle() {
        setTitle("8-Puzzle Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        JPanel gridPanel = new JPanel(new GridLayout(SIZE, SIZE, 2, 2));
        Font font = new Font("Arial", Font.BOLD, 32);
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                JButton btn = new JButton();
                btn.setFont(font);
                btn.addActionListener(new TileListener(i, j));
                buttons[i][j] = btn;
                gridPanel.add(btn);
            }
        }
        add(gridPanel, BorderLayout.CENTER);
        JPanel controlPanel = new JPanel();
        shuffleButton = new JButton("Shuffle");
        shuffleButton.addActionListener(e -> shuffleAndUpdate());
        controlPanel.add(shuffleButton);
        themeButton = new JButton("Theme");
        themeButton.addActionListener(e -> switchTheme());
        controlPanel.add(themeButton);
        hintButton = new JButton("Hint");
        hintButton.addActionListener(e -> showHint());
        controlPanel.add(hintButton);
        undoButton = new JButton("Undo");
        undoButton.addActionListener(e -> undoMove());
        controlPanel.add(undoButton);
        moveLabel = new JLabel("Moves: 0");
        controlPanel.add(moveLabel);
        add(controlPanel, BorderLayout.SOUTH);
        setSize(400, 500);
        setLocationRelativeTo(null);
        shuffleAndUpdate();
        setVisible(true);
    }

    private void shuffleAndUpdate() {
        do {
            shuffleBoard();
        } while (!isSolvable() || isSolved());
        moveCount = 0;
        moveLabel.setText("Moves: 0");
        undoStack.clear();
        updateButtons();
    }

    private void shuffleBoard() {
        java.util.List<Integer> tiles = new ArrayList<>();
        for (int i = 1; i <= 8; i++) tiles.add(i);
        tiles.add(0);
        Collections.shuffle(tiles);
        for (int i = 0, k = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++, k++) {
                board[i][j] = tiles.get(k);
                if (board[i][j] == 0) {
                    blankRow = i;
                    blankCol = j;
                }
            }
        }
    }

    private boolean isSolvable() {
        int[] arr = new int[SIZE * SIZE];
        int k = 0;
        for (int i = 0; i < SIZE; i++)
            for (int j = 0; j < SIZE; j++)
                arr[k++] = board[i][j];
        int inv = 0;
        for (int i = 0; i < arr.length; i++) {
            for (int j = i + 1; j < arr.length; j++) {
                if (arr[i] != 0 && arr[j] != 0 && arr[i] > arr[j]) inv++;
            }
        }
        return inv % 2 == 0;
    }

    private void updateButtons() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                JButton btn = buttons[i][j];
                if (board[i][j] == 0) {
                    btn.setText("");
                    btn.setBackground(currentTheme.blankColor);
                } else {
                    btn.setText(String.valueOf(board[i][j]));
                    btn.setBackground(currentTheme.tileColor);
                }
                btn.setForeground(currentTheme.textColor);
                btn.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            }
        }
    }

    private void switchTheme() {
        currentTheme = (currentTheme == Theme.LIGHT) ? Theme.DARK : Theme.LIGHT;
        updateButtons();
    }

    private void moveTile(int row, int col) {
        if ((Math.abs(blankRow - row) == 1 && blankCol == col) ||
            (Math.abs(blankCol - col) == 1 && blankRow == row)) {
            undoStack.push(copyBoard());
            board[blankRow][blankCol] = board[row][col];
            board[row][col] = 0;
            blankRow = row;
            blankCol = col;
            moveCount++;
            moveLabel.setText("Moves: " + moveCount);
            updateButtons();
            if (isSolved()) {
                JOptionPane.showMessageDialog(this, "Congratulations! You solved the puzzle in " + moveCount + " moves.");
            }
        }
    }

    private int[][] copyBoard() {
        int[][] copy = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++)
            System.arraycopy(board[i], 0, copy[i], 0, SIZE);
        return copy;
    }

    private void undoMove() {
        if (!undoStack.isEmpty()) {
            int[][] prev = undoStack.pop();
            for (int i = 0; i < SIZE; i++)
                System.arraycopy(prev[i], 0, board[i], 0, SIZE);
            for (int i = 0; i < SIZE; i++)
                for (int j = 0; j < SIZE; j++)
                    if (board[i][j] == 0) { blankRow = i; blankCol = j; }
            moveCount = Math.max(0, moveCount - 1);
            moveLabel.setText("Moves: " + moveCount);
            updateButtons();
        }
    }

    private void showHint() {
        int bestRow = -1, bestCol = -1, minDist = Integer.MAX_VALUE;
        for (int d = 0; d < 4; d++) {
            int nr = blankRow + (d == 0 ? -1 : d == 1 ? 1 : 0);
            int nc = blankCol + (d == 2 ? -1 : d == 3 ? 1 : 0);
            if (nr >= 0 && nr < SIZE && nc >= 0 && nc < SIZE && board[nr][nc] != 0) {
                int val = board[nr][nc];
                int goalR = (val - 1) / SIZE, goalC = (val - 1) % SIZE;
                int dist = Math.abs(goalR - blankRow) + Math.abs(goalC - blankCol);
                if (dist < minDist) {
                    minDist = dist;
                    bestRow = nr;
                    bestCol = nc;
                }
            }
        }
        if (bestRow != -1 && bestCol != -1) {
            buttons[bestRow][bestCol].setBackground(Color.YELLOW);
            javax.swing.Timer t = new javax.swing.Timer(500, e -> updateButtons());
            t.setRepeats(false);
            t.start();
        }
    }

    private boolean isSolved() {
        int k = 1;
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (i == SIZE - 1 && j == SIZE - 1) {
                    if (board[i][j] != 0) return false;
                } else {
                    if (board[i][j] != k++) return false;
                }
            }
        }
        return true;
    }

    private class TileListener implements ActionListener {
        private int row, col;
        public TileListener(int row, int col) {
            this.row = row;
            this.col = col;
        }
        public void actionPerformed(ActionEvent e) {
            moveTile(row, col);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SlidingPuzzle::new);
    }
} 