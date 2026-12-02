package model;

import java.awt.Color;
import java.awt.Graphics;
import util.GameConstants;

public class Paddle {
    private int x;
    private final int y;
    private final int width;
    private final int height;
    private final int speed;
    private final Color color;

    public Paddle(int x) {
        this.width = GameConstants.PADDLE_WIDTH;
        this.height = GameConstants.PADDLE_HEIGHT;
        this.y = GameConstants.PADDLE_Y;
        this.speed = GameConstants.PADDLE_SPEED;
        this.x = clampX(x);
        this.color = Color.WHITE;
    }

    private int clampX(int targetX) {
        int maxX = GameConstants.CANVAS_WIDTH - width;
        return Math.max(0, Math.min(maxX, targetX));
    }

    public void moveLeft() {
        x = clampX(x - speed);
    }

    public void moveRight() {
        x = clampX(x + speed);
    }

    public void draw(Graphics g) {
        g.setColor(color);
        g.fillRect(x, y, width, height);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}