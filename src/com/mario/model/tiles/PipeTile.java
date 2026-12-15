package com.mario.model.tiles;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Inheritance: Classic green warp pipe obstacle tile.
 */
public class PipeTile extends Tile {
    private final boolean topSegment;

    public PipeTile(double x, double y, boolean topSegment) {
        super(x, y, TILE_SIZE * 2, TILE_SIZE);
        this.topSegment = topSegment;
    }

    @Override
    public void render(Graphics2D g) {
        int x = (int) getX();
        int y = (int) getY();
        int w = getWidth();
        int h = getHeight();

        int inset = topSegment ? 0 : 6;
        int drawX = x + inset;
        int drawW = w - inset * 2;

        g.setColor(new Color(24, 158, 44));
        g.fillRect(drawX, y, drawW, h);

        // Specular highlight stripe
        g.setColor(new Color(104, 224, 96));
        g.fillRect(drawX + 8, y + 2, 10, h - 4);

        // Right shadow stripe
        g.setColor(new Color(14, 96, 26));
        g.fillRect(drawX + drawW - 12, y + 2, 10, h - 4);

        g.setColor(new Color(12, 62, 18));
        g.drawRect(drawX, y, drawW - 1, h - 1);
    }
}
