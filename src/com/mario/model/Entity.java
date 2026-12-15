package com.mario.model;

import com.mario.interfaces.Damageable;

/**
 * Inheritance & Abstraction:
 * Base class for dynamic, physics-driven entities (Player, Enemies).
 * Encapsulates velocity, gravity, facing direction, and alive state.
 */
public abstract class Entity extends GameObject implements Damageable {
    public static final double GRAVITY = 1550.0;
    public static final double MAX_FALL_SPEED = 780.0;

    private double vx;
    private double vy;
    private boolean onGround;
    private boolean facingRight = true;
    private boolean alive = true;

    public Entity(double x, double y, int width, int height) {
        super(x, y, width, height);
    }

    public double getVx() {
        return vx;
    }

    public void setVx(double vx) {
        this.vx = vx;
    }

    public double getVy() {
        return vy;
    }

    public void setVy(double vy) {
        this.vy = vy;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public void setFacingRight(boolean facingRight) {
        this.facingRight = facingRight;
    }

    @Override
    public boolean isAlive() {
        return alive;
    }

    protected void setAlive(boolean alive) {
        this.alive = alive;
    }

    protected void applyGravity(double dt) {
        vy = Math.min(vy + GRAVITY * dt, MAX_FALL_SPEED);
    }
}
