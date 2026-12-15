package com.mario.ui;

import com.mario.audio.SoundManager;
import com.mario.model.Player;
import com.mario.world.Camera;
import com.mario.world.Level;
import com.mario.world.LevelFactory;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Java Swing JPanel that owns the 60 FPS game loop, keyboard input, parallax background, HUD, and overlays.
 */
public class GamePanel extends JPanel {
    public static final int VIEW_WIDTH = 960;
    public static final int VIEW_HEIGHT = 560;

    private final SoundManager soundManager = new SoundManager();
    private GameState state = GameState.MENU;
    private int currentLevelNumber = 1;

    private Level level;
    private Player player;
    private Camera camera;

    private long lastFrameNanos;
    private double stateTimer = 0.0;

    public GamePanel() {
        setPreferredSize(new Dimension(VIEW_WIDTH, VIEW_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        setDoubleBuffered(true);

        initNewGame();
        state = GameState.MENU;

        addKeyListener(new InputHandler());

        lastFrameNanos = System.nanoTime();
        Timer gameLoop = new Timer(16, e -> tick());
        gameLoop.start();
    }

    private void initNewGame() {
        currentLevelNumber = 1;
        player = new Player(80, 360);
        loadLevel(currentLevelNumber);
    }

    private void loadLevel(int levelNumber) {
        level = LevelFactory.createLevel(levelNumber, soundManager);
        player.resetForLevel(level.getSpawnX(), level.getSpawnY());
        camera = new Camera(VIEW_WIDTH, level.getWidth());
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min(0.05, (now - lastFrameNanos) / 1_000_000_000.0);
        lastFrameNanos = now;

        if (state == GameState.PLAYING) {
            level.update(player, dt);
            camera.update(player, dt);

            if (level.isCleared()) {
                state = GameState.LEVEL_CLEAR;
                stateTimer = 2.2;
            } else if (!player.isAlive()) {
                if (player.getLives() > 0) {
                    loadLevel(currentLevelNumber);
                } else {
                    state = GameState.GAME_OVER;
                }
            }
        } else if (state == GameState.LEVEL_CLEAR) {
            // Keep flagpole animation running
            level.update(player, dt);
            stateTimer -= dt;
            if (stateTimer <= 0) {
                if (currentLevelNumber < LevelFactory.TOTAL_LEVELS) {
                    currentLevelNumber++;
                    loadLevel(currentLevelNumber);
                    state = GameState.PLAYING;
                } else {
                    state = GameState.VICTORY;
                }
            }
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBackground(g2);

        // World-space rendering
        Graphics2D worldG = (Graphics2D) g2.create();
        worldG.translate(-Math.round(camera.getX()), 0);
        level.render(worldG, player, camera, VIEW_WIDTH);
        worldG.dispose();

        // Screen-space HUD
        drawHud(g2);

        // Screen-space overlays
        switch (state) {
            case MENU -> drawMenuOverlay(g2);
            case PAUSED -> drawCenterBanner(g2, "PAUSED", "Press P or ESC to Resume");
            case LEVEL_CLEAR -> drawCenterBanner(g2, level.getWorldName() + " CLEAR!", "Get ready for the next stage...");
            case GAME_OVER -> drawCenterBanner(g2, "GAME OVER", "Final Score: " + player.getScore() + "  |  Press ENTER or R to Retry");
            case VICTORY -> drawCenterBanner(g2, "YOU WIN! PRINCESS SAVED!", "Final Score: " + player.getScore() + "  |  Press ENTER to Play Again");
            case PLAYING -> {
                // No overlay
            }
        }

        g2.dispose();
    }

    private void drawBackground(Graphics2D g) {
        if (level.isUnderground()) {
            GradientPaint bg = new GradientPaint(0, 0, new Color(10, 14, 34), 0, VIEW_HEIGHT, new Color(24, 36, 68));
            g.setPaint(bg);
            g.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);

            // Subtle parallax cavern pillars
            double scroll = camera.getX() * 0.25;
            g.setColor(new Color(20, 32, 58));
            for (int i = 0; i < 12; i++) {
                int px = (int) (i * 220 - (scroll % 220));
                g.fillRect(px, 40, 44, VIEW_HEIGHT - 80);
            }
            return;
        }

        // Bright grassland sky gradient
        GradientPaint sky = new GradientPaint(0, 0, new Color(84, 168, 255), 0, VIEW_HEIGHT, new Color(172, 224, 255));
        g.setPaint(sky);
        g.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);

        // Parallax clouds
        double cloudScroll = camera.getX() * 0.25;
        g.setColor(new Color(255, 255, 255, 230));
        for (int i = 0; i < 8; i++) {
            int cx = (int) (i * 240 - (cloudScroll % 240));
            int cy = 65 + (i % 3) * 38;
            g.fillOval(cx, cy, 52, 28);
            g.fillOval(cx + 22, cy - 12, 48, 34);
            g.fillOval(cx + 46, cy, 48, 26);
        }

        // Parallax distant green hills
        double hillScroll = camera.getX() * 0.45;
        g.setColor(new Color(66, 178, 76));
        for (int i = -1; i < 7; i++) {
            int hx = (int) (i * 320 - (hillScroll % 320));
            g.fillArc(hx, VIEW_HEIGHT - 190, 260, 240, 0, 180);
        }
    }

    private void drawHud(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 145));
        g.fillRect(0, 0, VIEW_WIDTH, 42);

        g.setFont(new Font("Monospaced", Font.BOLD, 16));
        g.setColor(Color.WHITE);
        g.drawString(String.format("MARIO  %06d", player.getScore()), 24, 26);
        g.setColor(new Color(255, 220, 62));
        g.drawString(String.format("COINS x%02d", player.getCoins()), 220, 26);
        g.setColor(Color.WHITE);
        g.drawString(level.getWorldName(), 390, 26);
        g.setColor(new Color(255, 110, 110));
        g.drawString("LIVES x" + Math.max(0, player.getLives()), 555, 26);
        g.setColor(player.isSuperMario() ? new Color(110, 255, 130) : new Color(200, 200, 200));
        g.drawString(player.isSuperMario() ? "SUPER" : "SMALL", 715, 26);
        g.setColor(new Color(180, 210, 255));
        g.drawString(soundManager.isMuted() ? "SFX:OFF" : "SFX:ON", 830, 26);
    }

    private void drawMenuOverlay(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 165));
        g.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);

        // Title box
        g.setColor(new Color(212, 48, 38));
        g.fillRoundRect(VIEW_WIDTH / 2 - 260, 105, 520, 115, 24, 24);
        g.setColor(new Color(255, 216, 68));
        g.drawRoundRect(VIEW_WIDTH / 2 - 260, 105, 520, 115, 24, 24);

        g.setFont(new Font("Monospaced", Font.BOLD, 42));
        g.setColor(Color.BLACK);
        g.drawString("SUPER MARIO OOP", VIEW_WIDTH / 2 - 196, 168);
        g.setColor(Color.WHITE);
        g.drawString("SUPER MARIO OOP", VIEW_WIDTH / 2 - 199, 165);

        g.setFont(new Font("Monospaced", Font.BOLD, 16));
        g.setColor(new Color(255, 232, 130));
        g.drawString("Core Java + Java Swing  |  4 Pillars of OOP Edition", VIEW_WIDTH / 2 - 235, 200);

        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.setColor(Color.WHITE);
        g.drawString("PRESS ENTER OR SPACE TO START", VIEW_WIDTH / 2 - 195, 290);

        g.setFont(new Font("Monospaced", Font.PLAIN, 15));
        g.setColor(new Color(220, 232, 248));
        int cy = 350;
        g.drawString("Move:  Arrow Keys or A / D      Sprint:  SHIFT", VIEW_WIDTH / 2 - 210, cy);
        g.drawString("Jump:  SPACE / W / UP           Pause:   P or ESC", VIEW_WIDTH / 2 - 210, cy + 28);
        g.drawString("Mute:  M                        Restart: R", VIEW_WIDTH / 2 - 210, cy + 56);
    }

    private void drawCenterBanner(Graphics2D g, String title, String subtitle) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);

        g.setColor(new Color(26, 32, 48, 235));
        g.fillRoundRect(VIEW_WIDTH / 2 - 290, VIEW_HEIGHT / 2 - 80, 580, 155, 20, 20);
        g.setColor(new Color(255, 212, 62));
        g.drawRoundRect(VIEW_WIDTH / 2 - 290, VIEW_HEIGHT / 2 - 80, 580, 155, 20, 20);

        g.setFont(new Font("Monospaced", Font.BOLD, 30));
        int titleW = g.getFontMetrics().stringWidth(title);
        g.setColor(Color.WHITE);
        g.drawString(title, (VIEW_WIDTH - titleW) / 2, VIEW_HEIGHT / 2 - 15);

        g.setFont(new Font("Monospaced", Font.PLAIN, 16));
        int subW = g.getFontMetrics().stringWidth(subtitle);
        g.setColor(new Color(255, 230, 128));
        g.drawString(subtitle, (VIEW_WIDTH - subW) / 2, VIEW_HEIGHT / 2 + 30);
    }

    private class InputHandler extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int code = e.getKeyCode();

            if (code == KeyEvent.VK_M) {
                soundManager.toggleMute();
                return;
            }

            if (state == GameState.MENU) {
                if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                    initNewGame();
                    state = GameState.PLAYING;
                }
                return;
            }

            if (state == GameState.GAME_OVER || state == GameState.VICTORY) {
                if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_R) {
                    initNewGame();
                    state = GameState.PLAYING;
                }
                return;
            }

            if (code == KeyEvent.VK_P || code == KeyEvent.VK_ESCAPE) {
                state = (state == GameState.PLAYING) ? GameState.PAUSED : GameState.PLAYING;
                return;
            }

            if (code == KeyEvent.VK_R && state == GameState.PLAYING) {
                initNewGame();
                return;
            }

            if (state != GameState.PLAYING) return;

            switch (code) {
                case KeyEvent.VK_LEFT, KeyEvent.VK_A -> player.setMoveLeft(true);
                case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> player.setMoveRight(true);
                case KeyEvent.VK_SHIFT -> player.setSprinting(true);
                case KeyEvent.VK_SPACE, KeyEvent.VK_W, KeyEvent.VK_UP -> {
                    if (player.jump()) {
                        soundManager.playJump();
                    }
                }
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
            int code = e.getKeyCode();
            switch (code) {
                case KeyEvent.VK_LEFT, KeyEvent.VK_A -> player.setMoveLeft(false);
                case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> player.setMoveRight(false);
                case KeyEvent.VK_SHIFT -> player.setSprinting(false);
                case KeyEvent.VK_SPACE, KeyEvent.VK_W, KeyEvent.VK_UP -> player.cutJumpShort();
            }
        }
    }
}
