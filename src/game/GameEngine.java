package game;

public class GameEngine {

    private boolean running;

    public GameEngine() {
        running = false;
    }

    public boolean isRunning() {
        return running;
    }

    public void startGame() {
        running = true;
        System.out.println("Game started!");
    }

    public void stopGame() {
        running = false;
        System.out.println("Game stopped!");
    }
}