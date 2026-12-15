package com.mario.world;

import com.mario.model.Player;

/**
 * Encapsulation:
 * Side-scrolling camera that smoothly tracks Mario and clamps within level boundaries.
 */
public class Camera {
    private double x;
    private final int viewportWidth;
    private final int worldWidth;

    public Camera(int viewportWidth, int worldWidth) {
        this.viewportWidth = viewportWidth;
        this.worldWidth = Math.max(viewportWidth, worldWidth);
        this.x = 0;
    }

    public double getX() {
        return x;
    }

    public void update(Player player, double dt) {
        double targetX = player.getX() - viewportWidth * 0.38;
        double maxScroll = Math.max(0, worldWidth - viewportWidth);
        targetX = Math.max(0, Math.min(targetX, maxScroll));
        // Smooth follow
        x += (targetX - x) * Math.min(1.0, dt * 8.0);
    }

    public void reset() {
        this.x = 0;
    }
}
