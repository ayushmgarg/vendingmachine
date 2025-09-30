PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS admin (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS item (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    price_cents INTEGER NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 0,
    active INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS customer (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS orders (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    customer_name TEXT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    total_cents INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS order_item (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    order_id INTEGER NOT NULL,
    item_id INTEGER NOT NULL,
    quantity INTEGER NOT NULL,
    price_cents INTEGER NOT NULL,
    FOREIGN KEY(order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY(item_id) REFERENCES item(id)
);

-- Seed default admin if not exists
INSERT OR IGNORE INTO admin (id, username, password_hash)
VALUES (1, 'admin', 'admin'); -- NOTE: replace with a hashed password in production

-- Seed some items for demo
INSERT INTO item (name, price_cents, quantity, active)
SELECT 'Chips', 150, 10, 1 WHERE NOT EXISTS (SELECT 1 FROM item);
INSERT INTO item (name, price_cents, quantity, active)
SELECT 'Soda', 125, 8, 1 WHERE NOT EXISTS (SELECT 1 FROM item WHERE name='Soda');
INSERT INTO item (name, price_cents, quantity, active)
SELECT 'Candy', 100, 12, 1 WHERE NOT EXISTS (SELECT 1 FROM item WHERE name='Candy');


