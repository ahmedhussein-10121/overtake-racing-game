package com.anu.racing.model;

public class Checkpoint {
    private final int index;
    private final double x;
    private final double y;
    private final double width;
    private final double height;

    public Checkpoint(int index, double x, double y, double width, double height) {
        this.index = index;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean contains(double vx, double vy) {
        return vx >= x && vx <= x + width && vy >= y && vy <= y + height;
    }

    public int getIndex() { return index; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public double getCenterX() { return x + width / 2.0; }
    public double getCenterY() { return y + height / 2.0; }
}
