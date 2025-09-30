package com.vendingmachine.ui;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);

    public LoginFrame() {
        setTitle("Vending Machine - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 260);
        setLocationRelativeTo(null);

        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton adminBtn = new JButton("Admin Login");
        JButton customerBtn = new JButton("Customer Login");
        modePanel.add(adminBtn);
        modePanel.add(customerBtn);

        cardPanel.add(buildAdminPanel(), "admin");
        cardPanel.add(buildCustomerPanel(), "customer");

        adminBtn.addActionListener(e -> cardLayout.show(cardPanel, "admin"));
        customerBtn.addActionListener(e -> cardLayout.show(cardPanel, "customer"));

        setLayout(new BorderLayout());
        add(modePanel, BorderLayout.NORTH);
        add(cardPanel, BorderLayout.CENTER);
    }

    private JPanel buildAdminPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.gridx = 0; c.gridy = 0; panel.add(new JLabel("Username:"), c);
        JTextField userField = new JTextField(16);
        c.gridx = 1; panel.add(userField, c);
        c.gridx = 0; c.gridy = 1; panel.add(new JLabel("Password:"), c);
        JPasswordField passField = new JPasswordField(16);
        c.gridx = 1; panel.add(passField, c);
        JButton login = new JButton("Login");
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2; panel.add(login, c);

        login.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());
            if (AdminService.authenticate(username, password)) {
                SwingUtilities.invokeLater(() -> new AdminFrame().setVisible(true));
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid admin credentials", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        return panel;
    }

    private JPanel buildCustomerPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.gridx = 0; c.gridy = 0; panel.add(new JLabel("Your Name:"), c);
        JTextField nameField = new JTextField(18);
        c.gridx = 1; panel.add(nameField, c);
        JButton start = new JButton("Start Shopping");
        c.gridx = 0; c.gridy = 1; c.gridwidth = 2; panel.add(start, c);
        start.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your name", "Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            SwingUtilities.invokeLater(() -> new CustomerFrame(name).setVisible(true));
            dispose();
        });
        return panel;
    }
}


