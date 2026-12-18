package com.anu.racing.modes;

import com.anu.racing.model.PoliceCar;
import com.anu.racing.model.Track;
import com.anu.racing.model.Vehicle;

import java.util.ArrayList;
import java.util.List;

public class PolicePursuitMode extends NormalRaceMode {
    private final List<PoliceCar> policeCars = new ArrayList<>();
    private String outcomeMessage = null;
    private double backupTimer = 0;

    @Override
    public String getModeName() {
        return "Police Pursuit";
    }

    @Override
    public void init(Track track, Vehicle p1, Vehicle p2, int totalLaps) {
        super.init(track, p1, p2, totalLaps);
        outcomeMessage = null;
        backupTimer = 0;
        policeCars.clear();

        policeCars.add(new PoliceCar(1550, 340, 180));
        policeCars.add(new PoliceCar(2950, 850, 270));
        policeCars.add(new PoliceCar(2200, 2120, 0));
        policeCars.add(new PoliceCar(1100, 2220, 0));
        policeCars.add(new PoliceCar(450, 1450, 90));
    }

    @Override
    public void update(double dt, Track track, Vehicle p1, Vehicle p2) {
        super.update(dt, track, p1, p2);

        backupTimer += dt;
        if (backupTimer >= 25.0 && policeCars.size() < 8) {
            backupTimer = 0;
            policeCars.add(new PoliceCar(1750, 2170, 0));
        }

        for (PoliceCar cop : policeCars) {
            cop.update(dt, p1, p2, track, policeCars);
        }

        if (p1.isBusted() && p2.isBusted()) {
            outcomeMessage = "BOTH PLAYERS BUSTED BY POLICE!";
        } else if (p1.isBusted() && !p2.isBusted()) {
            outcomeMessage = "Player 1 Busted! Player 2 (" + p2.getName() + ") Escapes & Wins!";
        } else if (p2.isBusted() && !p1.isBusted()) {
            outcomeMessage = "Player 2 Busted! Player 1 (" + p1.getName() + ") Escapes & Wins!";
        }
    }

    @Override
    public boolean isGameOver() {
        return outcomeMessage != null || super.isGameOver();
    }

    @Override
    public String getWinnerText(double elapsedTime) {
        if (outcomeMessage != null) {
            return String.format("%s\nSurvival Time: %.2f seconds", outcomeMessage, elapsedTime);
        }
        return super.getWinnerText(elapsedTime);
    }

    @Override
    public String getPlayerStatusHUD(Vehicle player) {
        int bustPct = (int) ((player.getBustProgress() / 3.0) * 100);
        return String.format("Lap: %d/%d  |  CP: %d/4  |  Bust Risk: %d%%  |  Cops: %d",
                player.getCurrentLap(), getTotalLaps(), player.getCurrentCheckpointIndex(), bustPct, policeCars.size());
    }

    public List<PoliceCar> getPoliceCars() {
        return policeCars;
    }
}
