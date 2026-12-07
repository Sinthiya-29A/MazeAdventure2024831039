
package game;

import entities.Player;
import entities.Enemy;
import items.Food;
import utils.MusicPlayer;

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

    private static final int CELL_SIZE = 20;
    private static final int ROWS = 19;
    private static final int COLS = 19;

    private static final Color PLAYER_COLOR = Color.YELLOW;
    private static final Color ENEMY_COLOR = Color.RED;
    private static final Color WALL_COLOR = new Color(30, 80, 200);
    private static final Color FOOD_COLOR = Color.WHITE;

    private final Runnable onGameOver;
    private final Runnable onRestart;

    private Maze maze;
    private Player player;
    private Enemy enemy;

    private Food[][] foods;

    private int remainingFood;

    private boolean gameWon;
    private boolean gameOver;

    private final int enemyStartX = COLS - 2;
    private final int enemyStartY = 1;

    private Timer enemyTimer;

    private MusicPlayer musicPlayer;

    public GamePanel() {
        this(() -> { }, () -> { });
    }

    public GamePanel(Runnable onGameOver, Runnable onRestart) {

        this.onGameOver = Objects.requireNonNull(onGameOver, "onGameOver");
        this.onRestart = Objects.requireNonNull(onRestart, "onRestart");

        setPreferredSize(new Dimension(600, 500));
        setBackground(Color.BLACK);
        setFocusable(true);

        musicPlayer = new MusicPlayer();

        initializeGame();
        setupControls();

        musicPlayer.playBackgroundMusic();

        enemyTimer = new Timer(650, e -> moveEnemy());
        enemyTimer.start();
    }

    // Initialize the game
    private void initializeGame() {

        maze = new Maze(ROWS, COLS);
        maze.generateMaze();

        player = new Player("Pacman", 100, 1, 1);

        enemy = new Enemy(
                "Ghost",
                50,
                20,
                enemyStartX,
                enemyStartY
        );

        foods = new Food[ROWS][COLS];

        remainingFood = 0;

        gameWon = false;
        gameOver = false;

        // Place food on every available path
        for (int y = 0; y < ROWS; y++) {

            for (int x = 0; x < COLS; x++) {

                if (maze.getMaze()[y][x] == Maze.PATH) {

                    boolean isPlayerStart = (x == 1 && y == 1);

                    boolean isExit =
                            (x == COLS - 2 && y == ROWS - 2);

                    boolean isEnemyStart =
                            (x == enemyStartX && y == enemyStartY);

                    if (!isPlayerStart && !isExit && !isEnemyStart) {

                        foods[y][x] = new Food(x, y);

                        remainingFood++;
                    }
                }
            }
        }
    }

    // Set keyboard controls
    private void setupControls() {

        String[] keys = {
                "UP", "DOWN", "LEFT", "RIGHT",
                "W", "S", "A", "D"
        };

        int[][] directions = {
                {0, -1},
                {0, 1},
                {-1, 0},
                {1, 0},
                {0, -1},
                {0, 1},
                {-1, 0},
                {1, 0}
        };

        for (int i = 0; i < keys.length; i++) {

            final int dx = directions[i][0];
            final int dy = directions[i][1];

            String actionName = "move_" + keys[i];

            getInputMap(WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(keys[i]), actionName);

            getActionMap().put(actionName, new AbstractAction() {

                @Override
                public void actionPerformed(ActionEvent e) {
                    movePlayer(dx, dy);
                }
            });
        }

        // Restart using R
        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("R"), "restart");

        getActionMap().put("restart", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {
                restartGame();
            }
        });
    }

    // Move the player
    private void movePlayer(int dx, int dy) {

        if (gameOver || gameWon) {
            return;
        }

        int newX = player.getX() + dx;
        int newY = player.getY() + dy;

        // Check maze boundaries
        if (newX < 0 || newX >= COLS ||
                newY < 0 || newY >= ROWS) {
            return;
        }

        // Check whether the destination is a path
        if (maze.getMaze()[newY][newX] == Maze.PATH) {

            player.move(newX, newY);

            collectFood();

            checkCollision();

            // Check victory
            if (!gameOver &&
                    remainingFood == 0 &&
                    player.getX() == COLS - 2 &&
                    player.getY() == ROWS - 2) {

                gameWon = true;

                enemyTimer.stop();

                musicPlayer.stopMusic();

                musicPlayer.playEffect("victory.wav");
            }
        }

        repaint();
    }

    // Collect food
    private void collectFood() {

        int x = player.getX();
        int y = player.getY();

        Food food = foods[y][x];

        if (food != null && !food.isCollected()) {

            food.collect();

            player.addScore(10);

            remainingFood--;

            musicPlayer.playEffect("eat.wav");
        }
    }

    // Move enemy using BFS shortest-path algorithm
    private void moveEnemy() {

        if (gameOver || gameWon) {
            return;
        }

        int startX = enemy.getX();
        int startY = enemy.getY();

        int targetX = player.getX();
        int targetY = player.getY();

        boolean[][] visited = new boolean[ROWS][COLS];

        int[][] firstStepX = new int[ROWS][COLS];
        int[][] firstStepY = new int[ROWS][COLS];

        for (int y = 0; y < ROWS; y++) {
            Arrays.fill(firstStepX[y], -1);
            Arrays.fill(firstStepY[y], -1);
        }

        ArrayDeque<int[]> queue = new ArrayDeque<>();

        queue.add(new int[]{startX, startY});

        visited[startY][startX] = true;

        int[] dx = {0, 0, -1, 1};
        int[] dy = {-1, 1, 0, 0};

        while (!queue.isEmpty()) {

            int[] current = queue.poll();

            int x = current[0];
            int y = current[1];

            // Target found
            if (x == targetX && y == targetY) {

                if (firstStepX[y][x] != -1) {

                    enemy.move(
                            firstStepX[y][x],
                            firstStepY[y][x]
                    );
                }

                checkCollision();

                repaint();

                return;
            }

            // Explore four directions
            for (int i = 0; i < 4; i++) {

                int nextX = x + dx[i];
                int nextY = y + dy[i];

                if (nextX < 0 || nextX >= COLS ||
                        nextY < 0 || nextY >= ROWS) {
                    continue;
                }

                if (visited[nextY][nextX]) {
                    continue;
                }

                if (maze.getMaze()[nextY][nextX] != Maze.PATH) {
                    continue;
                }

                visited[nextY][nextX] = true;

                // Store the first step from the enemy's position
                if (x == startX && y == startY) {

                    firstStepX[nextY][nextX] = nextX;
                    firstStepY[nextY][nextX] = nextY;

                } else {

                    firstStepX[nextY][nextX] = firstStepX[y][x];
                    firstStepY[nextY][nextX] = firstStepY[y][x];
                }

                queue.add(new int[]{nextX, nextY});
            }
        }
    }

    // Check collision between player and enemy
    private void checkCollision() {

        if (player.getX() == enemy.getX() &&
                player.getY() == enemy.getY()) {

            player.setHealth(
                    player.getHealth() - enemy.getDamage()
            );

            musicPlayer.playEffect("collision.wav");

            // Reset enemy position
            enemy.move(enemyStartX, enemyStartY);

            // Check game over
            if (player.getHealth() <= 0) {

                gameOver = true;

                enemyTimer.stop();

                musicPlayer.stopMusic();

                musicPlayer.playEffect("gameover.wav");

                onGameOver.run();
            }
        }
    }

    // Restart the game
    public void restartGame() {

        enemyTimer.stop();

        musicPlayer.stopMusic();

        initializeGame();

        musicPlayer.playBackgroundMusic();

        enemyTimer.start();

        repaint();

        onRestart.run();
    }

    // Draw the game
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        // Draw title
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));

        g.drawString("MAZE ADVENTURE", 210, 25);

        // Draw score and health
        g.setFont(new Font("Arial", Font.PLAIN, 14));

        g.drawString("Score: " + player.getScore(), 30, 55);

        g.drawString("Health: " + player.getHealth(), 150, 55);

        g.drawString("Food left: " + remainingFood, 300, 55);

        int startX = (getWidth() - COLS * CELL_SIZE) / 2;
        int startY = 75;

        // Draw maze
        for (int y = 0; y < ROWS; y++) {

            for (int x = 0; x < COLS; x++) {

                int px = startX + x * CELL_SIZE;
                int py = startY + y * CELL_SIZE;

                if (maze.getMaze()[y][x] == Maze.WALL) {

                    g.setColor(WALL_COLOR);

                    g.fillRect(
                            px,
                            py,
                            CELL_SIZE,
                            CELL_SIZE
                    );

                } else {

                    g.setColor(Color.BLACK);

                    g.fillRect(
                            px,
                            py,
                            CELL_SIZE,
                            CELL_SIZE
                    );

                    // Draw food
                    Food food = foods[y][x];

                    if (food != null && !food.isCollected()) {

                        g.setColor(FOOD_COLOR);

                        g.fillOval(
                                px + 8,
                                py + 8,
                                5,
                                5
                        );
                    }
                }
            }
        }

        // Draw exit
        int exitX = startX + (COLS - 2) * CELL_SIZE;
        int exitY = startY + (ROWS - 2) * CELL_SIZE;

        g.setColor(new Color(30, 150, 70));

        g.drawRect(
                exitX + 2,
                exitY + 2,
                CELL_SIZE - 4,
                CELL_SIZE - 4
        );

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

        g.fillOval(
                ex + 2,
                ey + 2,
                CELL_SIZE - 4,
                CELL_SIZE - 4
        );

        // Ghost eyes
        g.setColor(Color.WHITE);

        g.fillOval(ex + 6, ey + 6, 5, 5);
        g.fillOval(ex + 12, ey + 6, 5, 5);

        g.setColor(Color.BLACK);

        g.fillOval(ex + 8, ey + 8, 2, 2);
        g.fillOval(ex + 14, ey + 8, 2, 2);

        // Instructions
        g.setColor(Color.WHITE);

        g.drawString(
                "Collect all food and reach the green exit!",
                145,
                455
        );

        g.drawString(
                "WASD / Arrow Keys: Move     R: Restart",
                145,
                475
        );

        // Victory message
        if (gameWon) {

            g.setColor(Color.GREEN);

            g.drawString(
                    "YOU WIN! ALL FOOD COLLECTED!",
                    195,
                    65
            );
        }

        // Game over message
        if (gameOver) {

            g.setColor(Color.RED);

            g.drawString(
                    "GAME OVER! Press R to retry.",
                    195,
                    65
            );
        }
    }
}
