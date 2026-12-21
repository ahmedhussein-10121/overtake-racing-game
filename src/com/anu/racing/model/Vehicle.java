package com.anu.racing.model;

public abstract class Vehicle {
    private final String name;
    private final String primaryColor;
    private final String accentColor;
    private final double maxSpeed;
    private final double acceleration;
    private final double handling;

    private double x;
    private double y;
    private double angle;
    private double speed;

    private int currentLap;
    private int currentCheckpointIndex;
    private double boostTimer;
    private double spinOutTimer;
    private double spinOutCooldown;
    private double spinOutVx;
    private double spinOutVy;
    private double bustProgress;
    private boolean busted;
    private int zombieKills;
    private double health;
    private double zombieInvulnTimer;
    private double vehicleBumpCooldown;

    public Vehicle(String name, String primaryColor, String accentColor,
                   double maxSpeed, double acceleration, double handling) {
        this.name = name;
        this.primaryColor = primaryColor;
        this.accentColor = accentColor;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
        resetState(0, 0, 0);
    }

    public void resetState(double startX, double startY, double startAngle) {
        this.x = startX;
        this.y = startY;
        this.angle = startAngle;
        this.speed = 0;
        this.currentLap = 1;
        this.currentCheckpointIndex = 0;
        this.boostTimer = 0;
        this.spinOutTimer = 0;
        this.spinOutCooldown = 0;
        this.spinOutVx = 0;
        this.spinOutVy = 0;
        this.bustProgress = 0;
        this.busted = false;
        this.zombieKills = 0;
        this.health = 100.0;
        this.zombieInvulnTimer = 0;
        this.vehicleBumpCooldown = 0;
    }

    public void update(double dt, boolean accelerate, boolean brake, boolean steerLeft, boolean steerRight, Track track) {
        if (vehicleBumpCooldown > 0) {
            vehicleBumpCooldown = Math.max(0, vehicleBumpCooldown - dt);
        }
        if (spinOutCooldown > 0) {
            spinOutCooldown = Math.max(0, spinOutCooldown - dt);
        }

        if (busted || health <= 0) {
            speed *= 0.90;
            move(dt, track);
            return;
        }

        if (boostTimer > 0) {
            boostTimer = Math.max(0, boostTimer - dt);
        }
        if (spinOutTimer > 0) {
            spinOutTimer = Math.max(0, spinOutTimer - dt);
        }
        if (zombieInvulnTimer > 0) {
            zombieInvulnTimer = Math.max(0, zombieInvulnTimer - dt);
        }

        double effectiveMaxSpeed = boostTimer > 0 ? maxSpeed * 1.45 : maxSpeed;

        if (!track.isOnRoad(x, y)) {
            effectiveMaxSpeed *= 0.58;
        }

        if (spinOutTimer > 0) {
            // Spin visually while sliding along the momentum vector so the car never gets stuck turning in place
            angle += 240 * dt;
            double slideX = x + spinOutVx * dt;
            double slideY = y + spinOutVy * dt;
            if (!track.hitsWall(slideX, slideY, 17)) {
                x = Math.max(28, Math.min(track.getWorldWidth() - 28, slideX));
                y = Math.max(28, Math.min(track.getWorldHeight() - 28, slideY));
            }
            spinOutVx *= Math.pow(0.55, dt);
            spinOutVy *= Math.pow(0.55, dt);
            speed = Math.hypot(spinOutVx, spinOutVy);
            return;
        }

        if (accelerate) {
            speed += acceleration * dt;
        } else if (brake) {
            speed -= acceleration * 1.25 * dt;
        } else {
            speed *= Math.pow(0.25, dt);
            if (Math.abs(speed) < 5) {
                speed = 0;
            }
        }

        if (speed > effectiveMaxSpeed) {
            speed = Math.max(effectiveMaxSpeed, speed - acceleration * 1.5 * dt);
        } else if (speed < -maxSpeed * 0.45) {
            speed = -maxSpeed * 0.45;
        }

        if (Math.abs(speed) > 12) {
            double reverseFactor = speed >= 0 ? 1.0 : -1.0;
            if (steerLeft) {
                angle -= handling * dt * reverseFactor;
            }
            if (steerRight) {
                angle += handling * dt * reverseFactor;
            }
        }

        move(dt, track);
    }

    private void move(double dt, Track track) {
        double rad = Math.toRadians(angle);
        double nextX = x + speed * Math.cos(rad) * dt;
        double nextY = y + speed * Math.sin(rad) * dt;

        double margin = 28;
        if (nextX < margin) {
            nextX = margin;
            speed *= -0.3;
        }
        if (nextX > track.getWorldWidth() - margin) {
            nextX = track.getWorldWidth() - margin;
            speed *= -0.3;
        }
        if (nextY < margin) {
            nextY = margin;
            speed *= -0.3;
        }
        if (nextY > track.getWorldHeight() - margin) {
            nextY = track.getWorldHeight() - margin;
            speed *= -0.3;
        }

        if (!track.hitsWall(nextX, nextY, 17)) {
            x = nextX;
            y = nextY;
        } else if (!track.hitsWall(nextX, y, 17)) {
            x = nextX;
            speed *= 0.75;
        } else if (!track.hitsWall(x, nextY, 17)) {
            y = nextY;
            speed *= 0.75;
        } else {
            speed *= -0.35;
        }
    }

    public void pushFromCollision(double pushX, double pushY, double speedMultiplier, Track track) {
        double targetX = Math.max(28, Math.min(track.getWorldWidth() - 28, x + pushX));
        double targetY = Math.max(28, Math.min(track.getWorldHeight() - 28, y + pushY));
        if (!track.hitsWall(targetX, targetY, 17)) {
            x = targetX;
            y = targetY;
        }
        speed *= speedMultiplier;
    }

    public double getCollisionRadius() {
        String cat = getVehicleCategory();
        if ("TRUCK".equals(cat)) return 21.0;
        if ("BIKE".equals(cat)) return 14.0;
        return 18.0;
    }

    public double getMass() {
        String cat = getVehicleCategory();
        if ("TRUCK".equals(cat)) return 2.2;
        if ("BIKE".equals(cat)) return 0.75;
        return 1.25;
    }

    public static void resolvePlayerCollision(Vehicle v1, Vehicle v2, Track track) {
        double dx = v2.getX() - v1.getX();
        double dy = v2.getY() - v1.getY();
        double dist = Math.hypot(dx, dy);
        double minDist = v1.getCollisionRadius() + v2.getCollisionRadius();

        if (dist < minDist) {
            double nx;
            double ny;
            if (dist > 0.001) {
                nx = dx / dist;
                ny = dy / dist;
            } else {
                nx = Math.cos(Math.toRadians(v1.getAngle()));
                ny = Math.sin(Math.toRadians(v1.getAngle()));
            }

            double overlap = minDist - dist;
            double m1 = v1.getMass();
            double m2 = v2.getMass();
            double totalMass = m1 + m2;

            double ratio1 = m2 / totalMass;
            double ratio2 = m1 / totalMass;

            double v1x = v1.getSpeed() * Math.cos(Math.toRadians(v1.getAngle()));
            double v1y = v1.getSpeed() * Math.sin(Math.toRadians(v1.getAngle()));
            double v2x = v2.getSpeed() * Math.cos(Math.toRadians(v2.getAngle()));
            double v2y = v2.getSpeed() * Math.sin(Math.toRadians(v2.getAngle()));

            double relVx = v2x - v1x;
            double relVy = v2y - v1y;
            double closingSpeed = -(relVx * nx + relVy * ny);

            double bounceImpulse = Math.max(0, closingSpeed) * 0.28;
            double pushMag1 = overlap * ratio1 + bounceImpulse * ratio1 * 0.045;
            double pushMag2 = overlap * ratio2 + bounceImpulse * ratio2 * 0.045;

            double keep1 = 1.0 - Math.min(0.24, (closingSpeed > 40 ? 0.14 : 0.05) * ratio1);
            double keep2 = 1.0 - Math.min(0.24, (closingSpeed > 40 ? 0.14 : 0.05) * ratio2);

            v1.pushFromCollision(-nx * pushMag1, -ny * pushMag1, keep1, track);
            v2.pushFromCollision(nx * pushMag2, ny * pushMag2, keep2, track);

            if (closingSpeed > 150 && v1.vehicleBumpCooldown <= 0 && v2.vehicleBumpCooldown <= 0) {
                double cross = Math.cos(Math.toRadians(v1.getAngle())) * ny - Math.sin(Math.toRadians(v1.getAngle())) * nx;
                v1.angle -= Math.signum(cross) * 6.0 * ratio1;
                v2.angle += Math.signum(cross) * 6.0 * ratio2;
                v1.vehicleBumpCooldown = 0.35;
                v2.vehicleBumpCooldown = 0.35;
            }
        }
    }

    public abstract void onCollision();
    public abstract void onZombieImpact();
    public abstract String getVehicleCategory();
    public abstract String getSpecialDescription();

    public String getName() { return name; }
    public String getPrimaryColor() { return primaryColor; }
    public String getAccentColor() { return accentColor; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getAcceleration() { return acceleration; }
    public double getHandling() { return handling; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getAngle() { return angle; }
    public void setAngle(double angle) { this.angle = angle; }
    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }
    public int getCurrentLap() { return currentLap; }
    public void setCurrentLap(int currentLap) { this.currentLap = currentLap; }
    public int getCurrentCheckpointIndex() { return currentCheckpointIndex; }
    public void setCurrentCheckpointIndex(int idx) { this.currentCheckpointIndex = idx; }
    public double getBoostTimer() { return boostTimer; }
    public void triggerBoost(double seconds) {
        this.boostTimer = seconds;
        this.speed = Math.max(this.speed, maxSpeed * 1.35);
    }
    public double getSpinOutTimer() { return spinOutTimer; }
    public double getSpinOutCooldown() { return spinOutCooldown; }
    public void triggerSpinOut(double seconds) {
        this.spinOutTimer = seconds;
        this.spinOutCooldown = seconds + 2.0;
        double rad = Math.toRadians(this.angle);
        // Ensure a minimum slide speed so the car always glides off the oil spill while spinning
        double slideSpeed = Math.signum(this.speed) * Math.max(Math.abs(this.speed), 140.0);
        if (slideSpeed == 0) slideSpeed = 140.0;
        this.spinOutVx = Math.cos(rad) * slideSpeed;
        this.spinOutVy = Math.sin(rad) * slideSpeed;
    }
    public double getBustProgress() { return bustProgress; }
    public void addBustProgress(double dt) {
        this.bustProgress += dt;
        if (this.bustProgress >= 3.0) {
            this.bustProgress = 3.0;
            this.busted = true;
        }
    }
    public void coolDownBust(double dt) {
        this.bustProgress = Math.max(0, this.bustProgress - dt * 0.45);
    }
    public boolean isBusted() { return busted; }
    public int getZombieKills() { return zombieKills; }
    public void incrementZombieKills() { this.zombieKills++; }
    public double getHealth() { return health; }
    public void healHealth(double amount) { this.health = Math.min(100.0, this.health + amount); }
    public void damageHealth(double amount) {
        if (zombieInvulnTimer <= 0) {
            this.health = Math.max(0, this.health - amount);
            this.zombieInvulnTimer = 0.45;
        }
    }
    public boolean isDead() { return health <= 0; }
}
