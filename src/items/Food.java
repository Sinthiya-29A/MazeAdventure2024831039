
package items;

public class Food {

    private int x;
    private int y;
    private boolean collected;

    public Food(int x, int y) {
        this.x = x;
        this.y = y;
        this.collected = false;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isCollected() {
        return collected;
    }

    public void collect() {
        collected = true;
    }
}
