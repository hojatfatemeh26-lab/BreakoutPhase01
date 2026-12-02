package util;

public final class GameConstants {
    private GameConstants() {}

    public static final int CANVAS_WIDTH = 800;
    public static final int CANVAS_HEIGHT = 600;
    public static final int HUD_HEIGHT = 35;
    public static final int FPS = 60;
    public static final int TICK_MS = 1000 / FPS;

    public static final int PADDLE_WIDTH = 100;
    public static final int PADDLE_HEIGHT = 15;
    public static final int PADDLE_Y = 545;
    public static final int PADDLE_SPEED = 8;

    public static final int BALL_DIAMETER = 16;
    public static final int BALL_RADIUS = BALL_DIAMETER / 2;
    public static final double BALL_SPEED = 6.0;
    public static final double MAX_BOUNCE_ANGLE_DEG = 60.0;

    public static final int BRICK_ROWS = 5;
    public static final int BRICK_COLS = 8;
    public static final int BRICK_WIDTH = 85;
    public static final int BRICK_HEIGHT = 25;
    public static final int BRICK_GAP = 6;
    public static final int BRICK_TOP_MARGIN = 60;
    public static final int BRICK_POINTS = 100;

    public static final int INITIAL_LIVES = 3;
}
