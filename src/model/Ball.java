package model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import util.GameConstants;

public class Ball {
    private double x;
    private double y;
    private double vx;
    private double vy;
    private final int radius;
    private final Color color;

    public Ball() {
        this.radius = GameConstants.BALL_RADIUS;
        this.color = Color.CYAN;
        this.vx = 0;
        this.vy = 0;
    }

    public void resetOnPaddle(Paddle paddle) {
        this.x = paddle.getX() + (paddle.getWidth() / 2.0) - radius;
        this.y = paddle.getY() - (2 * radius);
        this.vx = 0;
        this.vy = 0;
    }

    public void launch() {
        this.vx = 0;
        this.vy = -GameConstants.BALL_SPEED;
    }

    public void move() {
        this.x += vx;
        this.y += vy;
    }

    public void reverseX() {
        this.vx = -this.vx;
    }

    public void reverseY() {
        this.vy = -this.vy;
    }

    public void bounceOffPaddle(Paddle paddle) {
        double paddleCenter = paddle.getX() + paddle.getWidth() / 2.0;
        double ballCenter = this.x + radius;
        double deltaX = ballCenter - paddleCenter;
        double halfWidth = paddle.getWidth() / 2.0;

        double offset = deltaX / halfWidth;
        offset = Math.max(-1.0, Math.min(1.0, offset));

        double angle = offset * Math.toRadians(GameConstants.MAX_BOUNCE_ANGLE_DEG);
        double speed = Math.hypot(vx, vy);
        if (speed == 0) {
            speed = GameConstants.BALL_SPEED;
        }

        this.vx = speed * Math.sin(angle);
        this.vy = -Math.abs(speed * Math.cos(angle));
        this.y = paddle.getY() - (2 * radius);
    }

    public Rectangle getBounds() {
        return new Rectangle((int) Math.round(x), (int) Math.round(y), 2 * radius, 2 * radius);
    }

    public void draw(Graphics g) {
        g.setColor(color);
        g.fillOval((int) Math.round(x), (int) Math.round(y), 2 * radius, 2 * radius);
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getVx() {
        return vx;
    }

    public void setVx(double vx) {
        this.vx = vx;
    }

    public double getVy() {
        return vy;
    }

    public void setVy(double vy) {
        this.vy = vy;
    }

    public int getRadius() {
        return radius;
    }
}