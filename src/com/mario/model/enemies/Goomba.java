package com.mario.model.enemies;

import com.mario.model.Player;
import com.mario.world.Level;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Inheritance & Polymorphism:
 * Classic Goomba enemy — patrols horizontally and flattens briefly when stomped.
 */
public class Goomba extends Enemy {
    private boolean squashed = false;
    private double squashTimer = 0.4;

    public Goomba(double x, double y) {
        super(x, y, 34, 34, 72.0);
    }

    @Override
    public boolean isHarmfulToPlayer() {
        return isAlive() && !squashed;
    }

    @Override
    public void update(double dt) {
        if (squashed) {
            squashTimer -= dt;
            if (squashTimer <= 0) {
                setActive(false);
            }
            return;
        }
        advanceAnim(dt * 8.0);
        applyGravity(dt);
    }

    @Override
    public void onStomp(Player player, Level level) {
        if (squashed) return;
        squashed = true;
        setAlive(false);
        setVx(0);
        setVy(0);
        player.bounceOffEnemy();
        player.addScore(100, "+100", level);
        level.getSoundManager().playStomp();
    }

    @Override
    public void render(Graphics2D g) {
        if (!isActive()) return;
        int x = (int) getX();
        int y = (int) getY();
        int w = getWidth();
        int h = getHeight();

        if (squashed) {
            g.setColor(new Color(148, 76, 32));
            g.fillOval(x, y + h - 14, w, 12);
            g.setColor(Color.BLACK);
            g.drawOval(x, y + h - 14, w, 12);
            return;
        }

        int step = ((int) getAnimTime()) % 2;

        // Mushroom cap
        g.setColor(new Color(156, 78, 30));
        g.fillArc(x, y, w, h - 6, 0, 180);
        g.fillRoundRect(x + 2, y + 10, w - 4, 14, 8, 8);

        // Stem / body
        g.setColor(new Color(242, 206, 158));
        g.fillRoundRect(x + 7, y + 19, w - 14, 10, 6, 6);

        // Angry eyes
        g.setColor(Color.WHITE);
        g.fillOval(x + 7, y + 10, 7, 8);
        g.fillOval(x + w - 14, y + 10, 7, 8);
        g.setColor(Color.BLACK);
        g.fillOval(x + 9, y + 13, 3, 4);
        g.fillOval(x + w - 12, y + 13, 3, 4);
        g.drawLine(x + 6, y + 9, x + 15, y + 12);
        g.drawLine(x + w - 6, y + 9, x + w - 15, y + 12);

        // Feet
        g.setColor(new Color(48, 28, 16));
        g.fillOval(x + 4 + step * 3, y + h - 8, 11, 8);
        g.fillOval(x + w - 15 - step * 3, y + h - 8, 11, 8);
    }
}
