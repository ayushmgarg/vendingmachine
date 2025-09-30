package com.vendingmachine.dao;

import com.vendingmachine.db.Database;
import com.vendingmachine.model.Item;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemDao {
    public List<Item> findActiveItems() {
        String sql = "SELECT id, name, price_cents, quantity, active FROM item WHERE active = 1 ORDER BY name";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            List<Item> items = new ArrayList<>();
            while (rs.next()) {
                items.add(map(rs));
            }
            return items;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch items", e);
        }
    }

    public List<Item> findAll() {
        String sql = "SELECT id, name, price_cents, quantity, active FROM item ORDER BY name";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            List<Item> items = new ArrayList<>();
            while (rs.next()) {
                items.add(map(rs));
            }
            return items;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch items", e);
        }
    }

    public Item insert(Item item) {
        String sql = "INSERT INTO item(name, price_cents, quantity, active) VALUES(?, ?, ?, ?)";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, item.getName());
            ps.setInt(2, item.getPriceCents());
            ps.setInt(3, item.getQuantity());
            ps.setInt(4, item.isActive() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    item.setId(keys.getInt(1));
                }
            }
            return item;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert item", e);
        }
    }

    public void update(Item item) {
        String sql = "UPDATE item SET name = ?, price_cents = ?, quantity = ?, active = ? WHERE id = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setInt(2, item.getPriceCents());
            ps.setInt(3, item.getQuantity());
            ps.setInt(4, item.isActive() ? 1 : 0);
            ps.setInt(5, item.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update item", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM item WHERE id = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete item", e);
        }
    }

    public Item findById(int id) {
        String sql = "SELECT id, name, price_cents, quantity, active FROM item WHERE id = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find item", e);
        }
    }

    private Item map(ResultSet rs) throws SQLException {
        return new Item(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("price_cents"),
                rs.getInt("quantity"),
                rs.getInt("active") == 1
        );
    }
}


