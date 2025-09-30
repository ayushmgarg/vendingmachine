package com.vendingmachine.ui;

import com.vendingmachine.dao.ItemDao;
import com.vendingmachine.dao.OrderDao;
import com.vendingmachine.model.Item;
import com.vendingmachine.model.Order;
import com.vendingmachine.model.OrderItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerFrame extends JFrame {
    private final String customerName;
    private final ItemDao itemDao = new ItemDao();
    private final OrderDao orderDao = new OrderDao();

    private final DefaultTableModel itemsModel = new DefaultTableModel(new Object[]{"ID","Name","Price","Qty Available"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable itemsTable = new JTable(itemsModel);

    private final DefaultTableModel cartModel = new DefaultTableModel(new Object[]{"Item","Qty","Price"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable cartTable = new JTable(cartModel);

    private final List<OrderItem> cart = new ArrayList<>();

    public CustomerFrame(String customerName) {
        this.customerName = customerName;
        setTitle("Vending Machine - Welcome, " + customerName);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(960, 560);
        setLocationRelativeTo(null);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.6);
        split.setLeftComponent(buildShopPanel());
        split.setRightComponent(buildCartPanel());
        add(split);

        refreshItems();
    }

    private JPanel buildShopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Available Items"), BorderLayout.NORTH);
        panel.add(new JScrollPane(itemsTable), BorderLayout.CENTER);
        JButton addToCart = new JButton("Add to Cart");
        addToCart.addActionListener(e -> onAddToCart());
        panel.add(addToCart, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildCartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Your Cart"), BorderLayout.NORTH);
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton clear = new JButton("Clear");
        JButton checkout = new JButton("Checkout");
        clear.addActionListener(e -> onClearCart());
        checkout.addActionListener(e -> onCheckout());
        actions.add(clear); actions.add(checkout);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshItems() {
        itemsModel.setRowCount(0);
        for (Item i : itemDao.findActiveItems()) {
            itemsModel.addRow(new Object[]{ i.getId(), i.getName(), String.format("$%.2f", i.getPriceCents()/100.0), i.getQuantity() });
        }
    }

    private void onAddToCart() {
        int sel = itemsTable.getSelectedRow();
        if (sel < 0) return;
        Integer id = (Integer) itemsModel.getValueAt(sel, 0);
        String name = (String) itemsModel.getValueAt(sel, 1);
        String priceStr = (String) itemsModel.getValueAt(sel, 2);
        int stock = (Integer) itemsModel.getValueAt(sel, 3);
        int priceCents = (int) Math.round(Double.parseDouble(priceStr.replace("$", "")) * 100);

        SpinnerNumberModel model = new SpinnerNumberModel(1, 1, stock, 1);
        JSpinner qty = new JSpinner(model);
        if (JOptionPane.showConfirmDialog(this, qty, "Quantity", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            int q = (Integer) qty.getValue();
            OrderItem oi = new OrderItem();
            oi.setItemId(id);
            oi.setItemName(name);
            oi.setQuantity(q);
            oi.setPriceCents(priceCents);
            cart.add(oi);
            cartModel.addRow(new Object[]{ name, q, String.format("$%.2f", (priceCents * q)/100.0) });
        }
    }

    private void onClearCart() {
        cart.clear();
        cartModel.setRowCount(0);
    }

    private void onCheckout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty");
            return;
        }
        int total = cart.stream().mapToInt(i -> i.getPriceCents() * i.getQuantity()).sum();
        Order order = new Order();
        order.setCustomerName(customerName);
        order.setItems(new ArrayList<>(cart));
        order.setTotalCents(total);
        try {
            orderDao.insertOrderWithItems(order);
            JOptionPane.showMessageDialog(this, "Order placed! Total: " + String.format("$%.2f", total/100.0));
            onClearCart();
            refreshItems();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}


