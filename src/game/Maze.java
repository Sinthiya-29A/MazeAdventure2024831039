
package game;

import java.util.ArrayList;
import java.util.Random;
import java.util.Stack;

public class Maze {

    public static final int WALL = 0;
    public static final int PATH = 1;

    private static final int[][] DIRECTIONS = {
        {-2, 0},
        {2, 0},
        {0, -2},
        {0, 2}
    };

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

    public void generateMaze() {

        initializeMaze();

        path.clear();

        int startRow = 1;
        int startCol = 1;

        visited[startRow][startCol] = true;
        maze[startRow][startCol] = PATH;

        path.push(new int[]{startRow, startCol});

        while (!path.isEmpty()) {

            int[] current = path.peek();

            int row = current[0];
            int col = current[1];

            ArrayList<int[]> neighbors =
                getUnvisitedNeighbors(row, col);

            if (!neighbors.isEmpty()) {

                int index = random.nextInt(neighbors.size());

                int[] next = neighbors.get(index);

                int nextRow = next[0];
                int nextCol = next[1];

                int wallRow = (row + nextRow) / 2;
                int wallCol = (col + nextCol) / 2;

                maze[wallRow][wallCol] = PATH;
                maze[nextRow][nextCol] = PATH;

                visited[nextRow][nextCol] = true;

                path.push(next);

            } else {

                path.pop();

            }
        }

        // Start and exit
        maze[1][1] = PATH;
        maze[rows - 2][cols - 2] = PATH;
    }

    private void initializeMaze() {

        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                maze[row][col] = WALL;
                visited[row][col] = false;

            }
        }
    }

    private ArrayList<int[]> getUnvisitedNeighbors(
            int row, int col) {

        ArrayList<int[]> neighbors = new ArrayList<>();

        for (int[] direction : DIRECTIONS) {

            int newRow = row + direction[0];
            int newCol = col + direction[1];

            if (newRow > 0 && newRow < rows - 1 &&
                newCol > 0 && newCol < cols - 1 &&
                !visited[newRow][newCol]) {

                neighbors.add(new int[]{newRow, newCol});

            }
        }

        return neighbors;
    }
}
