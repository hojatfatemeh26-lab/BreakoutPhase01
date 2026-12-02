package model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import util.GameConstants;

public class Brick {
    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private boolean destroyed;
    private final Color color;

    public Brick(int row, int col, Color color) {
        this.width = GameConstants.BRICK_WIDTH;
        this.height = GameConstants.BRICK_HEIGHT;
        int totalRowWidth = GameConstants.BRICK_COLS * this.width
                + (GameConstants.BRICK_COLS - 1) * GameConstants.BRICK_GAP;
        int startX = (GameConstants.CANVAS_WIDTH - totalRowWidth) / 2;
        this.x = startX + col * (this.width + GameConstants.BRICK_GAP);
        this.y = GameConstants.BRICK_TOP_MARGIN + row * (this.height + GameConstants.BRICK_GAP);
        this.destroyed = false;
        this.color = color;
    }

    public int hit() {
        if (destroyed) {
            return 0;
        }
        destroyed = true;
        return GameConstants.BRICK_POINTS;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public void draw(Graphics g) {
        if (destroyed) {
            return;
        }
        g.setColor(color);
        g.fillRect(x, y, width, height);
        g.setColor(Color.BLACK);
        g.drawRect(x, y, width, height);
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