package com.mario.model.tiles;

import com.mario.model.GameObject;
import com.mario.model.Player;
import com.mario.world.Level;

/**
 * Abstraction & Inheritance:
 * Base class for all world tiles (ground, brick, question block, pipe, flagpole).
 * Subclasses override onHitFromBelow for polymorphic interaction when Mario headbutts a block.
 */
public abstract class Tile extends GameObject {
    public static final int TILE_SIZE = 40;

    private double bumpOffset = 0;
    private double bumpVelocity = 0;

    public Tile(double x, double y, int width, int height) {
        super(x, y, width, height);
    }

    public Tile(double x, double y) {
        this(x, y, TILE_SIZE, TILE_SIZE);
    }

    @Override
    public boolean isSolid() {
        return true;
    }

    protected double getBumpOffset() {
        return bumpOffset;
    }

    protected void triggerBump() {
        bumpOffset = -8;
        bumpVelocity = 110;
    }

    @Override
    public void update(double dt) {
        if (bumpOffset < 0 || bumpVelocity != 0) {
            bumpOffset += bumpVelocity * dt;
            if (bumpOffset >= 0) {
                bumpOffset = 0;
                bumpVelocity = 0;
            }
        }
    }

    /**
     * Polymorphic hook invoked when the player hits this tile from underneath.
     */
    public void onHitFromBelow(Player player, Level level) {
        // Default: solid tiles do nothing when hit from below.
    }
}
