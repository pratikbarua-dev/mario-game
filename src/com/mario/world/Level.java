package com.mario.world;

import com.mario.audio.SoundManager;
import com.mario.model.FloatingText;
import com.mario.model.GameObject;
import com.mario.model.Particle;
import com.mario.model.Player;
import com.mario.model.collectibles.Collectible;
import com.mario.model.collectibles.SuperMushroom;
import com.mario.model.enemies.Enemy;
import com.mario.model.tiles.FlagpoleTile;
import com.mario.model.tiles.Tile;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Runtime Polymorphism & Encapsulation:
 * Manages all GameObjects in a stage using polymorphic collections (Tile, Enemy, Collectible, GameObject).
 * Handles physics resolution, tile collisions, enemy stomps, shell interactions, and stage completion.
 */
public class Level {
    private final String worldName;
    private final boolean underground;
    private final int width;
    private final int height;
    private final double spawnX;
    private final double spawnY;

    private final List<Tile> tiles = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Collectible> collectibles = new ArrayList<>();
    private final List<GameObject> effects = new ArrayList<>();
    private FlagpoleTile flagpole;
    private boolean cleared = false;

    private final SoundManager soundManager;

    public Level(String worldName, boolean underground, int width, int height,
                 double spawnX, double spawnY, SoundManager soundManager) {
        this.worldName = worldName;
        this.underground = underground;
        this.width = width;
        this.height = height;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.soundManager = soundManager;
    }

    public String getWorldName() {
        return worldName;
    }

    public boolean isUnderground() {
        return underground;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public double getSpawnX() {
        return spawnX;
    }

    public double getSpawnY() {
        return spawnY;
    }

    public boolean isCleared() {
        return cleared;
    }

    public SoundManager getSoundManager() {
        return soundManager;
    }

    public void addTile(Tile tile) {
        tiles.add(tile);
        if (tile instanceof FlagpoleTile fp) {
            this.flagpole = fp;
        }
    }

    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    public void addCollectible(Collectible collectible) {
        collectibles.add(collectible);
    }

    public void spawnFloatingText(double x, double y, String text, Color color) {
        effects.add(new FloatingText(x, y, text, color));
    }

    public void spawnBrickParticles(double cx, double cy, Color color) {
        effects.add(new Particle(cx - 8, cy - 8, -120, -340, 10, color, 0.7));
        effects.add(new Particle(cx + 4, cy - 8, 120, -340, 10, color, 0.7));
        effects.add(new Particle(cx - 8, cy + 4, -90, -210, 9, color, 0.7));
        effects.add(new Particle(cx + 4, cy + 4, 90, -210, 9, color, 0.7));
    }

    public void spawnCoinBurst(double cx, double cy) {
        Color gold = new Color(255, 224, 62);
        effects.add(new Particle(cx - 4, cy, -60, -240, 6, gold, 0.45));
        effects.add(new Particle(cx + 4, cy, 60, -240, 6, gold, 0.45));
        effects.add(new Particle(cx, cy - 4, 0, -290, 6, Color.WHITE, 0.45));
    }

    public void update(Player player, double dt) {
        // Polymorphic update across tiles
        for (Tile tile : tiles) {
            if (tile.isActive()) {
                tile.update(dt);
            }
        }

        // Update player physics and resolve collisions against solid tiles
        if (player.isAlive()) {
            player.update(dt);
            moveAndCollidePlayer(player, dt);
        }

        // Update enemies & resolve enemy physics + player-enemy collisions
        for (Enemy enemy : enemies) {
            if (!enemy.isActive()) continue;
            enemy.update(dt);
            if (enemy.isAlive()) {
                moveAndCollideEnemy(enemy, dt);
            }
        }

        // Sliding Koopa shells defeat other enemies
        for (Enemy shell : enemies) {
            if (!shell.isActive() || !shell.isSlidingShell()) continue;
            Rectangle shellBounds = shell.getBounds();
            for (Enemy other : enemies) {
                if (other == shell || !other.isActive() || !other.isAlive()) continue;
                if (shellBounds.intersects(other.getBounds())) {
                    other.takeDamage();
                    player.addScore(200, "+200", this);
                    soundManager.playStomp();
                }
            }
        }

        // Player vs Enemies (polymorphic dispatch: onStomp / onSideCollision)
        if (player.isAlive()) {
            Rectangle pBounds = player.getBounds();
            for (Enemy enemy : enemies) {
                if (!enemy.isActive() || !enemy.isAlive()) continue;
                Rectangle eBounds = enemy.getBounds();
                if (pBounds.intersects(eBounds)) {
                    boolean fallingOntoEnemy = player.getVy() > 0 &&
                            (pBounds.y + pBounds.height - player.getVy() * dt) <= eBounds.y + 18;
                    if (fallingOntoEnemy) {
                        enemy.onStomp(player, this);
                    } else {
                        boolean wasSuper = player.isSuperMario();
                        int prevLives = player.getLives();
                        enemy.onSideCollision(player, this);
                        if (wasSuper && !player.isSuperMario()) {
                            soundManager.playHurt();
                        } else if (player.getLives() < prevLives) {
                            soundManager.playHurt();
                        }
                    }
                    pBounds = player.getBounds();
                }
            }
        }

        // Update collectibles (and physics for SuperMushroom)
        for (Collectible item : collectibles) {
            if (!item.isActive()) continue;
            item.update(dt);
            if (item instanceof SuperMushroom mushroom) {
                moveAndCollideMushroom(mushroom, dt);
            }
            if (player.isAlive() && player.getBounds().intersects(item.getBounds())) {
                // Polymorphic collection
                item.onCollect(player, this);
            }
        }

        // Check flagpole goal
        if (player.isAlive() && flagpole != null && !cleared &&
                player.getBounds().intersects(flagpole.getBounds())) {
            cleared = true;
            flagpole.trigger();
            player.addScore(1000, "STAGE CLEAR!", this);
            soundManager.playStageClear();
        }

        // Pit fall check
        if (player.isAlive() && player.getY() > height + 80) {
            player.loseLife();
            soundManager.playHurt();
        }

        // Update visual effects
        for (GameObject fx : effects) {
            fx.update(dt);
        }

        // Cleanup inactive objects
        cleanupInactive(tiles);
        cleanupInactive(enemies);
        cleanupInactive(collectibles);
        cleanupInactive(effects);
    }

    private void moveAndCollidePlayer(Player player, double dt) {
        // Horizontal movement
        player.setX(player.getX() + player.getVx() * dt);
        if (player.getX() < 0) {
            player.setX(0);
            player.setVx(0);
        } else if (player.getX() + player.getWidth() > width) {
            player.setX(width - player.getWidth());
            player.setVx(0);
        }

        Rectangle pBounds = player.getBounds();
        for (Tile tile : tiles) {
            if (!tile.isActive() || !tile.isSolid()) continue;
            Rectangle tBounds = tile.getBounds();
            if (pBounds.intersects(tBounds)) {
                if (player.getVx() > 0) {
                    player.setX(tBounds.x - player.getWidth());
                } else if (player.getVx() < 0) {
                    player.setX(tBounds.x + tBounds.width);
                }
                player.setVx(0);
                pBounds = player.getBounds();
            }
        }

        // Vertical movement
        player.setY(player.getY() + player.getVy() * dt);
        player.setOnGround(false);
        pBounds = player.getBounds();

        for (Tile tile : tiles) {
            if (!tile.isActive() || !tile.isSolid()) continue;
            Rectangle tBounds = tile.getBounds();
            if (pBounds.intersects(tBounds)) {
                if (player.getVy() > 0) {
                    player.setY(tBounds.y - player.getHeight());
                    player.setVy(0);
                    player.setOnGround(true);
                } else if (player.getVy() < 0) {
                    player.setY(tBounds.y + tBounds.height);
                    player.setVy(0);
                    // Polymorphic dispatch on tile hit from below!
                    tile.onHitFromBelow(player, this);
                }
                pBounds = player.getBounds();
            }
        }
    }

    private void moveAndCollideEnemy(Enemy enemy, double dt) {
        enemy.setX(enemy.getX() + enemy.getVx() * dt);
        if (enemy.getX() < 0 || enemy.getX() + enemy.getWidth() > width) {
            enemy.reverseDirection();
        }

        Rectangle eBounds = enemy.getBounds();
        for (Tile tile : tiles) {
            if (!tile.isActive() || !tile.isSolid()) continue;
            Rectangle tBounds = tile.getBounds();
            if (eBounds.intersects(tBounds)) {
                if (enemy.getVx() > 0) {
                    enemy.setX(tBounds.x - enemy.getWidth());
                } else if (enemy.getVx() < 0) {
                    enemy.setX(tBounds.x + tBounds.width);
                }
                enemy.reverseDirection();
                eBounds = enemy.getBounds();
            }
        }

        enemy.setY(enemy.getY() + enemy.getVy() * dt);
        enemy.setOnGround(false);
        eBounds = enemy.getBounds();
        for (Tile tile : tiles) {
            if (!tile.isActive() || !tile.isSolid()) continue;
            Rectangle tBounds = tile.getBounds();
            if (eBounds.intersects(tBounds)) {
                if (enemy.getVy() > 0) {
                    enemy.setY(tBounds.y - enemy.getHeight());
                    enemy.setVy(0);
                    enemy.setOnGround(true);
                } else if (enemy.getVy() < 0) {
                    enemy.setY(tBounds.y + tBounds.height);
                    enemy.setVy(0);
                }
                eBounds = enemy.getBounds();
            }
        }

        if (enemy.getY() > height + 100) {
            enemy.setActive(false);
        }
    }

    private void moveAndCollideMushroom(SuperMushroom mushroom, double dt) {
        mushroom.setX(mushroom.getX() + mushroom.getVx() * dt);
        Rectangle mBounds = mushroom.getBounds();
        for (Tile tile : tiles) {
            if (!tile.isActive() || !tile.isSolid()) continue;
            Rectangle tBounds = tile.getBounds();
            if (mBounds.intersects(tBounds)) {
                if (mushroom.getVx() > 0) {
                    mushroom.setX(tBounds.x - mushroom.getWidth());
                } else {
                    mushroom.setX(tBounds.x + tBounds.width);
                }
                mushroom.reverseDirection();
                mBounds = mushroom.getBounds();
            }
        }

        mushroom.setY(mushroom.getY() + mushroom.getVy() * dt);
        mBounds = mushroom.getBounds();
        for (Tile tile : tiles) {
            if (!tile.isActive() || !tile.isSolid()) continue;
            Rectangle tBounds = tile.getBounds();
            if (mBounds.intersects(tBounds)) {
                if (mushroom.getVy() > 0) {
                    mushroom.setY(tBounds.y - mushroom.getHeight());
                    mushroom.setVy(0);
                }
                mBounds = mushroom.getBounds();
            }
        }
    }

    private <T extends GameObject> void cleanupInactive(List<T> list) {
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            if (!it.next().isActive()) {
                it.remove();
            }
        }
    }

    /**
     * Polymorphic rendering: iterates over base references and delegates render(g) to each concrete subclass.
     */
    public void render(Graphics2D g, Player player, Camera camera, int viewWidth) {
        double camX = camera.getX();
        int leftBound = (int) camX - 100;
        int rightBound = (int) camX + viewWidth + 100;

        renderList(g, tiles, leftBound, rightBound);
        renderList(g, collectibles, leftBound, rightBound);
        renderList(g, enemies, leftBound, rightBound);
        if (player.isActive()) {
            player.render(g);
        }
        renderList(g, effects, leftBound, rightBound);
    }

    private void renderList(Graphics2D g, List<? extends GameObject> objects, int leftBound, int rightBound) {
        for (GameObject obj : objects) {
            if (obj.isActive() && obj.getX() + obj.getWidth() >= leftBound && obj.getX() <= rightBound) {
                obj.render(g);
            }
        }
    }
}
