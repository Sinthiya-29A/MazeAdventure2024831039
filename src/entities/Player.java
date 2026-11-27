
package entities;

public class Player extends Character {

    private String name;
    private int score;

    // Constructor
    public Player(String name, int health, int x, int y) {
        super(health, x, y);
        this.name = name;
        this.score = 0;
    }

    // Getter methods
    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    // Increase player score
    public void addScore(int points) {
        score += points;
    }

    // Implementing abstract method
    @Override
    public void attack() {
        System.out.println(name + " attacks!");
    }
}