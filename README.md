# Super Mario OOP — Core Java & Java Swing

A playable 2D side-scrolling Mario-style platformer built purely with **Core Java (JDK 21)** and **Java Swing** — zero external libraries, frameworks, or image/audio asset files. Designed and architected to cleanly demonstrate all **4 Pillars of Object-Oriented Programming**.

---

## Features

- **2 Complete Stages**
  - **World 1-1 (Grassland):** Bright sky gradient, parallax clouds and rolling hills, question blocks, pipes, and enemies.
  - **World 1-2 (Underground Cavern):** Dark cavern atmosphere with parallax stone pillars and tighter platforming challenges.
- **Classic Mario Platforming Physics**
  - Smooth horizontal acceleration & friction, sprinting (`SHIFT`), **variable-height jumping** (release jump early for a short hop), and **coyote time** for forgiving ledge jumps.
- **Power-Ups & Collectibles**
  - **Coins:** Spinning collectibles (+100 points; every 100 coins grants an extra **1-UP** life).
  - **Super Mushroom:** Emerges from `?` blocks, slides across platforms, and upgrades Mario to **Super Mario** (grows taller, shatters brick blocks from below, and absorbs 1 extra hit with brief invulnerability frames).
- **Enemies**
  - **Goomba:** Patrols platforms and squashes flat when stomped.
  - **Koopa Troopa:** Retracts into its shell when stomped; kicking the shell sends it sliding across the stage, bouncing off walls and defeating other enemies in its path.
- **Interactive World Tiles**
  - `?` **Question Blocks** (dispense Coins or Super Mushrooms), breakable **Brick Blocks** (bump as Small Mario, shatter into particles as Super Mario), **Warp Pipes**, **Ground**, and an animated **Flagpole** goal.
- **UI, Visuals & Procedural Audio**
  - 60 FPS game loop with full state machine (`MENU`, `PLAYING`, `PAUSED`, `LEVEL_CLEAR`, `GAME_OVER`, `VICTORY`).
  - Live HUD (score, coins, world, lives, power-up status, mute state), floating score popups, and brick-shatter debris particles.
  - Real-time synthesized retro chiptune sound effects using `javax.sound.sampled` (jump, coin, stomp, bump, break, power-up, hurt, stage clear).

---

## Controls

| Action | Key(s) |
|---|---|
| Start Game (Menu) | `ENTER` or `SPACE` |
| Move Left / Right | `A` / `D` or `Left` / `Right` Arrow |
| Jump (hold for higher jump) | `SPACE`, `W`, or `Up` Arrow |
| Sprint | `SHIFT` |
| Pause / Resume | `P` or `ESC` |
| Mute / Unmute SFX | `M` |
| Restart Game | `R` (or `ENTER` on Game Over / Victory) |

---

## How the 4 Pillars of OOP Are Implemented

| OOP Pillar | Where It Is Implemented | Explanation |
|---|---|---|
| **Encapsulation** | `GameObject`, `Entity`, `Player`, `Camera`, `Level`, `SoundManager` | All fields (position, velocity, lives, score, coins, invulnerability timer, camera scroll, mute state) are `private` and exposed only via controlled getters/setters and domain methods (`jump()`, `takeDamage()`, `powerUp()`, `collectCoin()`). |
| **Abstraction** | `Updatable`, `Renderable`, `Collidable`, `Damageable` interfaces; `GameObject`, `Entity`, `Enemy`, `Tile`, `Collectible` abstract classes | High-level contracts define *what* game objects can do (`update(dt)`, `render(g)`, `onStomp(...)`, `onHitFromBelow(...)`, `onCollect(...)`) while hiding concrete implementation details. |
| **Inheritance** | `GameObject` → `Entity` → `Player`, `Enemy` (`Goomba`, `Koopa`); `GameObject` → `Tile` (`GroundTile`, `BrickTile`, `QuestionBlock`, `PipeTile`, `FlagpoleTile`); `GameObject` → `Collectible` (`Coin`, `SuperMushroom`) | Subclasses inherit shared coordinates, bounding boxes, gravity, and lifecycle management from their parent classes and specialize behavior. |
| **Polymorphism** | **Runtime (Method Overriding):** `Level` stores `List<Tile>`, `List<Enemy>`, `List<Collectible>`, and `List<GameObject>` and dispatches `update()`, `render()`, `onHitFromBelow()`, `onStomp()`, and `onCollect()` dynamically.<br>**Compile-time (Method Overloading):** `Player.addScore(int)` and `Player.addScore(int, String, Level)`; overloaded `Tile` constructors. | Adding a new enemy, tile, or power-up requires zero changes to the core rendering or collision loops in `Level`. |

---

## Class Hierarchy

```mermaid
classDiagram
    class Updatable { <<interface>> }
    class Renderable { <<interface>> }
    class Collidable { <<interface>> }
    class Damageable { <<interface>> }

    Updatable <|.. GameObject
    Renderable <|.. GameObject
    Collidable <|.. GameObject

    GameObject <|-- Entity
    Damageable <|.. Entity
    Entity <|-- Player
    Entity <|-- Enemy
    Enemy <|-- Goomba
    Enemy <|-- Koopa

    GameObject <|-- Tile
    Tile <|-- GroundTile
    Tile <|-- BrickTile
    Tile <|-- QuestionBlock
    Tile <|-- PipeTile
    Tile <|-- FlagpoleTile

    GameObject <|-- Collectible
    Collectible <|-- Coin
    Collectible <|-- SuperMushroom

    GameObject <|-- Particle
    GameObject <|-- FloatingText
```

---

## Project Structure

```text
src/com/mario/
├── Main.java                       # Application entry point
├── audio/
│   └── SoundManager.java           # Synthesized retro SFX via javax.sound.sampled
├── interfaces/
│   ├── Collidable.java             # AABB hitbox & solidity contract
│   ├── Damageable.java             # Damage & alive state contract
│   ├── Renderable.java             # Graphics2D drawing contract
│   └── Updatable.java              # Per-frame update(dt) contract
├── model/
│   ├── GameObject.java             # Abstract root for all world objects
│   ├── Entity.java                 # Abstract physics/gravity-driven character
│   ├── Player.java                 # Playable Mario (physics, power-ups, score/lives)
│   ├── Particle.java               # Debris & burst physics particles
│   ├── FloatingText.java           # Rising score/status popups
│   ├── collectibles/
│   │   ├── Collectible.java        # Abstract pickup base class
│   │   ├── Coin.java               # Spinning gold coin
│   │   └── SuperMushroom.java      # Sliding Super Mario power-up
│   ├── enemies/
│   │   ├── Enemy.java              # Abstract patrolling enemy
│   │   ├── Goomba.java             # Classic squashable Goomba
│   │   └── Koopa.java              # Koopa Troopa with kickable sliding shell
│   └── tiles/
│       ├── Tile.java               # Abstract 40x40 grid tile with bump physics
│       ├── GroundTile.java         # Grassland & underground terrain
│       ├── BrickTile.java          # Bumpable / shatterable brick block
│       ├── QuestionBlock.java      # Reward block (Coin or Super Mushroom)
│       ├── PipeTile.java           # Green warp pipe obstacle
│       └── FlagpoleTile.java       # End-of-stage goal flagpole
├── ui/
│   ├── GameWindow.java             # Main Swing JFrame
│   ├── GamePanel.java              # 60 FPS loop, input handler, parallax, HUD & overlays
│   └── GameState.java              # MENU, PLAYING, PAUSED, LEVEL_CLEAR, GAME_OVER, VICTORY
└── world/
    ├── Camera.java                 # Smooth side-scrolling viewport camera
    ├── Level.java                  # Polymorphic object manager & collision resolver
    └── LevelFactory.java           # Builds World 1-1 & 1-2 from ASCII tile maps
```

---

## Getting Started

### Prerequisites
- **Java Development Kit (JDK) 21** or newer

### Run from the Terminal

```bash
git clone https://github.com/pratikbarua-dev/mario-game.git
cd mario-game
chmod +x run.sh
./run.sh
```

Or compile and run manually:

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out com.mario.Main
```

### Open & Run in Eclipse IDE
This repository includes `.project`, `.classpath`, and `.settings/` configured for **JavaSE-21**:

1. Launch Eclipse with a workspace **outside** the cloned `mario-game` folder.
2. Go to **File → Import... → General → Existing Projects into Workspace** (or **File → Open Projects from File System...**).
3. Select the `mario-game` folder and click **Finish**.
4. Right-click `src/com/mario/Main.java` → **Run As → Java Application**.
