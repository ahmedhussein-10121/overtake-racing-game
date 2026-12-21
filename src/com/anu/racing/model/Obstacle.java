package com.anu.racing.model;

public class Obstacle extends TrackObject {
    public Obstacle(double x, double y) {
        super(x, y, 18);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.onCollision();
        deactivateTemporarily(4.0);
    }

    @Override
    public String getType() {
        return "OBSTACLE";
    }
}
