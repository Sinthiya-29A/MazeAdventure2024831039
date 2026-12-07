
package entities;

import interfaces.Movable;

public abstract class Character implements Movable {

    // Encapsulation
    private int health;
    private int x;
    private int y;

    // Constructor
    public Character(int health, int x, int y) {
        this.health = health;
        this.x = x;
        this.y = y;
    }

    // Getters
    public int getHealth() {
        return health;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    // Setter
    public void setHealth(int health) {
        this.health = Math.max(0, health);
    }

    // Implementing Movable interface
    @Override
    public void move(int newX, int newY) {
        this.x = newX;
        this.y = newY;
    }

    // Abstraction
    public abstract void attack();
}
