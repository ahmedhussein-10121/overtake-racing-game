package com.anu.racing.model;

import java.util.ArrayList;
import java.util.List;

public class Track {
    public static class RectZone {
        public final double x, y, w, h;
        public final boolean horizontal;
        public RectZone(double x, double y, double w, double h, boolean horizontal) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.horizontal = horizontal;
        }
        public boolean contains(double px, double py, double pad) {
            return px + pad >= x && px - pad <= x + w && py + pad >= y && py - pad <= y + h;
        }
    }

    public static class TreeProp {
        public final double x, y, radius;
        public TreeProp(double x, double y, double radius) {
            this.x = x; this.y = y; this.radius = radius;
        }
    }

    private final String themeName;
    private final double worldWidth = 3400;
    private final double worldHeight = 2600;
    private final List<RectZone> roads = new ArrayList<>();
    private final List<RectZone> buildings = new ArrayList<>();
    private final List<TreeProp> trees = new ArrayList<>();
    private final List<Checkpoint> checkpoints = new ArrayList<>();
    private final List<TrackObject> trackObjects = new ArrayList<>();
    private final Checkpoint finishLine;

    public Track(String themeName) {
        this.themeName = themeName;

        roads.add(new RectZone(240, 220, 2920, 420, true));
        roads.add(new RectZone(2740, 220, 420, 2160, false));
        roads.add(new RectZone(240, 1960, 2920, 420, true));
        roads.add(new RectZone(240, 220, 420, 2160, false));

        buildings.add(new RectZone(860, 840, 1680, 920, true));

        for (int tx = 760; tx <= 2640; tx += 235) {
            trees.add(new TreeProp(tx, 740, 24));
            trees.add(new TreeProp(tx, 1860, 24));
        }
        for (int ty = 880; ty <= 1720; ty += 210) {
            trees.add(new TreeProp(760, ty, 24));
            trees.add(new TreeProp(2640, ty, 24));
        }

        finishLine = new Checkpoint(-1, 820, 220, 45, 420);

        checkpoints.add(new Checkpoint(0, 1950, 220, 50, 420));
        checkpoints.add(new Checkpoint(1, 2740, 1275, 420, 50));
        checkpoints.add(new Checkpoint(2, 1675, 1960, 50, 420));
        checkpoints.add(new Checkpoint(3, 240, 1275, 420, 50));

        populateTrackObjects();
    }

    private void populateTrackObjects() {
        trackObjects.add(new Boost(1350, 430));
        trackObjects.add(new Boost(2950, 950));
        trackObjects.add(new Boost(2150, 2170));
        trackObjects.add(new Boost(450, 1650));

        trackObjects.add(new Obstacle(1600, 320));
        trackObjects.add(new Obstacle(2350, 530));
        trackObjects.add(new Obstacle(2860, 1550));
        trackObjects.add(new Obstacle(1200, 2070));
        trackObjects.add(new Obstacle(350, 950));

        trackObjects.add(new OilSpill(2100, 380));
        trackObjects.add(new OilSpill(3030, 1750));
        trackObjects.add(new OilSpill(950, 2240));
        trackObjects.add(new OilSpill(530, 780));
    }

    public boolean isOnRoad(double x, double y) {
        for (RectZone r : roads) {
            if (r.contains(x, y, 0)) return true;
        }
        return false;
    }

    public boolean hitsWall(double x, double y, double radius) {
        for (RectZone b : buildings) {
            if (b.contains(x, y, radius)) return true;
        }
        return false;
    }

    public String getThemeName() { return themeName; }
    public double getWorldWidth() { return worldWidth; }
    public double getWorldHeight() { return worldHeight; }
    public List<RectZone> getRoads() { return roads; }
    public List<RectZone> getBuildings() { return buildings; }
    public List<TreeProp> getTrees() { return trees; }
    public List<Checkpoint> getCheckpoints() { return checkpoints; }
    public List<TrackObject> getTrackObjects() { return trackObjects; }
    public Checkpoint getFinishLine() { return finishLine; }
}
