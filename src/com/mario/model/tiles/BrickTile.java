package com.mario.model.tiles;

import com.mario.model.Player;
import com.mario.world.Level;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Inheritance & Polymorphism:
 * BrickTile bumps when hit by Small Mario and shatters when hit by Super Mario.
 */
public class BrickTile extends Tile {
    private final boolean underground;

    public BrickTile(double x, double y, boolean underground) {
        super(x, y);
        this.underground = underground;
    }

    @Override
    public void onHitFromBelow(Player player, Level level) {
        if (player.isSuperMario()) {
            setActive(false);
            player.addScore(50);
            level.spawnBrickParticles(getX() + getWidth() / 2.0, getY() + getHeight() / 2.0,
                    underground ? new Color(72, 128, 178) : new Color(188, 86, 42));
            level.getSoundManager().playBreak();
        } else {
            triggerBump();
            level.getSoundManager().playBump();
        }
    }

    @Override
    public void render(Graphics2D g) {
        if (!isActive()) return;
        int x = (int) getX();
        int y = (int) (getY() + getBumpOffset());
        int w = getWidth();
        int h = getHeight();

        Color brick = underground ? new Color(62, 114, 162) : new Color(188, 86, 42);
        Color mortar = underground ? new Color(24, 48, 72) : new Color(96, 38, 16);
        Color highlight = underground ? new Color(110, 162, 206) : new Color(224, 124, 72);

        g.setColor(brick);
        g.fillRect(x, y, w, h);

        g.setColor(highlight);
        g.fillRect(x + 2, y + 2, w - 4, 3);

        g.setColor(mortar);
        g.drawRect(x, y, w - 1, h - 1);
        g.drawLine(x, y + h / 2, x + w, y + h / 2);
        g.drawLine(x + w / 2, y, x + w / 2, y + h / 2);
        g.drawLine(x + w / 4, y + h / 2, x + w / 4, y + h);
        g.drawLine(x + 3 * w / 4, y + h / 2, x + 3 * w / 4, y + h);
    }
}
