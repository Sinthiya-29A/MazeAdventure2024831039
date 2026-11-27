
package game;

import java.util.Random;
import java.util.Stack;

public class Maze {

    // Maze cell values
    public static final int WALL = 0;
    public static final int PATH = 1;

    private int rows;
    private int cols;
    private int[][] maze;

    private boolean[][] visited;
    private Random random;
    private Stack<int[]> path;

    public Maze(int rows, int cols) {

        if (rows < 3 || cols < 3 ||
            rows % 2 == 0 || cols % 2 == 0) {
            throw new IllegalArgumentException(
                "Maze dimensions must be odd numbers greater than 2."
            );
        }

        this.rows = rows;
        this.cols = cols;

        maze = new int[rows][cols];
        visited = new boolean[rows][cols];

        random = new Random();
        path = new Stack<>();
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int[][] getMaze() {
        return maze;
    }

    private void initializeMaze() {

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {

                maze[row][col] = WALL;
                visited[row][col] = false;

            }
        }
    }

    public void generateMaze() {
        initializeMaze();
    }
}
