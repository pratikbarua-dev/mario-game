package com.mario.model.enemies;

import com.mario.model.Player;
import com.mario.world.Level;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Inheritance & Polymorphism:
 * Koopa Troopa enemy — when stomped, retracts into a shell; kicking the shell sends it sliding
 * across the level and defeating other enemies!
 */
public class Koopa extends Enemy {
    private enum State {
        WALKING,
        SHELL_IDLE,
        SHELL_SLIDING
    }

    private State state = State.WALKING;
    private static final double SHELL_SPEED = 360.0;

    public Koopa(double x, double y) {
        super(x, y, 34, 44, 65.0);
    }

    @Override
    public boolean isHarmfulToPlayer() {
        return isAlive() && state != State.SHELL_IDLE;
    }

    @Override
    public boolean isSlidingShell() {
        return state == State.SHELL_SLIDING;
    }

    @Override
    public void update(double dt) {
        advanceAnim(dt * 7.0);
        applyGravity(dt);
    }

    @Override
    public void onStomp(Player player, Level level) {
        player.bounceOffEnemy();
        level.getSoundManager().playStomp();

        if (state == State.WALKING) {
            state = State.SHELL_IDLE;
            setVx(0);
            setY(getY() + 14);
            setHeight(30);
            player.addScore(150, "+150", level);
        } else if (state == State.SHELL_IDLE) {
            kickShell(player);
            player.addScore(200, "KICK!", level);
        } else {
            state = State.SHELL_IDLE;
            setVx(0);
        }
    }

    @Override
    public void onSideCollision(Player player, Level level) {
        if (state == State.SHELL_IDLE) {
            kickShell(player);
            level.getSoundManager().playStomp();
        } else {
            super.onSideCollision(player, level);
        }
    }

    private void kickShell(Player player) {
        state = State.SHELL_SLIDING;
        boolean kickRight = (player.getX() + player.getWidth() / 2.0) < (getX() + getWidth() / 2.0);
        setVx(kickRight ? SHELL_SPEED : -SHELL_SPEED);
        setFacingRight(kickRight);
        // Nudge shell slightly away from player to avoid immediate self-hit
        setX(getX() + (kickRight ? 10 : -10));
    }

    @Override
    public void render(Graphics2D g) {
        if (!isActive()) return;
        int x = (int) getX();
        int y = (int) getY();
        int w = getWidth();
        int h = getHeight();

        if (state != State.WALKING) {
            // Green turtle shell
            g.setColor(new Color(32, 168, 52));
            g.fillRoundRect(x + 2, y + 4, w - 4, h - 6, 14, 14);
            g.setColor(new Color(245, 236, 198));
            g.fillRect(x + 4, y + h - 8, w - 8, 5);
            g.setColor(new Color(16, 94, 28));
            g.drawRoundRect(x + 2, y + 4, w - 4, h - 6, 14, 14);
            g.drawOval(x + 9, y + 9, w - 18, 10);
            return;
        }

        int step = ((int) getAnimTime()) % 2;

        // Head
        int headX = isFacingRight() ? x + w - 16 : x + 2;
        g.setColor(new Color(248, 208, 72));
        g.fillOval(headX, y + 2, 14, 16);
        g.setColor(Color.BLACK);
        g.fillOval(isFacingRight() ? headX + 8 : headX + 3, y + 6, 3, 4);

        // Shell on back
        g.setColor(new Color(34, 168, 56));
        g.fillOval(x + 5, y + 12, w - 10, 22);
        g.setColor(new Color(18, 98, 30));
        g.drawOval(x + 5, y + 12, w - 10, 22);

        // Belly & Feet
        g.setColor(new Color(248, 220, 128));
        g.fillOval(x + 6 + step * 2, y + h - 10, 10, 10);
        g.fillOval(x + w - 16 - step * 2, y + h - 10, 10, 10);
    }
}
