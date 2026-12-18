package com.anu.racing.model;

public class Boost extends TrackObject {
    public Boost(double x, double y) {
        super(x, y, 22);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.triggerBoost(2.0);
        deactivateTemporarily(3.0);
    }

    @Override
    public String getType() {
        return "BOOST";
    }
}
