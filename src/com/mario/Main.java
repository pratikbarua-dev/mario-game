package com.mario;

import com.mario.ui.GameWindow;
import javax.swing.SwingUtilities;

/**
 * Entry point for Super Mario OOP (Core Java + Java Swing).
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(GameWindow::new);
    }
}
