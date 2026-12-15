# Super Mario OOP — Core Java & Java Swing

A playable 2D side-scrolling Mario-style platformer built purely with **Core Java** and **Java Swing** (zero external libraries or image assets), architected to cleanly demonstrate all **4 Pillars of Object-Oriented Programming**.

## How the 4 Pillars of OOP Are Implemented

| OOP Pillar | Where It Is Implemented | Explanation |
|---|---|---|
| **Encapsulation** | `GameObject`, `Entity`, `Player`, `Camera`, `Level`, `SoundManager` | All fields (position, velocity, lives, score, coins, invulnerability timer, camera scroll, mute state) are `private` and exposed only via controlled getters/setters and domain methods (`jump()`, `takeDamage()`, `powerUp()`, `collectCoin()`). |
| **Abstraction** | `Updatable`, `Renderable`, `Collidable`, `Damageable` interfaces; `GameObject`, `Entity`, `Enemy`, `Tile`, `Collectible` abstract classes | High-level contracts define *what* game objects can do (`update(dt)`, `render(g)`, `onStomp(...)`, `onHitFromBelow(...)`, `onCollect(...)`) while hiding concrete implementation details. |
| **Inheritance** | `GameObject` → `Entity` → `Player` / `Enemy` (`Goomba`, `Koopa`); `GameObject` → `Tile` (`GroundTile`, `BrickTile`, `QuestionBlock`, `PipeTile`, `FlagpoleTile`); `GameObject` → `Collectible` (`Coin`, `SuperMushroom`) | Subclasses inherit shared coordinates, bounding boxes, gravity, and lifecycle management from their parent classes and specialize behavior. |
| **Polymorphism** | **Runtime (Method Overriding):** `Level` stores `List<Tile>`, `List<Enemy>`, `List<Collectible>`, and `List<GameObject>` and dispatches `update()`, `render()`, `onHitFromBelow()`, `onStomp()`, and `onCollect()` dynamically.<br>**Compile-time (Method Overloading):** `Player.addScore(int)` and `Player.addScore(int, String, Level)`; overloaded `Tile` constructors. | Adding a new enemy, tile, or power-up requires zero changes to the rendering or collision loops in `Level`. |

## Features
- **2 Complete Stages**: World 1-1 (Grassland) and World 1-2 (Underground Cavern)
- **Classic Mario Mechanics**:
  - Variable-height jumping, coyote time, acceleration/friction, and Sprint (`SHIFT`)
  - `?` Question Blocks that pop out Coins or a **Super Mushroom**
  - **Super Mario** power-up: grows taller, can shatter `BrickTile` blocks, and absorbs 1 extra hit
  - **Goomba** (squashes when stomped) and **Koopa Troopa** (retracts into a kickable sliding shell that defeats other enemies)
  - Flagpole goal, floating score popups, brick-shatter particles, parallax clouds & hills, and synthesized retro SFX via `javax.sound.sampled`

## Controls
- **Move**: `Arrow Keys` or `A` / `D`
- **Jump**: `SPACE` / `W` / `UP`
- **Sprint**: `SHIFT`
- **Pause**: `P` or `ESC`
- **Mute SFX**: `M`
- **Restart**: `R`

## How to Compile & Run
```bash
cd /home/p4b/mario-game
chmod +x run.sh
./run.sh
```
Or manually:
```bash
cd /home/p4b/mario-game
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out com.mario.Main
```
