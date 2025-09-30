package com.vendingmachine.ui;

import com.vendingmachine.dao.ItemDao;
import com.vendingmachine.dao.OrderDao;
import com.vendingmachine.model.Item;
import com.vendingmachine.model.Order;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminFrame extends JFrame {
    private final ItemDao itemDao = new ItemDao();
    private final OrderDao orderDao = new OrderDao();
    private final DefaultTableModel itemsModel = new DefaultTableModel(new Object[]{"ID","Name","Price","Qty","Active"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return column != 0; }
        @Override public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == 0 || columnIndex == 3) {
                return Integer.class;
            } else if (columnIndex == 4) {
                return Boolean.class;
            } else {
                return String.class;
            }
        }
    };
    private final JTable itemsTable = new JTable(itemsModel);

    private final DefaultTableModel ordersModel = new DefaultTableModel(new Object[]{"ID","Customer","When","Total"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable ordersTable = new JTable(ordersModel);

    public AdminFrame() {
        setTitle("Vending Machine - Admin");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 540);
        setLocationRelativeTo(null);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setResizeWeight(0.6);
        split.setTopComponent(buildItemsPanel());
        split.setBottomComponent(buildOrdersPanel());
        add(split);

        refreshItems();
        refreshOrders();
    }

    private JPanel buildItemsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add");
        JButton saveBtn = new JButton("Save Changes");
        JButton delBtn = new JButton("Delete Selected");
        controls.add(addBtn); controls.add(saveBtn); controls.add(delBtn);
        panel.add(controls, BorderLayout.NORTH);
        panel.add(new JScrollPane(itemsTable), BorderLayout.CENTER);

        addBtn.addActionListener(e -> onAddItem());
        saveBtn.addActionListener(e -> onSaveItems());
        delBtn.addActionListener(e -> onDeleteItem());
        return panel;
    }

    private JPanel buildOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Order History"), BorderLayout.NORTH);
        panel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);
        return panel;
    }

    private void refreshItems() {
        itemsModel.setRowCount(0);
        List<Item> items = itemDao.findAll();
        for (Item i : items) {
            itemsModel.addRow(new Object[]{ i.getId(), i.getName(), String.format("$%.2f", i.getPriceCents()/100.0), i.getQuantity(), i.isActive() });
        }
    }

    private void refreshOrders() {
        ordersModel.setRowCount(0);
        List<Order> orders = orderDao.findAllOrdersWithItems();
        for (Order o : orders) {
            ordersModel.addRow(new Object[]{ o.getId(), o.getCustomerName(), o.getCreatedAt(), String.format("$%.2f", o.getTotalCents()/100.0)});
        }
    }

    private void onAddItem() {
        JTextField name = new JTextField();
        JSpinner price = new JSpinner(new SpinnerNumberModel(100, 0, 100000, 5));
        JSpinner qty = new JSpinner(new SpinnerNumberModel(1, 0, 10000, 1));
        JCheckBox active = new JCheckBox("Active", true);
        JPanel p = new JPanel(new GridLayout(0,2));
        p.add(new JLabel("Name")); p.add(name);
        p.add(new JLabel("Price (cents)")); p.add(price);
        p.add(new JLabel("Quantity")); p.add(qty);
        p.add(active); p.add(new JLabel());
        if (JOptionPane.showConfirmDialog(this, p, "Add Item", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            Item i = new Item(null, name.getText().trim(), (Integer) price.getValue(), (Integer) qty.getValue(), active.isSelected());
            itemDao.insert(i);
            refreshItems();
        }
    }

    private void onSaveItems() {
        for (int r = 0; r < itemsModel.getRowCount(); r++) {
            Integer id = (Integer) itemsModel.getValueAt(r, 0);
            String name = (String) itemsModel.getValueAt(r, 1);
            String priceStr = (String) itemsModel.getValueAt(r, 2);
            int priceCents = (int) Math.round(Double.parseDouble(priceStr.replace("$", "")) * 100);
            Integer qty = (Integer) itemsModel.getValueAt(r, 3);
            Boolean active = (Boolean) itemsModel.getValueAt(r, 4);
            Item i = new Item(id, name, priceCents, qty, active != null && active);
            itemDao.update(i);
        }
        JOptionPane.showMessageDialog(this, "Saved.");
        refreshItems();
    }

    private void onDeleteItem() {
        int sel = itemsTable.getSelectedRow();
        if (sel < 0) return;
        Integer id = (Integer) itemsModel.getValueAt(sel, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete item #"+id+"?", "Confirm", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            itemDao.delete(id);
            refreshItems();
        }
    }
}


