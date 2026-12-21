package com.anu.racing.model;

public class Bike extends Vehicle {
    public Bike() {
        super("Viper Superbike", "#32CD32", "#111111", 430, 360, 240);
    }

    @Override
    public void onCollision() {
        setSpeed(getSpeed() * 0.25);
    }

    @Override
    public void onZombieImpact() {
        setSpeed(getSpeed() * 0.88);
        damageHealth(3.5);
    }

    @Override
    public String getVehicleCategory() {
        return "BIKE";
    }

    @Override
    public String getSpecialDescription() {
        return "Agile cornering & rapid launch, but loses speed on hits.";
    }
}
