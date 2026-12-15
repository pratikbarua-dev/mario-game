package com.mario.model;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/**
 * Visual feedback object for floating score popups (e.g. "+100", "1UP", "SUPER!").
 */
public class FloatingText extends GameObject {
    private final String text;
    private final Color color;
    private double lifetime = 0.85;

    public FloatingText(double x, double y, String text, Color color) {
        super(x, y, 40, 16);
        this.text = text;
        this.color = color;
    }

    @Override
    public void update(double dt) {
        setY(getY() - 48 * dt);
        lifetime -= dt;
        if (lifetime <= 0) {
            setActive(false);
        }
    }

    @Override
    public void render(Graphics2D g) {
        if (!isActive()) return;
        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        g.setColor(Color.BLACK);
        g.drawString(text, (int) getX() + 1, (int) getY() + 1);
        g.setColor(color);
        g.drawString(text, (int) getX(), (int) getY());
    }
}
