package com.anu.racing.model;

public class RepairPickup extends TrackObject {
    public RepairPickup(double x, double y) {
        super(x, y, 22);
    }

    @Override
    public void applyEffect(Vehicle v) {
        if (v.getHealth() < 100.0) {
            v.healHealth(35.0);
            deactivateTemporarily(6.0);
        }
    }

    @Override
    public String getType() {
        return "REPAIR";
    }
}
