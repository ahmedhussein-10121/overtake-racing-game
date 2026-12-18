package com.anu.racing.view;

import com.anu.racing.model.*;
import com.anu.racing.modes.GameMode;
import com.anu.racing.modes.PolicePursuitMode;
import com.anu.racing.modes.ZombieSurvivalMode;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class SplitScreenRenderer {

    public void renderViewport(GraphicsContext gc, double viewW, double viewH,
                               Track track, Vehicle focus, Vehicle other,
                               GameMode mode, String playerLabel, double elapsedTime,
                               double countdown, boolean paused) {

        boolean isNeon = "Neon Night City".equals(track.getThemeName());

        gc.setFill(isNeon ? Color.web("#0D131F") : Color.web("#2D5A27"));
        gc.fillRect(0, 0, viewW, viewH);

        double camX = focus.getX() - viewW / 2.0;
        double camY = focus.getY() - viewH / 2.0;

        gc.save();
        gc.translate(-camX, -camY);

        gc.setStroke(isNeon ? Color.CYAN : Color.CRIMSON);
        gc.setLineWidth(10);
        gc.strokeRect(0, 0, track.getWorldWidth(), track.getWorldHeight());

        for (Track.RectZone r : track.getRoads()) {
            gc.setFill(isNeon ? Color.web("#00E5FF") : Color.web("#D9381E"));
            gc.fillRect(r.x - 10, r.y - 10, r.w + 20, r.h + 20);
        }
        for (Track.RectZone r : track.getRoads()) {
            gc.setFill(isNeon ? Color.web("#1A202C") : Color.web("#36393F"));
            gc.fillRect(r.x, r.y, r.w, r.h);
        }

        gc.setStroke(isNeon ? Color.web("#00FFFF", 0.65) : Color.web("#FACC15", 0.75));
        gc.setLineWidth(4);
        gc.setLineDashes(35, 30);
        for (Track.RectZone r : track.getRoads()) {
            if (r.w > r.h) {
                gc.strokeLine(r.x + 210, r.y + r.h / 2.0, r.x + r.w - 210, r.y + r.h / 2.0);
            } else {
                gc.strokeLine(r.x + r.w / 2.0, r.y + 210, r.x + r.w / 2.0, r.y + r.h - 210);
            }
        }
        gc.setLineDashes(0);

        for (Track.RectZone b : track.getBuildings()) {
            gc.setFill(Color.rgb(0, 0, 0, 0.35));
            gc.fillRect(b.x + 16, b.y + 16, b.w, b.h);

            gc.setFill(isNeon ? Color.web("#141B2D") : Color.web("#262B34"));
            gc.fillRect(b.x, b.y, b.w, b.h);

            gc.setFill(isNeon ? Color.web("#1F2942") : Color.web("#333945"));
            gc.fillRect(b.x + 35, b.y + 35, b.w - 70, b.h - 70);

            gc.setStroke(isNeon ? Color.web("#FF00FF") : Color.web("#94A3B8"));
            gc.setLineWidth(4);
            gc.strokeRect(b.x, b.y, b.w, b.h);

            gc.setFill(isNeon ? Color.CYAN : Color.GOLD);
            gc.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 42));
            gc.fillText("APEX GRAND CIRCUIT", b.x + b.w / 2.0 - 230, b.y + b.h / 2.0 + 14);
        }

        for (Track.TreeProp tree : track.getTrees()) {
            gc.setFill(Color.rgb(0, 0, 0, 0.25));
            gc.fillOval(tree.x - tree.radius + 5, tree.y - tree.radius + 5, tree.radius * 2, tree.radius * 2);
            gc.setFill(isNeon ? Color.web("#00BFA5") : Color.web("#1B4332"));
            gc.fillOval(tree.x - tree.radius, tree.y - tree.radius, tree.radius * 2, tree.radius * 2);
            gc.setFill(isNeon ? Color.web("#64FFDA") : Color.web("#40916C"));
            gc.fillOval(tree.x - tree.radius * 0.65, tree.y - tree.radius * 0.65, tree.radius * 1.3, tree.radius * 1.3);
        }

        Checkpoint fin = track.getFinishLine();
        int squareSize = 15;
        for (int gx = 0; gx < fin.getWidth(); gx += squareSize) {
            for (int gy = 0; gy < fin.getHeight(); gy += squareSize) {
                boolean white = ((gx / squareSize) + (gy / squareSize)) % 2 == 0;
                gc.setFill(white ? Color.WHITE : Color.BLACK);
                gc.fillRect(fin.getX() + gx, fin.getY() + gy, squareSize, squareSize);
            }
        }

        if (!focus.isDead() && !focus.isBusted()) {
            int cpIdx = focus.getCurrentCheckpointIndex();
            if (cpIdx < track.getCheckpoints().size()) {
                Checkpoint cp = track.getCheckpoints().get(cpIdx);
                gc.setFill(Color.rgb(255, 215, 0, 0.26));
                gc.fillRect(cp.getX(), cp.getY(), cp.getWidth(), cp.getHeight());
                gc.setStroke(Color.GOLD);
                gc.setLineWidth(4);
                gc.strokeRect(cp.getX(), cp.getY(), cp.getWidth(), cp.getHeight());
            }
        }

        for (TrackObject obj : track.getTrackObjects()) {
            if (!obj.isActive()) continue;
            String type = obj.getType();
            if ("BOOST".equals(type)) {
                gc.setFill(Color.rgb(0, 255, 255, 0.3));
                gc.fillOval(obj.getX() - 26, obj.getY() - 26, 52, 52);
                gc.setFill(Color.CYAN);
                gc.fillPolygon(
                        new double[]{obj.getX() + 14, obj.getX() - 10, obj.getX() - 4, obj.getX() - 10},
                        new double[]{obj.getY(), obj.getY() - 12, obj.getY(), obj.getY() + 12}, 4);
            } else if ("OBSTACLE".equals(type)) {
                gc.setFill(Color.DARKORANGE);
                gc.fillRect(obj.getX() - 15, obj.getY() - 15, 30, 30);
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(2);
                gc.strokeLine(obj.getX() - 12, obj.getY() - 12, obj.getX() + 12, obj.getY() + 12);
                gc.strokeLine(obj.getX() + 12, obj.getY() - 12, obj.getX() - 12, obj.getY() + 12);
            } else if ("OIL".equals(type)) {
                gc.setFill(Color.rgb(15, 15, 22, 0.88));
                gc.fillOval(obj.getX() - obj.getRadius(), obj.getY() - obj.getRadius() * 0.75,
                        obj.getRadius() * 2, obj.getRadius() * 1.5);
                gc.setStroke(Color.MEDIUMPURPLE);
                gc.setLineWidth(1.5);
                gc.strokeOval(obj.getX() - obj.getRadius() * 0.6, obj.getY() - obj.getRadius() * 0.4,
                        obj.getRadius() * 1.2, obj.getRadius() * 0.8);
            } else if ("REPAIR".equals(type)) {
                gc.setFill(Color.rgb(46, 204, 113, 0.32));
                gc.fillOval(obj.getX() - 26, obj.getY() - 26, 52, 52);
                gc.setFill(Color.WHITE);
                gc.fillRoundRect(obj.getX() - 15, obj.getY() - 15, 30, 30, 8, 8);
                gc.setFill(Color.web("#2ECC71"));
                gc.fillRect(obj.getX() - 4, obj.getY() - 11, 8, 22);
                gc.fillRect(obj.getX() - 11, obj.getY() - 4, 22, 8);
            }
        }

        if (mode instanceof PolicePursuitMode) {
            PolicePursuitMode policeMode = (PolicePursuitMode) mode;
            for (PoliceCar cop : policeMode.getPoliceCars()) {
                drawPoliceCar(gc, cop, elapsedTime);
            }
        } else if (mode instanceof ZombieSurvivalMode) {
            ZombieSurvivalMode zombieMode = (ZombieSurvivalMode) mode;
            for (Zombie z : zombieMode.getZombies()) {
                if (Math.hypot(z.getX() - focus.getX(), z.getY() - focus.getY()) < 850) {
                    drawZombie(gc, z);
                }
            }
        }

        drawVehicle(gc, other);
        drawVehicle(gc, focus);

        gc.restore();

        drawHUD(gc, viewW, viewH, track, focus, other, mode, playerLabel, elapsedTime, countdown, paused);
    }

    private void drawVehicle(GraphicsContext gc, Vehicle v) {
        gc.save();
        gc.translate(v.getX(), v.getY());
        gc.rotate(v.getAngle());

        if (v.getBoostTimer() > 0) {
            gc.setFill(Color.CYAN);
            gc.fillPolygon(new double[]{-20, -36, -20}, new double[]{-6, 0, 6}, 3);
        }

        gc.setFill(Color.rgb(0, 0, 0, 0.35));
        gc.fillRoundRect(-19, -10, 42, 26, 8, 8);

        String cat = v.getVehicleCategory();
        if ("TRUCK".equals(cat)) {
            gc.setFill(v.isDead() ? Color.DIMGRAY : Color.web(v.getPrimaryColor()));
            gc.fillRoundRect(-24, -14, 48, 28, 6, 6);
            gc.setFill(Color.web("#2B2B2B"));
            gc.fillRect(-21, -11, 24, 22);
            gc.setFill(Color.web(v.getAccentColor()));
            gc.fillRect(20, -14, 4, 28);
            gc.setFill(Color.web("#111827"));
            gc.fillRect(8, -11, 8, 22);
        } else if ("BIKE".equals(cat)) {
            gc.setFill(Color.BLACK);
            gc.fillRoundRect(-18, -3, 36, 6, 4, 4);
            gc.setFill(v.isDead() ? Color.DIMGRAY : Color.web(v.getPrimaryColor()));
            gc.fillRoundRect(-14, -6, 28, 12, 8, 8);
            gc.setFill(Color.WHITE);
            gc.fillOval(-5, -5, 10, 10);
        } else {
            gc.setFill(v.isDead() ? Color.DIMGRAY : Color.web(v.getPrimaryColor()));
            gc.fillRoundRect(-21, -12, 42, 24, 10, 10);
            gc.setFill(Color.web(v.getAccentColor()));
            gc.fillRect(-18, -4, 36, 2.5);
            gc.fillRect(-18, 1.5, 36, 2.5);
            gc.setFill(Color.web("#0F172A"));
            gc.fillRoundRect(-4, -9, 14, 18, 4, 4);
            gc.setFill(Color.web("#111111"));
            gc.fillRect(-22, -12, 4, 24);
        }

        if (!v.isDead()) {
            gc.setFill(Color.YELLOW);
            gc.fillRect(17, -10, 3, 4);
            gc.fillRect(17, 6, 3, 4);
        }

        gc.restore();
    }

    private void drawPoliceCar(GraphicsContext gc, PoliceCar cop, double elapsedTime) {
        gc.save();
        gc.translate(cop.getX(), cop.getY());
        gc.rotate(cop.getAngle());

        gc.setFill(Color.rgb(0, 0, 0, 0.35));
        gc.fillRoundRect(-19, -10, 42, 26, 8, 8);

        gc.setFill(Color.BLACK);
        gc.fillRoundRect(-21, -12, 42, 24, 8, 8);
        gc.setFill(Color.WHITE);
        gc.fillRect(-7, -11, 15, 22);

        boolean flash = ((int) (elapsedTime * 10)) % 2 == 0;
        gc.setFill(flash ? Color.RED : Color.DODGERBLUE);
        gc.fillRect(-3, -9, 5, 8);
        gc.setFill(flash ? Color.DODGERBLUE : Color.RED);
        gc.fillRect(-3, 1, 5, 8);

        gc.setFill(Color.WHITE);
        gc.fillRect(17, -10, 3, 4);
        gc.fillRect(17, 6, 3, 4);

        gc.restore();
    }

    private void drawZombie(GraphicsContext gc, Zombie z) {
        gc.save();
        gc.translate(z.getX(), z.getY());
        gc.rotate(z.getAngle());

        Zombie.ZombieType zt = z.getType();
        if (zt == Zombie.ZombieType.SPRINTER) {
            gc.setFill(Color.web("#B71C1C"));
            gc.fillRect(2, -9, 12, 3);
            gc.fillRect(2, 6, 12, 3);
            gc.setFill(Color.web("#E53935"));
            gc.fillOval(-9, -9, 18, 18);
            gc.setFill(Color.YELLOW);
            gc.fillOval(3, -4, 3, 3);
            gc.fillOval(3, 1, 3, 3);
        } else if (zt == Zombie.ZombieType.TOXIC) {
            gc.setFill(Color.rgb(118, 255, 3, 0.25));
            gc.fillOval(-15, -15, 30, 30);
            gc.setFill(Color.web("#33691E"));
            gc.fillRect(2, -10, 11, 4);
            gc.fillRect(2, 6, 11, 4);
            gc.setFill(Color.web("#76FF03"));
            gc.fillOval(-10, -10, 20, 20);
        } else {
            gc.setFill(Color.web("#558B2F"));
            gc.fillRect(2, -8, 10, 3);
            gc.fillRect(2, 5, 10, 3);
            gc.setFill(Color.web("#7CB342"));
            gc.fillOval(-8, -8, 16, 16);
        }
        gc.restore();
    }

    private void drawHUD(GraphicsContext gc, double viewW, double viewH, Track track,
                         Vehicle focus, Vehicle other, GameMode mode, String playerLabel,
                         double elapsedTime, double countdown, boolean paused) {
        gc.setFill(Color.rgb(10, 14, 22, 0.80));
        gc.fillRect(0, 0, viewW, 72);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("System", FontWeight.BOLD, 15));
        gc.fillText(playerLabel + "  •  " + focus.getName(), 15, 22);

        gc.setFont(Font.font("System", FontWeight.NORMAL, 14));
        gc.setFill(Color.LIGHTGRAY);
        gc.fillText(mode.getPlayerStatusHUD(focus), 15, 45);

        gc.setFill(Color.CYAN);
        gc.fillText(String.format("Speed: %d km/h   |   Time: %.1fs   |   [ESC] Pause",
                (int) (Math.abs(focus.getSpeed()) * 0.45), elapsedTime), 15, 64);

        double targetX, targetY;
        int cpIdx = focus.getCurrentCheckpointIndex();
        if (cpIdx < track.getCheckpoints().size()) {
            targetX = track.getCheckpoints().get(cpIdx).getCenterX();
            targetY = track.getCheckpoints().get(cpIdx).getCenterY();
        } else {
            targetX = track.getFinishLine().getCenterX();
            targetY = track.getFinishLine().getCenterY();
        }
        double dirAngle = Math.toDegrees(Math.atan2(targetY - focus.getY(), targetX - focus.getX()));

        gc.save();
        gc.translate(viewW - 42, 36);
        gc.rotate(dirAngle);
        gc.setFill(Color.GOLD);
        gc.fillPolygon(new double[]{16, -10, -4, -10}, new double[]{0, -10, 0, 10}, 4);
        gc.restore();

        if (mode instanceof ZombieSurvivalMode) {
            if (focus.isDead() && !other.isDead()) {
                gc.setFill(Color.rgb(120, 0, 0, 0.65));
                gc.fillRect(0, viewH / 2 - 42, viewW, 84);
                gc.setFill(Color.WHITE);
                gc.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 22));
                gc.fillText("YOUR CAR WRECKED!", viewW / 2 - 125, viewH / 2 - 6);
                gc.setFill(Color.GOLD);
                gc.setFont(Font.font("System", FontWeight.BOLD, 15));
                gc.fillText("Waiting for other car to beat your laps or wreck...", viewW / 2 - 185, viewH / 2 + 22);
            } else if (!focus.isDead() && other.isDead()) {
                int deadLaps = Math.max(0, other.getCurrentLap() - 1);
                gc.setFill(Color.rgb(180, 95, 0, 0.85));
                gc.fillRect(0, 72, viewW, 30);
                gc.setFill(Color.WHITE);
                gc.setFont(Font.font("System", FontWeight.BOLD, 14));
                gc.fillText("OTHER CAR WRECKED! Complete " + (deadLaps + 1) + " Laps to Win (Tied at " + deadLaps + " = Draw)", 15, 92);
            }
        }

        if (!paused && countdown > 0) {
            gc.setFill(Color.rgb(0, 0, 0, 0.48));
            gc.fillRect(0, viewH / 2 - 50, viewW, 100);
            gc.setFill(Color.GOLD);
            gc.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 56));
            String countText = countdown > 1 ? String.valueOf((int) Math.ceil(countdown - 1)) : "GO!";
            gc.fillText(countText, viewW / 2 - 48, viewH / 2 + 20);
        }
    }
}
