package com.anu.racing.model;

import java.util.List;

public class PoliceCar {
    private double x;
    private double y;
    private double angle;
    private double speed;
    private double stuckTimer;
    private double ramCooldown;
    private final double maxSpeed = 315;
    private final double aggroRange = 950;

    public PoliceCar(double x, double y, double startAngle) {
        this.x = x;
        this.y = y;
        this.angle = startAngle;
        this.speed = 135;
        this.stuckTimer = 0;
        this.ramCooldown = 0;
    }

    public void update(double dt, Vehicle p1, Vehicle p2, Track track, List<PoliceCar> allPolice) {
        if (ramCooldown > 0) {
            ramCooldown = Math.max(0, ramCooldown - dt);
        }

        Vehicle target = null;
        double d1 = p1.isBusted() ? Double.MAX_VALUE : Math.hypot(p1.getX() - x, p1.getY() - y);
        double d2 = p2.isBusted() ? Double.MAX_VALUE : Math.hypot(p2.getX() - x, p2.getY() - y);

        if (d1 <= d2 && d1 < Double.MAX_VALUE) {
            target = p1;
        } else if (d2 < Double.MAX_VALUE) {
            target = p2;
        }

        if (target == null) {
            speed *= 0.94;
            return;
        }

        double distToTarget = Math.hypot(target.getX() - x, target.getY() - y);

        if (distToTarget > aggroRange) {
            patrol(dt, track);
            return;
        }

        double leadTime = (distToTarget > 300) ? 0.10 : 0.02;
        double aimX = target.getX() + Math.cos(Math.toRadians(target.getAngle())) * target.getSpeed() * leadTime;
        double aimY = target.getY() + Math.sin(Math.toRadians(target.getAngle())) * target.getSpeed() * leadTime;

        double desiredAngle = Math.toDegrees(Math.atan2(aimY - y, aimX - x));

        double lookAhead = 140.0;
        boolean blockedCenter = isSensorBlocked(angle, lookAhead, track);
        boolean blockedLeft = isSensorBlocked(angle - 35, lookAhead * 0.9, track);
        boolean blockedRight = isSensorBlocked(angle + 35, lookAhead * 0.9, track);

        if (blockedCenter || blockedLeft || blockedRight) {
            if (!blockedLeft && blockedRight) {
                desiredAngle = angle - 75;
            } else if (!blockedRight && blockedLeft) {
                desiredAngle = angle + 75;
            } else {
                double sideTestL = isSensorBlocked(angle - 75, 110, track) ? 1 : 0;
                double sideTestR = isSensorBlocked(angle + 75, 110, track) ? 1 : 0;
                desiredAngle = (sideTestL <= sideTestR) ? (angle - 95) : (angle + 95);
            }
        }

        double diff = normalizeAngle(desiredAngle - angle);
        double turnRate = (blockedCenter ? 215.0 : 148.0) * dt;
        if (Math.abs(diff) < turnRate) {
            angle = desiredAngle;
        } else {
            angle += Math.signum(diff) * turnRate;
        }

        double activeMax = (ramCooldown > 0) ? maxSpeed * 0.58 : maxSpeed;
        double targetSpeed = (Math.abs(diff) > 45 || blockedCenter) ? activeMax * 0.65 : activeMax;
        if (speed < targetSpeed) {
            speed = Math.min(targetSpeed, speed + 195 * dt);
        } else {
            speed = Math.max(targetSpeed, speed - 190 * dt);
        }

        moveAndResolve(dt, track, allPolice, p1, p2);
    }

    private void patrol(double dt, Track track) {
        double lookAhead = 140.0;
        boolean blockedCenter = isSensorBlocked(angle, lookAhead, track);
        boolean blockedLeft = isSensorBlocked(angle - 35, lookAhead * 0.9, track);
        boolean blockedRight = isSensorBlocked(angle + 35, lookAhead * 0.9, track);

        if (blockedCenter || blockedLeft || blockedRight) {
            if (!blockedLeft && blockedRight) {
                angle -= 120 * dt;
            } else {
                angle += 120 * dt;
            }
        }

        double patrolSpeed = 140.0;
        if (speed < patrolSpeed) {
            speed = Math.min(patrolSpeed, speed + 140 * dt);
        } else {
            speed = Math.max(patrolSpeed, speed - 140 * dt);
        }

        double rad = Math.toRadians(angle);
        double nextX = Math.max(35, Math.min(track.getWorldWidth() - 35, x + speed * Math.cos(rad) * dt));
        double nextY = Math.max(35, Math.min(track.getWorldHeight() - 35, y + speed * Math.sin(rad) * dt));
        if (!track.hitsWall(nextX, nextY, 20)) {
            x = nextX;
            y = nextY;
        } else {
            angle += 90 * dt;
        }
    }

    private void moveAndResolve(double dt, Track track, List<PoliceCar> allPolice, Vehicle p1, Vehicle p2) {
        double rad = Math.toRadians(angle);
        double nextX = x + speed * Math.cos(rad) * dt;
        double nextY = y + speed * Math.sin(rad) * dt;

        double margin = 35;
        nextX = Math.max(margin, Math.min(track.getWorldWidth() - margin, nextX));
        nextY = Math.max(margin, Math.min(track.getWorldHeight() - margin, nextY));

        if (!track.hitsWall(nextX, nextY, 20)) {
            x = nextX;
            y = nextY;
            stuckTimer = 0;
        } else if (!track.hitsWall(nextX, y, 20)) {
            x = nextX;
            angle += 45 * dt;
        } else if (!track.hitsWall(x, nextY, 20)) {
            y = nextY;
            angle -= 45 * dt;
        } else {
            stuckTimer += dt;
            angle += 140 * dt;
            x -= 60 * Math.cos(rad) * dt;
            y -= 60 * Math.sin(rad) * dt;
            if (stuckTimer > 1.2) {
                x = 1700;
                y = 430;
                stuckTimer = 0;
            }
        }

        for (PoliceCar other : allPolice) {
            if (other == this) continue;
            double pdx = x - other.x;
            double pdy = y - other.y;
            double pdist = Math.hypot(pdx, pdy);
            if (pdist < 52.0 && pdist > 0.001) {
                double push = (52.0 - pdist) * 0.5;
                double sepX = x + (pdx / pdist) * push;
                double sepY = y + (pdy / pdist) * push;
                if (!track.hitsWall(sepX, sepY, 20)) {
                    x = sepX;
                    y = sepY;
                }
            }
        }

        resolveVehicleCollision(p1, track);
        resolveVehicleCollision(p2, track);

        checkBust(dt, p1);
        checkBust(dt, p2);
    }

    private void resolveVehicleCollision(Vehicle v, Track track) {
        double dx = v.getX() - x;
        double dy = v.getY() - y;
        double dist = Math.hypot(dx, dy);
        double minDist = 36.0;

        if (dist < minDist) {
            double nx = (dist > 0.001) ? (dx / dist) : Math.cos(Math.toRadians(angle));
            double ny = (dist > 0.001) ? (dy / dist) : Math.sin(Math.toRadians(angle));
            double overlap = minDist - dist;

            double copNewX = Math.max(35, Math.min(track.getWorldWidth() - 35, x - nx * (overlap * 0.65)));
            double copNewY = Math.max(35, Math.min(track.getWorldHeight() - 35, y - ny * (overlap * 0.65)));
            if (!track.hitsWall(copNewX, copNewY, 20)) {
                x = copNewX;
                y = copNewY;
            }

            double knockbackFactor = "TRUCK".equals(v.getVehicleCategory()) ? 0.30 : 0.48;
            double speedKeep = "TRUCK".equals(v.getVehicleCategory()) ? 0.92 : 0.84;

            v.pushFromCollision(nx * (overlap * knockbackFactor + 2.0),
                                ny * (overlap * knockbackFactor + 2.0),
                                speedKeep, track);

            speed *= 0.45;
            ramCooldown = 1.45;
        }
    }

    private boolean isSensorBlocked(double sensorAngleDeg, double dist, Track track) {
        double rad = Math.toRadians(sensorAngleDeg);
        for (double step = 0.5; step <= 1.0; step += 0.5) {
            double sx = x + Math.cos(rad) * (dist * step);
            double sy = y + Math.sin(rad) * (dist * step);
            if (sx < 35 || sx > track.getWorldWidth() - 35 || sy < 35 || sy > track.getWorldHeight() - 35) {
                return true;
            }
            if (track.hitsWall(sx, sy, 22)) {
                return true;
            }
        }
        return false;
    }

    private void checkBust(double dt, Vehicle v) {
        if (v.isBusted()) return;
        double dist = Math.hypot(v.getX() - x, v.getY() - y);
        if (dist < 68 && Math.abs(v.getSpeed()) < 165) {
            v.addBustProgress(dt * 0.65);
        } else if (dist >= 90) {
            v.coolDownBust(dt * 0.70);
        }
    }

    private double normalizeAngle(double a) {
        while (a > 180) a -= 360;
        while (a < -180) a += 360;
        return a;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getAngle() { return angle; }
}
