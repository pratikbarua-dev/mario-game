package com.mario.model.collectibles;

import com.mario.model.Entity;
import com.mario.model.Player;
import com.mario.world.Level;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Inheritance & Polymorphism:
 * SuperMushroom slides across platforms and transforms Mario into Super Mario on collection.
 */
public class SuperMushroom extends Collectible {
    private double vx = 95.0;
    private double vy = 0.0;

    public SuperMushroom(double x, double y) {
        super(x, y, 32, 32);
    }

    public double getVx() {
        return vx;
    }

    public void reverseDirection() {
        vx = -vx;
    }

    public double getVy() {
        return vy;
    }

    public void setVy(double vy) {
        this.vy = vy;
    }

    @Override
    public void update(double dt) {
        vy = Math.min(vy + Entity.GRAVITY * dt, Entity.MAX_FALL_SPEED);
    }

    @Override
    public void onCollect(Player player, Level level) {
        if (!isActive()) return;
        setActive(false);
        player.powerUp();
        player.addScore(1000, "SUPER!", level);
        level.getSoundManager().playPowerUp();
    }

    @Override
    public void render(Graphics2D g) {
        if (!isActive()) return;
        int x = (int) getX();
        int y = (int) getY();
        int w = getWidth();
        int h = getHeight();

        // Stem
        g.setColor(new Color(250, 224, 178));
        g.fillRoundRect(x + 7, y + 16, w - 14, 14, 6, 6);
        g.setColor(Color.BLACK);
        g.fillOval(x + 11, y + 19, 3, 5);
        g.fillOval(x + w - 14, y + 19, 3, 5);

        // Red cap with white spots
        g.setColor(new Color(224, 34, 34));
        g.fillArc(x, y, w, h - 4, 0, 180);
        g.fillRoundRect(x + 1, y + 10, w - 2, 8, 6, 6);

        g.setColor(Color.WHITE);
        g.fillOval(x + 11, y + 3, 10, 9);
        g.fillOval(x + 3, y + 8, 6, 6);
        g.fillOval(x + w - 9, y + 8, 6, 6);
    }
}
