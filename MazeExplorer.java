import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class MazeExplorer extends JFrame implements KeyListener, ActionListener {

    // Maze/grid size and fog radius
    final int ROWS = 12, COLS = 16, CELL_SIZE = 40, FOG_RADIUS = 2;
    MazeCell[][] grid;
    Point player, exit;
    Set<Point> stars = new HashSet<>();
    int score = 0;
    int timeLeft = 120; // 2 minutes

    javax.swing.Timer timer;
    JLabel infoLabel;

    public MazeExplorer() {
        setTitle("Maze Explorer – Find the Exit!");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Info/timer bar
        infoLabel = new JLabel(" Use arrows to move | Score: 0 | Time: 02:00 ", SwingConstants.CENTER);
        infoLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        infoLabel.setBackground(new Color(40, 40, 60));
        infoLabel.setForeground(Color.WHITE);
        infoLabel.setOpaque(true);
        infoLabel.setPreferredSize(new Dimension(0, 40));
        add(infoLabel, BorderLayout.NORTH);

        // Maze panel
        MazePanel mazePanel = new MazePanel();
        add(mazePanel, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        addKeyListener(this);
        setFocusable(true);

        startNewGame();
    }

    void startNewGame() {
        // Maze generation
        grid = new MazeCell[ROWS][COLS];
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                grid[r][c] = new MazeCell();

        generateMaze(0, 0);

        player = new Point(0, 0);
        exit = new Point(ROWS - 1, COLS - 1);

        // Place stars
        stars.clear();
        Random rand = new Random();
        while (stars.size() < 9) {
            int r = rand.nextInt(ROWS), c = rand.nextInt(COLS);
            Point star = new Point(r, c);
            if (!star.equals(player) && !star.equals(exit)) {
                stars.add(star);
            }
        }
        score = 0;
        timeLeft = 120;
        updateInfo();

        if (timer != null) timer.stop();
        timer = new javax.swing.Timer(1000, this);
        timer.start();

        repaint();
    }

    void generateMaze(int r, int c) {
        grid[r][c].visited = true;
        int[] dirs = {0, 1, 2, 3};
        shuffleArray(dirs);
        for (int dir : dirs) {
            int nr = r, nc = c;
            switch (dir) {
                case 0 -> nr--;
                case 1 -> nc++;
                case 2 -> nr++;
                case 3 -> nc--;
            }
            if (nr >= 0 && nr < ROWS && nc >= 0 && nc < COLS && !grid[nr][nc].visited) {
                grid[r][c].walls[dir] = false;
                grid[nr][nc].walls[(dir + 2) % 4] = false;
                generateMaze(nr, nc);
            }
        }
    }

    void shuffleArray(int[] arr) {
        Random rand = new Random();
        for (int i = arr.length - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            int tmp = arr[i];
            arr[i] = arr[j];
            arr[j] = tmp;
        }
    }

    void updateInfo() {
        int min = timeLeft / 60, sec = timeLeft % 60;
        infoLabel.setText(
            " Use arrows to move | Score: " + score + " | Time: " + String.format("%02d:%02d", min, sec) + " "
        );
    }

    class MazePanel extends JPanel {
        MazePanel() {
            setPreferredSize(new Dimension(COLS * CELL_SIZE, ROWS * CELL_SIZE));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            // Draw maze with fog-of-war
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    int dx = Math.abs(player.x - r);
                    int dy = Math.abs(player.y - c);
                    boolean visible = dx + dy <= FOG_RADIUS;
                    if (visible) {
                        g.setColor(new Color(230, 240, 255));
                    } else {
                        g.setColor(new Color(55, 65, 90));
                    }
                    g.fillRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);

                    if (visible) {
                        g.setColor(new Color(100, 100, 140));
                        for (int w = 0; w < 4; w++) {
                            if (grid[r][c].walls[w]) {
                                int x1 = c * CELL_SIZE, y1 = r * CELL_SIZE;
                                int x2 = x1, y2 = y1;
                                switch (w) {
                                    case 0 -> x2 += CELL_SIZE; // Top
                                    case 1 -> { x1 += CELL_SIZE; x2 += CELL_SIZE; y2 += CELL_SIZE; }
                                    case 2 -> { y1 += CELL_SIZE; x2 += CELL_SIZE; y2 += CELL_SIZE; }
                                    case 3 -> y2 += CELL_SIZE;
                                }
                                g.drawLine(x1, y1, x2, y2);
                            }
                        }
                        // Draw star
                        if (stars.contains(new Point(r, c))) {
                            g.setColor(new Color(255, 215, 0));
                            g.fillOval(c * CELL_SIZE + 11, r * CELL_SIZE + 11, 18, 18);
                        }
                        // Draw exit
                        if (exit.equals(new Point(r, c))) {
                            g.setColor(new Color(60, 180, 75));
                            g.fillRect(c * CELL_SIZE + 10, r * CELL_SIZE + 10, 20, 20);
                        }
                    }
                }
            }
            // Draw player
            g.setColor(new Color(66, 133, 244));
            g.fillOval(player.y * CELL_SIZE + 5, player.x * CELL_SIZE + 5, CELL_SIZE - 10, CELL_SIZE - 10);
        }
    }

    boolean canMove(int dr, int dc) {
        int r = player.x, c = player.y;
        int dir = -1;
        if (dr == -1 && dc == 0) dir = 0; // Up
        if (dr == 0 && dc == 1) dir = 1;  // Right
        if (dr == 1 && dc == 0) dir = 2;  // Down
        if (dr == 0 && dc == -1) dir = 3; // Left
        if (dir == -1) return false;
        return !grid[r][c].walls[dir];
    }

    void movePlayer(int dr, int dc) {
        if (timer == null || timeLeft <= 0) return;
        if (!canMove(dr, dc)) return;

        int nr = player.x + dr, nc = player.y + dc;
        player = new Point(nr, nc);

        // Collect star if present
        if (stars.remove(player)) {
            score += 10;
        }
        // Win
        if (player.equals(exit)) {
            timer.stop();
            updateInfo();
            JOptionPane.showMessageDialog(this, "You escaped the maze!\nScore: " + score, "Victory", JOptionPane.INFORMATION_MESSAGE);
            startNewGame();
            return;
        }

        updateInfo();
        repaint();
    }

    // Key events
    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> movePlayer(-1, 0);
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> movePlayer(0, 1);
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> movePlayer(1, 0);
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> movePlayer(0, -1);
        }
    }
    @Override
    public void keyTyped(KeyEvent e) {}
    @Override
    public void keyReleased(KeyEvent e) {}

    // Timer tick
    @Override
    public void actionPerformed(ActionEvent e) {
        if (--timeLeft <= 0) {
            timer.stop();
            updateInfo();
            JOptionPane.showMessageDialog(this, "Time's up!", "Maze Explorer", JOptionPane.WARNING_MESSAGE);
            startNewGame();
        } else {
            updateInfo();
            repaint();
        }
    }

    // Maze cell structure
    static class MazeCell {
        boolean[] walls = {true, true, true, true}; // N E S W
        boolean visited = false;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MazeExplorer::new);
    }
}
