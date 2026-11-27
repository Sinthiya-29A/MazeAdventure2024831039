package entities;

public class Enemy extends Character {

    private String enemyType;
    private int damage;

    // Constructor
    public Enemy(String enemyType, int health,
                 int damage, int x, int y) {

        super(health, x, y);

        this.enemyType = enemyType;
        this.damage = damage;
    }

    // Getter methods
    public String getEnemyType() {
        return enemyType;
    }

    public int getDamage() {
        return damage;
    }

    // Implementing abstract method
    @Override
    public void attack() {
        System.out.println(enemyType + " attacks!");
    }
}