package com.anu.racing.model;

public class OilSpill extends TrackObject {
    private static final double HIGH_SPEED_THRESHOLD = 110.0;
    private static final double LOW_SPEED_THRESHOLD = 10.0;

    public OilSpill(double x, double y) {
        super(x, y, 24);
    }

    @Override
    public void applyEffect(Vehicle v) {
        double absSpeed = Math.abs(v.getSpeed());

        // 1. Parked / standing still: do nothing
        if (absSpeed < LOW_SPEED_THRESHOLD) {
            return;
        }

        // 2. High speed: spin out while gliding forward along momentum vector
        if (absSpeed >= HIGH_SPEED_THRESHOLD) {
            if (v.getSpinOutTimer() <= 0 && v.getSpinOutCooldown() <= 0) {
                v.triggerSpinOut(0.75);
                deactivateTemporarily(2.5);
            }
            return;
        }

        // 3. Slow moving: gentle steering wobble without killing speed so the car always drives off cleanly
        if (v.getSpinOutCooldown() <= 0) {
            v.setAngle(v.getAngle() + (Math.random() - 0.5) * 6.0);
        }
    }

    @Override
    public String getType() {
        return "OIL";
    }
}
