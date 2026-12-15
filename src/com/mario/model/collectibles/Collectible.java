package com.mario.model.collectibles;

import com.mario.model.GameObject;
import com.mario.model.Player;
import com.mario.world.Level;

/**
 * Abstraction & Inheritance:
 * Base class for collectible items (Coins, SuperMushrooms).
 */
public abstract class Collectible extends GameObject {
    public Collectible(double x, double y, int width, int height) {
        super(x, y, width, height);
    }

    /**
     * Polymorphic hook triggered when Mario collects this item.
     */
    public abstract void onCollect(Player player, Level level);
}
