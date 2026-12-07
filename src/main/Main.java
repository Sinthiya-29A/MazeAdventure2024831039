
package main;

import game.GamePanel;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Maze Adventure");
            CardLayout cardLayout = new CardLayout();
            JPanel screens = new JPanel(cardLayout);

            GamePanel gamePanel =
                    new GamePanel(
                            () -> cardLayout.show(screens, "gameOver"),
                            () -> cardLayout.show(screens, "game")
                    );
            JPanel gameOverPanel = new JPanel();
            gameOverPanel.setLayout(new BoxLayout(gameOverPanel, BoxLayout.Y_AXIS));
            gameOverPanel.setBackground(new Color(12, 12, 24));
            gameOverPanel.setPreferredSize(new Dimension(600, 500));

            JLabel gameOverLabel = new JLabel("GAME OVER");
            gameOverLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            gameOverLabel.setForeground(new Color(230, 40, 70));
            gameOverLabel.setFont(new Font("Arial", Font.BOLD, 48));

            JButton replayButton = new JButton("Replay");
            replayButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            replayButton.setFont(new Font("Arial", Font.BOLD, 20));
            replayButton.addActionListener(e -> {
                gamePanel.restartGame();
                gamePanel.requestFocusInWindow();
            });

            gameOverPanel.add(Box.createVerticalGlue());
            gameOverPanel.add(gameOverLabel);
            gameOverPanel.add(Box.createVerticalStrut(30));
            gameOverPanel.add(replayButton);
            gameOverPanel.add(Box.createVerticalGlue());

            screens.add(gamePanel, "game");
            screens.add(gameOverPanel, "gameOver");

            frame.add(screens);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);
            frame.setVisible(true);
            gamePanel.requestFocusInWindow();

        });
    }
}
