package com.mario.model.enemies;

import com.mario.model.Entity;
import com.mario.model.Player;
import com.mario.world.Level;

/**
 * Abstraction & Inheritance:
 * Abstract base class for all enemy types.
 * Subclasses implement their own stomp behavior and visual style.
 */
public abstract class Enemy extends Entity {
    private double walkSpeed;
    private double animTime = 0;

    public Enemy(double x, double y, int width, int height, double walkSpeed) {
        super(x, y, width, height);
        this.walkSpeed = walkSpeed;
        setVx(-walkSpeed);
        setFacingRight(false);
    }

    public double getWalkSpeed() {
        return walkSpeed;
    }

    protected void setWalkSpeed(double walkSpeed) {
        this.walkSpeed = walkSpeed;
    }

    protected double getAnimTime() {
        return animTime;
    }

    protected void advanceAnim(double dt) {
        animTime += dt;
    }

    public void reverseDirection() {
        setVx(-getVx());
        setFacingRight(getVx() > 0);
    }

    public boolean isHarmfulToPlayer() {
        return isAlive();
    }

    public boolean isSlidingShell() {
        return false;
    }

    /**
     * Polymorphic hook called when Mario lands on top of this enemy.
     */
    public abstract void onStomp(Player player, Level level);

    /**
     * Polymorphic hook called when Mario touches this enemy from the side.
     */
    public void onSideCollision(Player player, Level level) {
        if (isHarmfulToPlayer()) {
            player.takeDamage();
        }
    }

    @Override
    public void takeDamage() {
        setAlive(false);
        setActive(false);
    }
}
