
package game;

import entities.Player;
import entities.Enemy;

import javax.swing.JPanel;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Random;

public class GamePanel extends JPanel {

    private Maze maze;
    private Player player;
    private Enemy enemy;

    private Timer enemyTimer;
    private Random random = new Random();

    private boolean gameWon;
    private boolean gameOver;

    private static final int CELL_SIZE = 20;

    private static final Color WALL_COLOR = new Color(45, 45, 55);
    private static final Color PATH_COLOR = Color.WHITE;
    private static final Color START_COLOR = new Color(50, 190, 90);
    private static final Color EXIT_COLOR = new Color(230, 65, 65);
    private static final Color PLAYER_COLOR = new Color(40, 110, 240);
    private static final Color ENEMY_COLOR = Color.RED;

    public GamePanel() {

        setPreferredSize(new Dimension(600, 500));
        setBackground(Color.BLACK);
        setFocusable(true);

        initializeGame();
        setupControls();

        enemyTimer = new Timer(650, e -> moveEnemy());
        enemyTimer.start();
    }

    private void initializeGame() {

        maze = new Maze(19, 19);
        maze.generateMaze();

        player = new Player("Player", 100, 1, 1);

        enemy = new Enemy(
                "Monster", 50, 20,
                maze.getCols() - 2, 1
        );

        gameWon = false;
        gameOver = false;
    }

    private void setupControls() {

        addMovement("UP", "up", 0, -1);
        addMovement("DOWN", "down", 0, 1);
        addMovement("LEFT", "left", -1, 0);
        addMovement("RIGHT", "right", 1, 0);

        addMovement("W", "w", 0, -1);
        addMovement("S", "s", 0, 1);
        addMovement("A", "a", -1, 0);
        addMovement("D", "d", 1, 0);

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("R"), "restart");

        getActionMap().put("restart", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                restartGame();
            }
        });
    }

    private void addMovement(
            String key, String name, int dx, int dy) {

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(key), name);

        getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                movePlayer(dx, dy);
            }
        });
    }

    private void movePlayer(int dx, int dy) {

        if (gameWon || gameOver) {
            return;
        }

        int newX = player.getX() + dx;
        int newY = player.getY() + dy;

        int[][] grid = maze.getMaze();

        if (newX >= 0 && newX < maze.getCols()
                && newY >= 0 && newY < maze.getRows()
                && grid[newY][newX] == Maze.PATH) {

            player.move(newX, newY);
            player.addScore(10);

            checkCollision();

            if (!gameOver
                    && newX == maze.getCols() - 2
                    && newY == maze.getRows() - 2) {

                gameWon = true;
                enemyTimer.stop();
            }

            repaint();
        }
    }

    private void moveEnemy() {

        if (gameWon || gameOver) {
            return;
        }

        int[][] directions = {
            {0, -1}, {0, 1}, {-1, 0}, {1, 0}
        };

        ArrayList<int[]> possibleMoves = new ArrayList<>();

        for (int[] direction : directions) {

            int x = enemy.getX() + direction[0];
            int y = enemy.getY() + direction[1];

            if (x >= 0 && x < maze.getCols()
                    && y >= 0 && y < maze.getRows()
                    && maze.getMaze()[y][x] == Maze.PATH) {

                possibleMoves.add(new int[]{x, y});
            }
        }

        if (!possibleMoves.isEmpty()) {

            int[] next = possibleMoves.get(
                    random.nextInt(possibleMoves.size())
            );

            enemy.move(next[0], next[1]);

            checkCollision();
            repaint();
        }
    }

    private void checkCollision() {

        if (player.getX() == enemy.getX()
                && player.getY() == enemy.getY()) {

            player.setHealth(
                    Math.max(0,
                    player.getHealth() - enemy.getDamage())
            );

            enemy.move(maze.getCols() - 2, 1);

            if (player.getHealth() <= 0) {
                gameOver = true;
                enemyTimer.stop();
            }
        }
    }

    private void restartGame() {

        enemyTimer.stop();

        initializeGame();

        enemyTimer.start();

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        int[][] grid = maze.getMaze();

        int rows = maze.getRows();
        int cols = maze.getCols();

        int startX = (getWidth() - cols * CELL_SIZE) / 2;
        int startY = (getHeight() - rows * CELL_SIZE) / 2 + 20;

        g.setColor(Color.WHITE);
        g.drawString("MAZE ADVENTURE", 235, 20);
        g.drawString("Score: " + player.getScore(), 20, 20);
        g.drawString("Health: " + player.getHealth(), 480, 20);

        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                int x = startX + col * CELL_SIZE;
                int y = startY + row * CELL_SIZE;

                if (row == 1 && col == 1) {
                    g.setColor(START_COLOR);
                } else if (row == rows - 2
                        && col == cols - 2) {
                    g.setColor(EXIT_COLOR);
                } else if (grid[row][col] == Maze.WALL) {
                    g.setColor(WALL_COLOR);
                } else {
                    g.setColor(PATH_COLOR);
                }

                g.fillRect(x, y, CELL_SIZE, CELL_SIZE);

                g.setColor(Color.BLACK);
                g.drawRect(x, y, CELL_SIZE, CELL_SIZE);
            }
        }

        int px = startX + player.getX() * CELL_SIZE;
        int py = startY + player.getY() * CELL_SIZE;

        g.setColor(PLAYER_COLOR);
        g.fillOval(px + 3, py + 3, CELL_SIZE - 6, CELL_SIZE - 6);

        int ex = startX + enemy.getX() * CELL_SIZE;
        int ey = startY + enemy.getY() * CELL_SIZE;

        g.setColor(ENEMY_COLOR);
        g.fillOval(ex + 3, ey + 3, CELL_SIZE - 6, CELL_SIZE - 6);

        g.setColor(Color.WHITE);
        g.drawString("BLUE: PLAYER   RED: ENEMY", 200, 455);
        g.drawString("Press R to Restart", 240, 475);

        if (gameWon) {
            g.setColor(START_COLOR);
            g.drawString("YOU WIN! Congratulations!", 225, 45);
        }

        if (gameOver) {
            g.setColor(Color.RED);
            g.drawString("GAME OVER! Press R to retry.", 215, 45);
        }
    }
}
