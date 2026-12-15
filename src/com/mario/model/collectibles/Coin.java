package com.mario.model.collectibles;

import com.mario.model.Player;
import com.mario.world.Level;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Inheritance & Polymorphism:
 * Spinning gold coin collectible.
 */
public class Coin extends Collectible {
    private double spinTimer = 0;

    public Coin(double x, double y) {
        super(x, y, 22, 26);
    }

    @Override
    public void update(double dt) {
        spinTimer += dt * 6.0;
    }

    @Override
    public void onCollect(Player player, Level level) {
        if (!isActive()) return;
        setActive(false);
        player.collectCoin();
        level.spawnFloatingText(getX(), getY() - 8, "+100", new Color(255, 232, 82));
        level.getSoundManager().playCoin();
    }

    @Override
    public void render(Graphics2D g) {
        if (!isActive()) return;
        double scaleX = Math.max(0.25, Math.abs(Math.cos(spinTimer)));
        int drawW = Math.max(4, (int) (getWidth() * scaleX));
        int drawX = (int) getX() + (getWidth() - drawW) / 2;
        int drawY = (int) getY() + (int) (Math.sin(spinTimer) * 2);

        g.setColor(new Color(255, 210, 28));
        g.fillOval(drawX, drawY, drawW, getHeight());
        g.setColor(new Color(255, 245, 165));
        if (drawW > 8) {
            g.fillRect(drawX + drawW / 2 - 2, drawY + 5, 4, getHeight() - 10);
        }
        g.setColor(new Color(172, 114, 10));
        g.drawOval(drawX, drawY, drawW, getHeight());
    }
}
