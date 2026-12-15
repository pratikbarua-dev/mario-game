package com.mario.model.tiles;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Inheritance: Goal flagpole at the end of a level. Non-solid so Mario can touch it to clear the stage.
 */
public class FlagpoleTile extends Tile {
    private boolean triggered = false;
    private double flagY;

    public FlagpoleTile(double x, double y, int height) {
        super(x, y, 28, height);
        this.flagY = y + 22;
    }

    @Override
    public boolean isSolid() {
        return false;
    }

    public boolean isTriggered() {
        return triggered;
    }

    public void trigger() {
        this.triggered = true;
    }

    @Override
    public void update(double dt) {
        if (triggered && flagY < getY() + getHeight() - 48) {
            flagY += 220 * dt;
        }
    }

    @Override
    public void render(Graphics2D g) {
        int x = (int) getX();
        int y = (int) getY();
        int h = getHeight();

        // Pole
        g.setColor(new Color(210, 220, 225));
        g.fillRect(x + 12, y + 10, 6, h - 10);
        g.setColor(new Color(90, 100, 110));
        g.drawRect(x + 12, y + 10, 6, h - 10);

        // Golden finial ball
        g.setColor(new Color(255, 212, 42));
        g.fillOval(x + 7, y, 16, 16);
        g.setColor(new Color(160, 112, 12));
        g.drawOval(x + 7, y, 16, 16);

        // Pennant flag
        int fy = (int) flagY;
        int[] fx = {x + 12, x - 26, x + 12};
        int[] fyy = {fy, fy + 14, fy + 28};
        g.setColor(new Color(224, 42, 42));
        g.fillPolygon(fx, fyy, 3);
        g.setColor(Color.WHITE);
        g.fillOval(x - 10, fy + 10, 8, 8);
    }
}
