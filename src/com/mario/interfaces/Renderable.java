package com.mario.interfaces;

import java.awt.Graphics2D;

/**
 * Abstraction: Contract for any game element that can be drawn on screen.
 */
public interface Renderable {
    void render(Graphics2D g);
}
