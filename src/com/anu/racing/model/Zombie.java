package com.anu.racing.model;

public class Zombie {
    public enum ZombieType {
        WALKER,
        SPRINTER,
        TOXIC
    }

    private double x;
    private double y;
    private double angle;
    private final ZombieType type;
    private final double moveSpeed;
    private final double aggroRange;

    public Zombie(double x, double y, ZombieType type) {
        this.x = x;
        this.y = y;
        this.type = type;
        if (type == ZombieType.SPRINTER) {
            this.moveSpeed = 105;
            this.aggroRange = 540;
        } else if (type == ZombieType.TOXIC) {
            this.moveSpeed = 62;
            this.aggroRange = 460;
        } else {
            this.moveSpeed = 68;
            this.aggroRange = 450;
        }
    }

    public void update(double dt, Vehicle p1, Vehicle p2, Track track) {
        double d1 = p1.isDead() ? Double.MAX_VALUE : Math.hypot(p1.getX() - x, p1.getY() - y);
        double d2 = p2.isDead() ? Double.MAX_VALUE : Math.hypot(p2.getX() - x, p2.getY() - y);
        Vehicle target = d1 < d2 ? p1 : p2;
        double minDist = Math.min(d1, d2);

        if (minDist > aggroRange) return;

        angle = Math.toDegrees(Math.atan2(target.getY() - y, target.getX() - x));

        double rad = Math.toRadians(angle);
        double nextX = x + moveSpeed * Math.cos(rad) * dt;
        double nextY = y + moveSpeed * Math.sin(rad) * dt;

        if (!track.hitsWall(nextX, nextY, 12)) {
            x = nextX;
            y = nextY;
        } else if (!track.hitsWall(nextX, y, 12)) {
            x = nextX;
        } else if (!track.hitsWall(x, nextY, 12)) {
            y = nextY;
        }

        if (!p1.isDead() && d1 < 24) {
            applyImpact(p1, track);
        } else if (!p2.isDead() && d2 < 24) {
            applyImpact(p2, track);
        }
    }

    private void applyImpact(Vehicle v, Track track) {
        v.onZombieImpact();
        v.incrementZombieKills();

        double pushBackX = -Math.cos(Math.toRadians(v.getAngle())) * 3.0;
        double pushBackY = -Math.sin(Math.toRadians(v.getAngle())) * 3.0;

        if (type == ZombieType.TOXIC) {
            v.damageHealth(3.0);
            v.pushFromCollision(pushBackX, pushBackY, 0.88, track);
            if (v.getSpinOutTimer() <= 0) {
                v.triggerSpinOut(0.22);
            }
        } else if (type == ZombieType.SPRINTER) {
            v.damageHealth(1.5);
            v.pushFromCollision(pushBackX, pushBackY, 0.92, track);
        } else {
            v.pushFromCollision(pushBackX * 0.4, pushBackY * 0.4, 0.96, track);
        }

        respawn(track);
    }

    public void respawn(Track track) {
        for (int attempt = 0; attempt < 25; attempt++) {
            double rx = 260 + Math.random() * (track.getWorldWidth() - 520);
            double ry = 260 + Math.random() * (track.getWorldHeight() - 520);
            if (!track.hitsWall(rx, ry, 15) && track.isOnRoad(rx, ry)) {
                this.x = rx;
                this.y = ry;
                return;
            }
        }
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getAngle() { return angle; }
    public ZombieType getType() { return type; }
}
