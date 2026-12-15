package com.mario.model.tiles;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Inheritance: Concrete ground tile with grassland or underground theme.
 */
public class GroundTile extends Tile {
    private final boolean underground;
    private final boolean topLayer;

    public GroundTile(double x, double y, boolean topLayer, boolean underground) {
        super(x, y);
        this.topLayer = topLayer;
        this.underground = underground;
    }

    @Override
    public void render(Graphics2D g) {
        int x = (int) getX();
        int y = (int) getY();
        int w = getWidth();
        int h = getHeight();

        Color baseColor = underground ? new Color(40, 82, 122) : new Color(176, 98, 42);
        Color highlight = underground ? new Color(72, 122, 168) : new Color(214, 134, 72);
        Color shadow = underground ? new Color(22, 48, 74) : new Color(112, 58, 22);

        g.setColor(baseColor);
        g.fillRect(x, y, w, h);

        // Cobblestone / brick mortar detail
        g.setColor(highlight);
        g.fillRect(x + 2, y + 2, w - 4, 4);
        g.setColor(shadow);
        g.drawRect(x, y, w - 1, h - 1);
        g.drawLine(x, y + h / 2, x + w, y + h / 2);
        g.drawLine(x + w / 2, y, x + w / 2, y + h / 2);
        g.drawLine(x + w / 4, y + h / 2, x + w / 4, y + h);

        if (topLayer && !underground) {
            g.setColor(new Color(46, 174, 58));
            g.fillRect(x, y, w, 9);
            g.setColor(new Color(98, 214, 88));
            g.fillRect(x, y, w, 3);
        }
    }
}
