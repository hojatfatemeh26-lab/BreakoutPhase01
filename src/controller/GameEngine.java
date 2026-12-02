package controller;

import java.awt.Color;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import model.Ball;
import model.Brick;
import model.GameState;
import model.Paddle;
import storage.HighScoreStorage;
import storage.InMemoryScoreStorage;
import util.GameConstants;
import view.BreakoutCanvas;

public class GameEngine {
    private static final Color[] ROW_COLORS = {
        new Color(220, 60, 60),
        new Color(230, 130, 40),
        new Color(235, 200, 50),
        new Color(70, 190, 90),
        new Color(70, 140, 230)
    };

    private final Paddle paddle;
    private final Ball ball;
    private final BreakoutCanvas canvas;
    private final HighScoreStorage scoreStorage;
    private final List<Brick> bricks;

    private GameState gameState;
    private boolean leftPressed;
    private boolean rightPressed;
    private int lives;
    private int score;

    public GameEngine() {
        int startX = (GameConstants.CANVAS_WIDTH - GameConstants.PADDLE_WIDTH) / 2;
        this.paddle = new Paddle(startX);
        this.ball = new Ball();
        this.scoreStorage = new InMemoryScoreStorage();
        this.bricks = new ArrayList<>();

        resetGame();
        this.canvas = new BreakoutCanvas(this.paddle, this.ball, this.bricks);
        syncCanvas();

        setupControls();
        setupGameLoop();
    }

    private void initBricks() {
        bricks.clear();
        for (int r = 0; r < GameConstants.BRICK_ROWS; r++) {
            Color rowColor = ROW_COLORS[r % ROW_COLORS.length];
            for (int c = 0; c < GameConstants.BRICK_COLS; c++) {
                bricks.add(new Brick(r, c, rowColor));
            }
        }
    }

    private void resetGame() {
        int startX = (GameConstants.CANVAS_WIDTH - GameConstants.PADDLE_WIDTH) / 2;
        paddle.moveLeft();
        while (paddle.getX() < startX) {
            paddle.moveRight();
        }
        while (paddle.getX() > startX) {
            paddle.moveLeft();
        }
        lives = GameConstants.INITIAL_LIVES;
        score = 0;
        leftPressed = false;
        rightPressed = false;
        initBricks();
        ball.resetOnPaddle(paddle);
        gameState = GameState.READY;
    }

    private void setupControls() {
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
                    leftPressed = true;
                } else if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
                    rightPressed = true;
                } else if (code == KeyEvent.VK_SPACE && gameState == GameState.READY) {
                    ball.launch();
                    gameState = GameState.RUNNING;
                } else if (code == KeyEvent.VK_P) {
                    if (gameState == GameState.RUNNING) {
                        gameState = GameState.PAUSED;
                    } else if (gameState == GameState.PAUSED) {
                        gameState = GameState.RUNNING;
                    }
                } else if (code == KeyEvent.VK_R) {
                    resetGame();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
                    leftPressed = false;
                } else if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
                    rightPressed = false;
                }
            }
        });
    }

    private void setupGameLoop() {
        Timer timer = new Timer(GameConstants.TICK_MS, e -> {
            updateGame();
            syncCanvas();
            canvas.repaint();
        });
        timer.start();
    }

    private void updateGame() {
        if (gameState == GameState.PAUSED || gameState == GameState.GAME_OVER || gameState == GameState.VICTORY) {
            return;
        }

        if (leftPressed) {
            paddle.moveLeft();
        }
        if (rightPressed) {
            paddle.moveRight();
        }

        if (gameState == GameState.READY) {
            ball.resetOnPaddle(paddle);
            return;
        }

        ball.move();
        handleWallCollisions();
        handlePaddleCollision();
        handleBrickCollisions();
        handleBallOutOfBounds();
        checkVictory();
    }

    private void handleWallCollisions() {
        if (ball.getX() <= 0) {
            ball.setX(0);
            ball.reverseX();
        } else if (ball.getX() + GameConstants.BALL_DIAMETER >= GameConstants.CANVAS_WIDTH) {
            ball.setX(GameConstants.CANVAS_WIDTH - GameConstants.BALL_DIAMETER);
            ball.reverseX();
        }

        if (ball.getY() <= GameConstants.HUD_HEIGHT) {
            ball.setY(GameConstants.HUD_HEIGHT);
            ball.reverseY();
        }
    }

    private void handlePaddleCollision() {
        boolean hitPaddle = ball.getVy() > 0
                && ball.getBounds().intersects(
                        paddle.getX(), paddle.getY(), paddle.getWidth(), paddle.getHeight());
        if (hitPaddle) {
            ball.bounceOffPaddle(paddle);
        }
    }

    private void handleBrickCollisions() {
        Rectangle ballRect = ball.getBounds();
        for (Brick brick : bricks) {
            if (brick.isDestroyed()) {
                continue;
            }
            Rectangle brickRect = brick.getBounds();
            if (ballRect.intersects(brickRect)) {
                int overlapLeft = (ballRect.x + ballRect.width) - brickRect.x;
                int overlapRight = (brickRect.x + brickRect.width) - ballRect.x;
                int overlapTop = (ballRect.y + ballRect.height) - brickRect.y;
                int overlapBottom = (brickRect.y + brickRect.height) - ballRect.y;

                int minHorizontal = Math.min(overlapLeft, overlapRight);
                int minVertical = Math.min(overlapTop, overlapBottom);

                if (minHorizontal < minVertical) {
                    ball.reverseX();
                } else {
                    ball.reverseY();
                }

                score += brick.hit();
                scoreStorage.saveHighScore(score);
                break;
            }
        }
    }

    private void handleBallOutOfBounds() {
        if (ball.getY() + GameConstants.BALL_DIAMETER > GameConstants.CANVAS_HEIGHT) {
            lives--;
            if (lives <= 0) {
                lives = 0;
                scoreStorage.saveHighScore(score);
                gameState = GameState.GAME_OVER;
            } else {
                ball.resetOnPaddle(paddle);
                gameState = GameState.READY;
            }
        }
    }

    private void checkVictory() {
        for (Brick brick : bricks) {
            if (!brick.isDestroyed()) {
                return;
            }
        }
        scoreStorage.saveHighScore(score);
        gameState = GameState.VICTORY;
    }

    private void syncCanvas() {
        canvas.updateState(bricks, gameState, lives, score, scoreStorage.loadHighScore());
    }

    public void start() {
        JFrame frame = new JFrame("Breakout");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.add(canvas);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        canvas.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameEngine().start());
    }
}