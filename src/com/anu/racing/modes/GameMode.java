package com.anu.racing.modes;

import com.anu.racing.model.Track;
import com.anu.racing.model.Vehicle;

public interface GameMode {
    String getModeName();
    void init(Track track, Vehicle p1, Vehicle p2, int totalLaps);
    void update(double dt, Track track, Vehicle p1, Vehicle p2);
    boolean isGameOver();
    String getWinnerText(double elapsedTime);
    String getPlayerStatusHUD(Vehicle player);
}
