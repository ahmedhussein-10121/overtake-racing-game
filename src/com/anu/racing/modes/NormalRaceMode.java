package com.anu.racing.modes;

import com.anu.racing.model.Checkpoint;
import com.anu.racing.model.Track;
import com.anu.racing.model.Vehicle;

public class NormalRaceMode implements GameMode {
    private int totalLaps;
    private String winnerName = null;

    @Override
    public String getModeName() {
        return "Normal Race";
    }

    @Override
    public void init(Track track, Vehicle p1, Vehicle p2, int totalLaps) {
        this.totalLaps = totalLaps;
        this.winnerName = null;
        p1.resetState(730, 355, 0);
        p2.resetState(730, 505, 0);
        track.getTrackObjects().removeIf(obj -> "REPAIR".equals(obj.getType()));
    }

    @Override
    public void update(double dt, Track track, Vehicle p1, Vehicle p2) {
        checkProgress(track, p1, "Player 1");
        checkProgress(track, p2, "Player 2");
    }

    protected void checkProgress(Track track, Vehicle v, String playerLabel) {
        if (winnerName != null || v.isDead() || v.isBusted()) return;

        int nextIdx = v.getCurrentCheckpointIndex();
        int totalCps = track.getCheckpoints().size();
        if (nextIdx < totalCps) {
            Checkpoint target = track.getCheckpoints().get(nextIdx);
            if (target.contains(v.getX(), v.getY())) {
                v.setCurrentCheckpointIndex(nextIdx + 1);
            }
        } else {
            if (track.getFinishLine().contains(v.getX(), v.getY())) {
                if (v.getCurrentLap() >= totalLaps) {
                    winnerName = playerLabel + " (" + v.getName() + ")";
                } else {
                    v.setCurrentLap(v.getCurrentLap() + 1);
                    v.setCurrentCheckpointIndex(0);
                }
            }
        }
    }

    public int getTotalLaps() {
        return totalLaps;
    }

    @Override
    public boolean isGameOver() {
        return winnerName != null;
    }

    @Override
    public String getWinnerText(double elapsedTime) {
        return String.format("%s Wins the Race!\nTotal Time: %.2f seconds", winnerName, elapsedTime);
    }

    @Override
    public String getPlayerStatusHUD(Vehicle player) {
        return String.format("Lap: %d/%d  |  CP: %d/4",
                player.getCurrentLap(), totalLaps, player.getCurrentCheckpointIndex());
    }
}
