package com.mario.interfaces;

/**
 * Abstraction: Contract for entities that can take damage or be defeated.
 */
public interface Damageable {
    void takeDamage();
    boolean isAlive();
}
