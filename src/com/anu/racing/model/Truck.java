package com.anu.racing.model;

public class Truck extends Vehicle {
    public Truck() {
        super("Titan Armored Truck", "#DC143C", "#FFD700", 350, 210, 135);
    }

    @Override
    public void onCollision() {
        setSpeed(getSpeed() * 0.82);
    }

    @Override
    public void onZombieImpact() {
        setSpeed(getSpeed() * 0.98);
        damageHealth(1.0);
    }

    @Override
    public String getVehicleCategory() {
        return "TRUCK";
    }

    @Override
    public String getSpecialDescription() {
        return "Heavy ramming rig: shrugs off barriers and zombie hordes.";
    }
}
