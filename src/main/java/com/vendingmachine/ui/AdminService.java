package com.vendingmachine.ui;

import com.vendingmachine.db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class AdminService {
    private AdminService() {}

    public static boolean authenticate(String username, String password) {
        String sql = "SELECT 1 FROM admin WHERE username = ? AND password_hash = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password); // In production, compare hashed password
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to authenticate admin", e);
        }
    }
}


