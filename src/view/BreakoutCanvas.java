package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.util.List;
import javax.swing.JPanel;
import model.Ball;
import model.Brick;
import model.GameState;
import model.Paddle;
import util.GameConstants;

public class BreakoutCanvas extends JPanel {
    private final Paddle paddle;
    private final Ball ball;
    private List<Brick> bricks;
    private GameState gameState;
    private int lives;
    private int score;
    private int highScore;

    public BreakoutCanvas(Paddle paddle, Ball ball, List<Brick> bricks) {
        this.paddle = paddle;
        this.ball = ball;
        this.bricks = bricks;
        this.gameState = GameState.READY;
        this.lives = GameConstants.INITIAL_LIVES;
        this.score = 0;
        this.highScore = 0;

        setPreferredSize(new Dimension(GameConstants.CANVAS_WIDTH, GameConstants.CANVAS_HEIGHT));
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
        setFocusable(true);
    }

    public void updateState(List<Brick> bricks, GameState gameState, int lives, int score, int highScore) {
        this.bricks = bricks;
        this.gameState = gameState;
        this.lives = lives;
        this.score = score;
        this.highScore = highScore;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // نوار وضعیت بالای صفحه
        g.setColor(new Color(30, 30, 30));
        g.fillRect(0, 0, GameConstants.CANVAS_WIDTH, GameConstants.HUD_HEIGHT);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString("Lives: " + lives, 20, 23);
        g.drawString("Score: " + score, 340, 23);
        g.drawString("High Score: " + highScore, 630, 23);

        // رسم آجرها
        if (bricks != null) {
            for (Brick brick : bricks) {
                brick.draw(g);
            }
        }

        // رسم سکو و توپ
        if (paddle != null) {
            paddle.draw(g);
        }
        if (ball != null) {
            ball.draw(g);
        }

        // پیام وضعیت وسط بوم
        String message = getCenterMessage();
        if (message != null) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("SansSerif", Font.BOLD, 22));
            FontMetrics fm = g.getFontMetrics();
            int textX = (GameConstants.CANVAS_WIDTH - fm.stringWidth(message)) / 2;
            int textY = GameConstants.CANVAS_HEIGHT / 2 + 30;
            g.drawString(message, textX, textY);
        }
    }

    private String getCenterMessage() {
        if (gameState == GameState.READY) {
            return "Press SPACE to Launch";
        } else if (gameState == GameState.PAUSED) {
            return "PAUSED (Press P to Resume)";
        } else if (gameState == GameState.GAME_OVER) {
            return "GAME OVER - Score: " + score + " (Press R to Restart)";
        } else if (gameState == GameState.VICTORY) {
            return "VICTORY! Score: " + score + " (Press R to Restart)";
        }
        return null;
    }
}