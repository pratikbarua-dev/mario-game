package com.mario.model;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Simple physics particle for brick shatters and coin bursts.
 */
public class Particle extends GameObject {
    private double vx;
    private double vy;
    private double lifetime;
    private final Color color;

    public Particle(double x, double y, double vx, double vy, int size, Color color, double lifetime) {
        super(x, y, size, size);
        this.vx = vx;
        this.vy = vy;
        this.color = color;
        this.lifetime = lifetime;
    }

    @Override
    public void update(double dt) {
        vy += Entity.GRAVITY * 0.85 * dt;
        setX(getX() + vx * dt);
        setY(getY() + vy * dt);
        lifetime -= dt;
        if (lifetime <= 0) {
            setActive(false);
        }
    }

    @Override
    public void render(Graphics2D g) {
        if (!isActive()) return;
        g.setColor(color);
        g.fillRect((int) getX(), (int) getY(), getWidth(), getHeight());
        g.setColor(Color.BLACK);
        g.drawRect((int) getX(), (int) getY(), getWidth(), getHeight());
    }
}
