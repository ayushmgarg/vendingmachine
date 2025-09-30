package com.vendingmachine.model;

public class Item {
    private Integer id;
    private String name;
    private int priceCents;
    private int quantity;
    private boolean active;

    public Item() {}

    public Item(Integer id, String name, int priceCents, int quantity, boolean active) {
        this.id = id;
        this.name = name;
        this.priceCents = priceCents;
        this.quantity = quantity;
        this.active = active;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getPriceCents() { return priceCents; }
    public void setPriceCents(int priceCents) { this.priceCents = priceCents; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return name + " ($" + (priceCents / 100.0) + ") x" + quantity;
    }
}


