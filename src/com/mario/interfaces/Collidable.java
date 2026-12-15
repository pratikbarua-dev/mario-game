package com.mario.interfaces;

import java.awt.Rectangle;

/**
 * Abstraction: Contract for objects that participate in AABB collision detection.
 */
public interface Collidable {
    Rectangle getBounds();
    boolean isSolid();
}
