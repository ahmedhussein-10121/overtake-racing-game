# Overtake Racing (`TopDownRacingGame_NetBeans`)

A 2-player local split-screen top-down racing game built with **Java 17** and **JavaFX** in **Apache NetBeans**.

## Screenshots

### Main Menu
![Overtake Racing Main Menu](screenshots/menu.png)

### Split-Screen Gameplay
![Overtake Racing Gameplay](screenshots/gameplay.png)

## Game Modes
- **Normal Race:** Head-to-head checkpoint racing across customizable lap counts (1, 3, or 5 laps) on two tracks (*Grand Metro Circuit* and *Neon Night City*).
- **Police Pursuit:** Race while evading patrolling AI police cars that chase nearby players and try to bust them.
- **Zombie Survival:** Endless survival mode with escalating zombie waves (*Walker*, *Sprinter*, *Toxic*), vehicle health, and repair pickups—no fixed lap cap!

## Features
- **3 Playable Vehicles** with distinct stats, mass, and collision physics:
  - *GT Sports* (`Apex GT Sports` — highest top speed, twin-stripe supercar, spins on hard impact)
  - *Armored Truck* (`Titan Armored Truck` — heavy ramming rig, shrugs off barriers and zombie hordes)
  - *Viper Superbike* (fast launch & agile cornering)
- **Player-to-Player Collisions:** Mass-based knockback, momentum transfer, and steering deflection when cars bump into each other.
- **Track Objects:** Boost pads, obstacles, repair pickups, and oil spills (true drift/slide momentum without getting stuck in place).
- **Split-Screen HUD & Pause Menu:** Live speed, lap/checkpoint progress, directional target arrow, and `ESC` pause overlay.

## Controls
| Action | Player 1 | Player 2 |
| :--- | :---: | :---: |
| Accelerate | `W` | `↑` (Up Arrow) |
| Brake / Reverse | `S` | `↓` (Down Arrow) |
| Steer Left / Right | `A` / `D` | `←` / `→` |
| Pause / Resume | `ESC` | `ESC` |

## Prerequisites
- **JDK:** JDK 17 or newer
- **JavaFX SDK:** JavaFX SDK 17.0.21 *(not included in this repository)*

## How to Run in Apache NetBeans
1. Clone this repository using GitHub Desktop (or `git clone`).
2. Open **Apache NetBeans** → **File → Open Project...** → select `TopDownRacingGame_NetBeans`.
3. Right-click the project → **Properties → Libraries**.
4. Add the following JARs from your local JavaFX SDK `lib` folder:
   - `javafx.base.jar`
   - `javafx.controls.jar`
   - `javafx.graphics.jar`
5. Go to **Properties → Run** and set **VM Options** to:
   ```text
   --module-path "PATH_TO_YOUR/javafx-sdk-17.0.21/lib" --add-modules javafx.controls
   ```
6. Press **F6** to run the project.

*(Note: Do not commit local changes to `nbproject/project.properties` so each teammate's JavaFX path stays local.)*

## Team Members & Responsibilities
| Name | Role / Branch | Assigned Files & Work |
| :--- | :--- | :--- |
| **Ahmed** *(Team Leader)* | `main` | Repository setup, `.gitignore`, `README.md`, `Main.java`, `GameController.java` |
| **Alfeky** | `feature-vehicles` | `Vehicle.java`, `SportsCar.java`, `Truck.java`, `Bike.java` (vehicle physics & car-to-car collisions) |
| **Moaz** | `feature-track-objects` | `Track.java`, `Checkpoint.java`, `TrackObject.java`, `Boost.java`, `Obstacle.java`, `OilSpill.java`, `RepairPickup.java` |
| **Ziad** | `feature-police-mode` | `PoliceCar.java`, `PolicePursuitMode.java` (AI patrol, chase & bust mechanics) |
| **Youssef** | `feature-zombie-mode` | `Zombie.java`, `ZombieSurvivalMode.java`, `NormalRaceMode.java`, `GameMode.java` (endless zombie waves & race modes) |
| **Abdo** | `feature-ui-view` | `MenuView.java`, `SplitScreenRenderer.java` (menu UI, split-screen rendering & HUD) |
