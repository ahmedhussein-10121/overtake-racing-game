package com.anu.racing.modes;

import com.anu.racing.model.Checkpoint;
import com.anu.racing.model.RepairPickup;
import com.anu.racing.model.Track;
import com.anu.racing.model.Vehicle;
import com.anu.racing.model.Zombie;

import java.util.ArrayList;
import java.util.List;

public class ZombieSurvivalMode extends NormalRaceMode {
    private final List<Zombie> zombies = new ArrayList<>();
    private String outcomeMessage = null;
    private double waveTimer = 0;
    private int hordeWave = 1;

    private int p1CompletedLaps = 0;
    private int p2CompletedLaps = 0;

    @Override
    public String getModeName() {
        return "Zombie Survival";
    }

    @Override
    public void init(Track track, Vehicle p1, Vehicle p2, int totalLaps) {
        super.init(track, p1, p2, totalLaps);
        outcomeMessage = null;
        waveTimer = 0;
        hordeWave = 1;
        p1CompletedLaps = 0;
        p2CompletedLaps = 0;
        zombies.clear();

        track.getTrackObjects().add(new RepairPickup(1800, 430));
        track.getTrackObjects().add(new RepairPickup(2950, 1400));
        track.getTrackObjects().add(new RepairPickup(1500, 2170));
        track.getTrackObjects().add(new RepairPickup(450, 1200));

        spawnZombieBatch(track, 45, p1, p2);
    }

    private void spawnZombieBatch(Track track, int count, Vehicle p1, Vehicle p2) {
        int spawned = 0;
        int safety = 0;
        while (spawned < count && safety < count * 12) {
            safety++;
            double zx = 270 + Math.random() * (track.getWorldWidth() - 540);
            double zy = 270 + Math.random() * (track.getWorldHeight() - 540);
            if (!track.hitsWall(zx, zy, 15) && track.isOnRoad(zx, zy)) {
                if (Math.hypot(zx - p1.getX(), zy - p1.getY()) > 360 &&
                    Math.hypot(zx - p2.getX(), zy - p2.getY()) > 360) {
                    boolean tooCloseToOther = false;
                    for (Zombie existing : zombies) {
                        if (Math.hypot(zx - existing.getX(), zy - existing.getY()) < 115) {
                            tooCloseToOther = true;
                            break;
                        }
                    }
                    if (tooCloseToOther) continue;

                    double roll = Math.random();
                    Zombie.ZombieType type;
                    if (roll < 0.16) {
                        type = Zombie.ZombieType.SPRINTER;
                    } else if (roll < 0.28) {
                        type = Zombie.ZombieType.TOXIC;
                    } else {
                        type = Zombie.ZombieType.WALKER;
                    }
                    zombies.add(new Zombie(zx, zy, type));
                    spawned++;
                }
            }
        }
    }

    @Override
    public void update(double dt, Track track, Vehicle p1, Vehicle p2) {
        if (outcomeMessage != null) return;

        updateZombieRaceProgress(track, p1, true);
        updateZombieRaceProgress(track, p2, false);

        waveTimer += dt;
        if (waveTimer >= 22.0) {
            waveTimer = 0;
            hordeWave++;
            if (zombies.size() < 75) {
                spawnZombieBatch(track, 10, p1, p2);
            }
        }

        for (Zombie z : zombies) {
            z.update(dt, p1, p2, track);
        }

        evaluateZombieOutcome(p1, p2);
    }

    private void updateZombieRaceProgress(Track track, Vehicle v, boolean isP1) {
        if (v.isDead()) return;

        int nextIdx = v.getCurrentCheckpointIndex();
        int totalCps = track.getCheckpoints().size();
        if (nextIdx < totalCps) {
            Checkpoint target = track.getCheckpoints().get(nextIdx);
            if (target.contains(v.getX(), v.getY())) {
                v.setCurrentCheckpointIndex(nextIdx + 1);
            }
        } else {
            if (track.getFinishLine().contains(v.getX(), v.getY())) {
                if (isP1) {
                    p1CompletedLaps++;
                } else {
                    p2CompletedLaps++;
                }
                v.setCurrentLap(v.getCurrentLap() + 1);
                v.setCurrentCheckpointIndex(0);
            }
        }
    }

    private void evaluateZombieOutcome(Vehicle p1, Vehicle p2) {
        boolean d1 = p1.isDead();
        boolean d2 = p2.isDead();

        // Endless survival: never ends early due to hitting totalLaps.
        // Only ends once at least one car is wrecked and the other passes its laps,
        // or when both cars are wrecked.
        if (d1 && !d2) {
            if (p2CompletedLaps > p1CompletedLaps) {
                outcomeMessage = String.format(
                        "Player 2 (%s) Wins! Completed %d Laps vs Wrecked Player 1's %d Laps!",
                        p2.getName(), p2CompletedLaps, p1CompletedLaps);
            }
        } else if (d2 && !d1) {
            if (p1CompletedLaps > p2CompletedLaps) {
                outcomeMessage = String.format(
                        "Player 1 (%s) Wins! Completed %d Laps vs Wrecked Player 2's %d Laps!",
                        p1.getName(), p1CompletedLaps, p2CompletedLaps);
            }
        } else if (d1 && d2) {
            if (p1CompletedLaps > p2CompletedLaps) {
                outcomeMessage = String.format(
                        "Both Wrecked! Player 1 (%s) Wins with %d Laps vs %d Laps!",
                        p1.getName(), p1CompletedLaps, p2CompletedLaps);
            } else if (p2CompletedLaps > p1CompletedLaps) {
                outcomeMessage = String.format(
                        "Both Wrecked! Player 2 (%s) Wins with %d Laps vs %d Laps!",
                        p2.getName(), p2CompletedLaps, p1CompletedLaps);
            } else {
                outcomeMessage = String.format(
                        "IT'S A DRAW! Both Cars Wrecked at %d Completed Laps!",
                        p1CompletedLaps);
            }
        }
    }

    @Override
    public boolean isGameOver() {
        return outcomeMessage != null;
    }

    @Override
    public String getWinnerText(double elapsedTime) {
        return String.format("%s\nSurvival Time: %.2f seconds", outcomeMessage, elapsedTime);
    }

    @Override
    public String getPlayerStatusHUD(Vehicle player) {
        if (player.isDead()) {
            return String.format("WRECKED! (Laps Done: %d)  |  Kills: %d  |  Wave %d",
                    Math.max(0, player.getCurrentLap() - 1), player.getZombieKills(), hordeWave);
        }
        return String.format("Laps Done: %d  |  HP: %d%%  |  Kills: %d  |  Wave %d",
                Math.max(0, player.getCurrentLap() - 1),
                (int) player.getHealth(), player.getZombieKills(), hordeWave);
    }

    public List<Zombie> getZombies() {
        return zombies;
    }
}
