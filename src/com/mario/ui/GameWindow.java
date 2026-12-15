package com.mario.ui;

import javax.swing.JFrame;

/**
 * Main Swing JFrame hosting the GamePanel.
 */
public class GameWindow extends JFrame {
    public GameWindow() {
        super("Super Mario OOP - Core Java & Swing");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        GamePanel panel = new GamePanel();
        add(panel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        panel.requestFocusInWindow();
    }
}
