
package game;

import entities.Player;
import entities.Enemy;
import items.Food;

import javax.swing.JPanel;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Objects;

public class GamePanel extends JPanel {

    private final Runnable onGameOver;
    private final Runnable onRestart;

    private Maze maze;
    private Player player;
    private Enemy enemy;

    private Food[][] foods;
    private int remainingFood;

    private Timer enemyTimer;

    private boolean gameWon;
    private boolean gameOver;

    private static final int CELL_SIZE = 20;

    private static final Color WALL_COLOR =
            new Color(20, 35, 130);

    private static final Color PATH_COLOR =
            Color.BLACK;

    private static final Color PLAYER_COLOR =
            Color.YELLOW;

    private static final Color ENEMY_COLOR =
            new Color(230, 40, 70);

    private static final Color FOOD_COLOR =
            new Color(255, 220, 160);

    public GamePanel() {
        this(() -> { }, () -> { });
    }

    public GamePanel(Runnable onGameOver, Runnable onRestart) {

        this.onGameOver = Objects.requireNonNull(onGameOver, "onGameOver");
        this.onRestart = Objects.requireNonNull(onRestart, "onRestart");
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

        player = new Player("Pacman", 100, 1, 1);

        enemy = new Enemy(
                "Ghost", 50, 20,
                maze.getCols() - 2, 1
        );

        foods = new Food[maze.getRows()][maze.getCols()];
        remainingFood = 0;

        int[][] grid = maze.getMaze();

        for (int row = 0; row < maze.getRows(); row++) {

            for (int col = 0; col < maze.getCols(); col++) {

                boolean isStart = row == 1 && col == 1;

                boolean isExit =
                        row == maze.getRows() - 2
                        && col == maze.getCols() - 2;

                boolean isEnemyStart =
                        row == 1 && col == maze.getCols() - 2;

                if (grid[row][col] == Maze.PATH
                        && !isStart
                        && !isExit
                        && !isEnemyStart) {

                    foods[row][col] = new Food(col, row);
                    remainingFood++;
                }
            }
        }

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

            collectFood();

            checkCollision();

            boolean reachedExit =
                    newX == maze.getCols() - 2
                    && newY == maze.getRows() - 2;

            if (!gameOver && reachedExit && remainingFood == 0) {
                gameWon = true;
                enemyTimer.stop();
            }

            repaint();
        }
    }

    private void collectFood() {

        int x = player.getX();
        int y = player.getY();

        Food food = foods[y][x];

        if (food != null && !food.isCollected()) {

            food.collect();

            player.addScore(10);

            remainingFood--;
        }
    }

    private void moveEnemy() {

        if (gameWon || gameOver) {
            return;
        }

        int rows = maze.getRows();
        int cols = maze.getCols();
        int[][] grid = maze.getMaze();
        int[][] directions = {
            {0, -1}, {0, 1}, {-1, 0}, {1, 0}
        };
        boolean[][] visited = new boolean[rows][cols];
        int[][] firstStepX = new int[rows][cols];
        int[][] firstStepY = new int[rows][cols];

        for (int row = 0; row < rows; row++) {
            Arrays.fill(firstStepX[row], -1);
            Arrays.fill(firstStepY[row], -1);
        }

        int enemyX = enemy.getX();
        int enemyY = enemy.getY();
        int playerX = player.getX();
        int playerY = player.getY();
        ArrayDeque<int[]> queue = new ArrayDeque<>();

        visited[enemyY][enemyX] = true;
        queue.addLast(new int[]{enemyX, enemyY});

        while (!queue.isEmpty()) {
            int[] current = queue.removeFirst();

            for (int[] direction : directions) {
                int x = current[0] + direction[0];
                int y = current[1] + direction[1];

                if (x < 0 || x >= cols || y < 0 || y >= rows
                        || grid[y][x] != Maze.PATH || visited[y][x]) {
                    continue;
                }

                visited[y][x] = true;
                if (current[0] == enemyX && current[1] == enemyY) {
                    firstStepX[y][x] = x;
                    firstStepY[y][x] = y;
                } else {
                    firstStepX[y][x] = firstStepX[current[1]][current[0]];
                    firstStepY[y][x] = firstStepY[current[1]][current[0]];
                }

                if (x == playerX && y == playerY) {
                    enemy.move(firstStepX[y][x], firstStepY[y][x]);
                    checkCollision();
                    repaint();
                    return;
                }

                queue.addLast(new int[]{x, y});
            }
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
                onGameOver.run();
            }
        }
    }

    public void restartGame() {

        enemyTimer.stop();

        initializeGame();

        enemyTimer.start();

        repaint();
        onRestart.run();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        int[][] grid = maze.getMaze();

        int rows = maze.getRows();
        int cols = maze.getCols();

        int startX = (getWidth() - cols * CELL_SIZE) / 2;
        int startY = (getHeight() - rows * CELL_SIZE) / 2 + 20;

        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.setColor(Color.YELLOW);

        g.drawString("PAC-MAN ADVENTURE", 210, 20);

        g.setColor(Color.WHITE);
        g.drawString("Score: " + player.getScore(), 20, 20);
        g.drawString("Health: " + player.getHealth(), 470, 20);
        g.drawString("Food left: " + remainingFood, 20, 40);

        // Draw maze and food
        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                int x = startX + col * CELL_SIZE;
                int y = startY + row * CELL_SIZE;

                if (grid[row][col] == Maze.WALL) {
                    g.setColor(WALL_COLOR);
                } else {
                    g.setColor(PATH_COLOR);
                }

                g.fillRect(x, y, CELL_SIZE, CELL_SIZE);

                g.setColor(new Color(30, 30, 65));
                g.drawRect(x, y, CELL_SIZE, CELL_SIZE);

                // Draw food
                Food food = foods[row][col];

                if (food != null && !food.isCollected()) {

                    g.setColor(FOOD_COLOR);

                    g.fillOval(
                            x + 8,
                            y + 8,
                            5,
                            5
                    );
                }
            }
        }

        // Draw exit
        int exitX = startX + (cols - 2) * CELL_SIZE;
        int exitY = startY + (rows - 2) * CELL_SIZE;

        g.setColor(new Color(30, 150, 70));
        g.drawRect(exitX + 2, exitY + 2,
                CELL_SIZE - 4, CELL_SIZE - 4);

        // Draw Pac-Man
        int px = startX + player.getX() * CELL_SIZE;
        int py = startY + player.getY() * CELL_SIZE;

        g.setColor(PLAYER_COLOR);

        g.fillArc(
                px + 2,
                py + 2,
                CELL_SIZE - 4,
                CELL_SIZE - 4,
                30,
                300
        );

        // Draw ghost
        int ex = startX + enemy.getX() * CELL_SIZE;
        int ey = startY + enemy.getY() * CELL_SIZE;

        g.setColor(ENEMY_COLOR);
        g.fillOval(ex + 2, ey + 2, CELL_SIZE - 4, CELL_SIZE - 4);

        // Ghost eyes
        g.setColor(Color.WHITE);
        g.fillOval(ex + 6, ey + 6, 5, 5);
        g.fillOval(ex + 12, ey + 6, 5, 5);

        g.setColor(Color.BLACK);
        g.fillOval(ex + 8, ey + 8, 2, 2);
        g.fillOval(ex + 14, ey + 8, 2, 2);

        g.setColor(Color.WHITE);
        g.drawString("Collect all food and reach the green exit!",
                145, 455);

        g.drawString("WASD / Arrow Keys: Move     R: Restart",
                145, 475);

        if (gameWon) {
            g.setColor(Color.GREEN);
            g.drawString("YOU WIN! ALL FOOD COLLECTED!",
                    195, 65);
        }

    }
}
