package com.vendingmachine.dao;

import com.vendingmachine.db.Database;
import com.vendingmachine.model.Order;
import com.vendingmachine.model.OrderItem;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {
    public Order insertOrderWithItems(Order order) {
        String insertOrderSql = "INSERT INTO orders(customer_name, total_cents) VALUES(?, ?)";
        String insertItemSql = "INSERT INTO order_item(order_id, item_id, quantity, price_cents) VALUES(?, ?, ?, ?)";
        String updateInventorySql = "UPDATE item SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement orderPs = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                orderPs.setString(1, order.getCustomerName());
                orderPs.setInt(2, order.getTotalCents());
                orderPs.executeUpdate();
                try (ResultSet keys = orderPs.getGeneratedKeys()) {
                    if (keys.next()) {
                        order.setId(keys.getInt(1));
                    }
                }
            }

            try (PreparedStatement itemPs = conn.prepareStatement(insertItemSql);
                 PreparedStatement invPs = conn.prepareStatement(updateInventorySql)) {
                for (OrderItem oi : order.getItems()) {
                    itemPs.setInt(1, order.getId());
                    itemPs.setInt(2, oi.getItemId());
                    itemPs.setInt(3, oi.getQuantity());
                    itemPs.setInt(4, oi.getPriceCents());
                    itemPs.addBatch();

                    invPs.setInt(1, oi.getQuantity());
                    invPs.setInt(2, oi.getItemId());
                    invPs.setInt(3, oi.getQuantity());
                    invPs.addBatch();
                }
                itemPs.executeBatch();
                int[] invResults = invPs.executeBatch();
                for (int r : invResults) {
                    if (r == 0) {
                        conn.rollback();
                        throw new RuntimeException("Insufficient inventory for one or more items");
                    }
                }
            }

            conn.commit();
            return order;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create order", e);
        }
    }

    public List<Order> findAllOrdersWithItems() {
        String ordersSql = "SELECT o.id, o.customer_name, o.created_at, o.total_cents FROM orders o ORDER BY o.created_at DESC";
        String itemsSql = "SELECT oi.id as oi_id, oi.order_id, oi.item_id, oi.quantity, oi.price_cents, i.name as item_name FROM order_item oi JOIN item i ON i.id = oi.item_id WHERE oi.order_id = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement orderPs = conn.prepareStatement(ordersSql); PreparedStatement itemsPs = conn.prepareStatement(itemsSql)) {
            ResultSet rs = orderPs.executeQuery();
            List<Order> orders = new ArrayList<>();
            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setCustomerName(rs.getString("customer_name"));
                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) {
                    order.setCreatedAt(LocalDateTime.ofInstant(ts.toInstant(), ZoneId.systemDefault()));
                }
                order.setTotalCents(rs.getInt("total_cents"));

                itemsPs.setInt(1, order.getId());
                try (ResultSet irs = itemsPs.executeQuery()) {
                    List<OrderItem> items = new ArrayList<>();
                    while (irs.next()) {
                        OrderItem oi = new OrderItem();
                        oi.setId(irs.getInt("oi_id"));
                        oi.setOrderId(irs.getInt("order_id"));
                        oi.setItemId(irs.getInt("item_id"));
                        oi.setQuantity(irs.getInt("quantity"));
                        oi.setPriceCents(irs.getInt("price_cents"));
                        oi.setItemName(irs.getString("item_name"));
                        items.add(oi);
                    }
                    order.setItems(items);
                }
                orders.add(order);
            }
            return orders;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch orders", e);
        }
    }
}


