
package main;

import game.GameEngine;

public class Main {

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("       MAZE ADVENTURE");
        System.out.println("================================");

        GameEngine game = new GameEngine();

        game.startGame();

        System.out.println("Game running: " + game.isRunning());
    }
}
