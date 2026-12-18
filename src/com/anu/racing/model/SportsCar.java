package com.anu.racing.model;

public class SportsCar extends Vehicle {
    public SportsCar() {
        super("Apex GT Sports", "#1E90FF", "#FFFFFF", 470, 320, 180);
    }

    @Override
    public void onCollision() {
        setSpeed(getSpeed() * 0.35);
        triggerSpinOut(0.45);
    }

    @Override
    public void onZombieImpact() {
        setSpeed(getSpeed() * 0.93);
        damageHealth(2.2);
    }

    @Override
    public String getVehicleCategory() {
        return "SPORTS";
    }

    @Override
    public String getSpecialDescription() {
        return "Twin-stripe supercar: highest top speed, spins on hard impact.";
    }
}
