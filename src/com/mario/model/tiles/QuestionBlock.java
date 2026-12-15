package com.mario.model.tiles;

import com.mario.model.Player;
import com.mario.model.collectibles.SuperMushroom;
import com.mario.world.Level;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/**
 * Inheritance & Polymorphism:
 * QuestionBlock spawns either a Coin or a SuperMushroom when hit from below, then becomes empty.
 */
public class QuestionBlock extends Tile {
    public enum RewardType {
        COIN,
        MUSHROOM
    }

    private final RewardType rewardType;
    private boolean used = false;
    private double animTimer = 0;

    public QuestionBlock(double x, double y, RewardType rewardType) {
        super(x, y);
        this.rewardType = rewardType;
    }

    public boolean isUsed() {
        return used;
    }

    @Override
    public void update(double dt) {
        super.update(dt);
        animTimer += dt * 4.0;
    }

    @Override
    public void onHitFromBelow(Player player, Level level) {
        if (used) {
            level.getSoundManager().playBump();
            return;
        }
        used = true;
        triggerBump();

        if (rewardType == RewardType.MUSHROOM) {
            SuperMushroom mushroom = new SuperMushroom(getX() + 4, getY() - 34);
            level.addCollectible(mushroom);
            level.getSoundManager().playPowerUpSpawn();
        } else {
            player.collectCoin();
            level.spawnFloatingText(getX() + 8, getY() - 12, "+100", new Color(255, 232, 82));
            level.spawnCoinBurst(getX() + getWidth() / 2.0, getY() - 8);
            level.getSoundManager().playCoin();
        }
    }

    @Override
    public void render(Graphics2D g) {
        int x = (int) getX();
        int y = (int) (getY() + getBumpOffset());
        int w = getWidth();
        int h = getHeight();

        if (used) {
            g.setColor(new Color(128, 96, 68));
            g.fillRect(x, y, w, h);
            g.setColor(new Color(72, 50, 34));
            g.drawRect(x, y, w - 1, h - 1);
            // Rivets
            g.fillRect(x + 4, y + 4, 4, 4);
            g.fillRect(x + w - 8, y + 4, 4, 4);
            g.fillRect(x + 4, y + h - 8, 4, 4);
            g.fillRect(x + w - 8, y + h - 8, 4, 4);
            return;
        }

        int pulse = (int) (Math.sin(animTimer) * 18);
        Color gold = new Color(245, Math.max(150, Math.min(220, 185 + pulse)), 32);
        g.setColor(gold);
        g.fillRect(x, y, w, h);

        g.setColor(new Color(255, 236, 130));
        g.fillRect(x + 2, y + 2, w - 4, 4);

        g.setColor(new Color(148, 86, 12));
        g.drawRect(x, y, w - 1, h - 1);

        // Question mark
        g.setFont(new Font("Monospaced", Font.BOLD, 24));
        g.setColor(new Color(132, 68, 8));
        g.drawString("?", x + 13, y + 29);
        g.setColor(Color.WHITE);
        g.drawString("?", x + 12, y + 28);
    }
}
