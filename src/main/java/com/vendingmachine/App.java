package com.vendingmachine;

import com.vendingmachine.db.Database;
import com.vendingmachine.ui.LoginFrame;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        // Initialize DB and schema, then launch UI
        Database.initialize();
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}


