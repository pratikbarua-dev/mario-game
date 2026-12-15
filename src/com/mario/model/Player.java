package com.mario.model;

import com.mario.world.Level;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Encapsulation, Inheritance & Polymorphism:
 * Playable Mario character.
 * - Encapsulates health/power-up state, lives, coins, score, and invulnerability frames.
 * - Demonstrates compile-time polymorphism via overloaded addScore(...) methods.
 * - Demonstrates runtime polymorphism by overriding Entity's update, render, and takeDamage.
 */
public class Player extends Entity {
    private static final int SMALL_HEIGHT = 38;
    private static final int SUPER_HEIGHT = 54;
    private static final int PLAYER_WIDTH = 30;

    private static final double WALK_SPEED = 245.0;
    private static final double SPRINT_SPEED = 340.0;
    private static final double ACCEL = 1900.0;
    private static final double FRICTION = 1650.0;
    private static final double JUMP_VELOCITY = -650.0;

    private int score = 0;
    private int coins = 0;
    private int lives = 3;
    private boolean superMario = false;
    private double invulnerableTimer = 0.0;
    private double walkCycle = 0.0;
    private double coyoteTimer = 0.0;

    // Input state
    private boolean moveLeft;
    private boolean moveRight;
    private boolean sprinting;

    public Player(double x, double y) {
        super(x, y, PLAYER_WIDTH, SMALL_HEIGHT);
    }

    public int getScore() {
        return score;
    }

    public int getCoins() {
        return coins;
    }

    public int getLives() {
        return lives;
    }

    public boolean isSuperMario() {
        return superMario;
    }

    public boolean isInvulnerable() {
        return invulnerableTimer > 0;
    }

    public void setMoveLeft(boolean moveLeft) {
        this.moveLeft = moveLeft;
    }

    public void setMoveRight(boolean moveRight) {
        this.moveRight = moveRight;
    }

    public void setSprinting(boolean sprinting) {
        this.sprinting = sprinting;
    }

    /**
     * Compile-time Polymorphism (Method Overloading) #1: Add points directly.
     */
    public void addScore(int points) {
        if (points > 0) {
            this.score += points;
        }
    }

    /**
     * Compile-time Polymorphism (Method Overloading) #2: Add points and spawn floating text.
     */
    public void addScore(int points, String label, Level level) {
        addScore(points);
        if (level != null && label != null) {
            level.spawnFloatingText(getX(), getY() - 10, label, Color.WHITE);
        }
    }

    public void collectCoin() {
        coins++;
        addScore(100);
        if (coins >= 100) {
            coins -= 100;
            lives++;
        }
    }

    public void powerUp() {
        if (!superMario) {
            superMario = true;
            setY(getY() - (SUPER_HEIGHT - SMALL_HEIGHT));
            setHeight(SUPER_HEIGHT);
        }
    }

    public boolean jump() {
        if (isOnGround() || coyoteTimer > 0) {
            setVy(JUMP_VELOCITY);
            setOnGround(false);
            coyoteTimer = 0;
            return true;
        }
        return false;
    }

    public void cutJumpShort() {
        if (getVy() < -260) {
            setVy(-260);
        }
    }

    public void bounceOffEnemy() {
        setVy(-440);
        setOnGround(false);
    }

    @Override
    public void takeDamage() {
        if (invulnerableTimer > 0 || !isAlive()) {
            return;
        }
        if (superMario) {
            superMario = false;
            setY(getY() + (SUPER_HEIGHT - SMALL_HEIGHT));
            setHeight(SMALL_HEIGHT);
            invulnerableTimer = 1.6;
        } else {
            loseLife();
        }
    }

    public void loseLife() {
        lives--;
        setAlive(false);
        setVx(0);
        setVy(-420);
    }

    public void resetForLevel(double spawnX, double spawnY) {
        setX(spawnX);
        setY(superMario ? spawnY - (SUPER_HEIGHT - SMALL_HEIGHT) : spawnY);
        setHeight(superMario ? SUPER_HEIGHT : SMALL_HEIGHT);
        setVx(0);
        setVy(0);
        setOnGround(false);
        setAlive(true);
        setActive(true);
        invulnerableTimer = 1.0;
        moveLeft = false;
        moveRight = false;
        sprinting = false;
    }

    @Override
    public void update(double dt) {
        if (invulnerableTimer > 0) {
            invulnerableTimer = Math.max(0, invulnerableTimer - dt);
        }

        if (isOnGround()) {
            coyoteTimer = 0.09;
        } else if (coyoteTimer > 0) {
            coyoteTimer = Math.max(0, coyoteTimer - dt);
        }

        double maxSpeed = sprinting ? SPRINT_SPEED : WALK_SPEED;
        double vx = getVx();

        if (moveLeft && !moveRight) {
            vx = Math.max(-maxSpeed, vx - ACCEL * dt);
            setFacingRight(false);
        } else if (moveRight && !moveLeft) {
            vx = Math.min(maxSpeed, vx + ACCEL * dt);
            setFacingRight(true);
        } else {
            if (Math.abs(vx) <= FRICTION * dt) {
                vx = 0;
            } else {
                vx -= Math.signum(vx) * FRICTION * dt;
            }
        }

        setVx(vx);
        applyGravity(dt);

        if (Math.abs(vx) > 15 && isOnGround()) {
            walkCycle += dt * (sprinting ? 14.0 : 10.0);
        } else {
            walkCycle = 0;
        }
    }

    @Override
    public void render(Graphics2D g) {
        // Blink during invulnerability frames
        if (invulnerableTimer > 0 && ((int) (invulnerableTimer * 16)) % 2 == 0) {
            return;
        }

        int x = (int) getX();
        int y = (int) getY();
        int w = getWidth();
        int h = getHeight();
        boolean right = isFacingRight();

        int legSwing = isOnGround() ? (int) (Math.sin(walkCycle) * 4) : 4;

        // Hat (Red)
        g.setColor(new Color(224, 34, 34));
        g.fillRoundRect(x + 2, y, w - 4, 10, 6, 6);
        int brimX = right ? x + 8 : x - 2;
        g.fillRect(brimX, y + 6, w - 6, 4);

        // Face (Peach)
        g.setColor(new Color(255, 206, 158));
        g.fillRoundRect(x + 4, y + 9, w - 8, 12, 4, 4);

        // Eye & Mustache
        g.setColor(Color.BLACK);
        int eyeX = right ? x + w - 11 : x + 8;
        g.fillRect(eyeX, y + 12, 3, 4);
        int stacheX = right ? x + w - 14 : x + 5;
        g.setColor(new Color(74, 38, 16));
        g.fillRect(stacheX, y + 17, 9, 3);

        // Shirt (Red) & Overalls (Blue)
        int torsoY = y + 20;
        int torsoH = h - 28;
        g.setColor(new Color(224, 34, 34));
        g.fillRect(x + 3, torsoY, w - 6, torsoH);

        g.setColor(new Color(34, 88, 212));
        g.fillRect(x + 5, torsoY + 4, w - 10, torsoH - 2);
        // Gold overall buttons
        g.setColor(new Color(255, 216, 56));
        g.fillRect(x + 7, torsoY + 6, 3, 3);
        g.fillRect(x + w - 10, torsoY + 6, 3, 3);

        // Boots (Brown)
        g.setColor(new Color(108, 54, 22));
        g.fillRoundRect(x + 2 + legSwing, y + h - 8, 11, 8, 4, 4);
        g.fillRoundRect(x + w - 13 - legSwing, y + h - 8, 11, 8, 4, 4);
    }
}
