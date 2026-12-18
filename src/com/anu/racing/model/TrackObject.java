package com.anu.racing.model;

public abstract class TrackObject {
    private final double x;
    private final double y;
    private final double radius;
    private boolean active = true;
    private double respawnTimer = 0;

    public TrackObject(double x, double y, double radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    public boolean checkCollision(Vehicle v) {
        if (!active || v.isDead() || v.isBusted()) return false;
        double dist = Math.hypot(v.getX() - x, v.getY() - y);
        return dist < (radius + 18);
    }

    public void update(double dt) {
        if (!active && respawnTimer > 0) {
            respawnTimer -= dt;
            if (respawnTimer <= 0) {
                active = true;
            }
        }
    }

    protected void deactivateTemporarily(double seconds) {
        this.active = false;
        this.respawnTimer = seconds;
    }

    public abstract void applyEffect(Vehicle v);
    public abstract String getType();

    public double getX() { return x; }
    public double getY() { return y; }
    public double getRadius() { return radius; }
    public boolean isActive() { return active; }
}
