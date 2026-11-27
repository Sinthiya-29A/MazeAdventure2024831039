
package entities;

public abstract class Character {

    // Encapsulation: private attributes
    private int health;
    private int x;
    private int y;

    // Constructor
    public Character(int health, int x, int y) {
        this.health = health;
        this.x = x;
        this.y = y;
    }

    // Getter methods
    public int getHealth() {
        return health;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    // Setter method
    public void setHealth(int health) {
        this.health = health;
    }

    // Movement method
    public void move(int newX, int newY) {
        this.x = newX;
        this.y = newY;
    }

    // Abstract method
    public abstract void attack();
}
