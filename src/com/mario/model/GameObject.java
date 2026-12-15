package com.mario.model;

import com.mario.interfaces.Collidable;
import com.mario.interfaces.Renderable;
import com.mario.interfaces.Updatable;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Abstraction & Encapsulation:
 * Abstract base class for every object in the game world.
 * Position, dimensions, and active state are encapsulated with protected/public accessors.
 */
public abstract class GameObject implements Updatable, Renderable, Collidable {
    private double x;
    private double y;
    private int width;
    private int height;
    private boolean active = true;

    public GameObject(double x, double y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = Math.max(1, width);
        this.height = Math.max(1, height);
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    protected void setWidth(int width) {
        this.width = Math.max(1, width);
    }

    public int getHeight() {
        return height;
    }

    protected void setHeight(int height) {
        this.height = Math.max(1, height);
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public Rectangle getBounds() {
        return new Rectangle((int) Math.round(x), (int) Math.round(y), width, height);
    }

    @Override
    public boolean isSolid() {
        return false;
    }

    @Override
    public abstract void update(double dt);

    @Override
    public abstract void render(Graphics2D g);
}
