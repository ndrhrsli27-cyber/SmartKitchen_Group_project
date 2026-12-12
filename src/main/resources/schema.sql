-- SmartKitchen database schema (SQLite)
-- Soft delete: rows are never removed; is_deleted = 1 hides them.

PRAGMA foreign_keys = ON;

-- 1. Users (for the Log In screen)
CREATE TABLE IF NOT EXISTS users (
    user_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    username      TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,              -- store a SHA-256 hash, never plain text
    created_at    TEXT NOT NULL DEFAULT (date('now'))
);

-- 2. Categories
CREATE TABLE IF NOT EXISTS categories (
    category_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    category_name TEXT NOT NULL UNIQUE
);

-- 3. Items (inventory)
CREATE TABLE IF NOT EXISTS items (
    item_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id      INTEGER NOT NULL,
    category_id  INTEGER NOT NULL,
    item_name    TEXT NOT NULL,
    quantity     REAL NOT NULL CHECK (quantity >= 0),
    unit         TEXT,                         -- e.g. pack, kg, pcs
    unit_price   REAL NOT NULL CHECK (unit_price >= 0),   -- RM
    expiry_date  TEXT NOT NULL,                -- ISO format: yyyy-MM-dd
    min_stock    REAL NOT NULL DEFAULT 0 CHECK (min_stock >= 0),
    is_deleted   INTEGER NOT NULL DEFAULT 0 CHECK (is_deleted IN (0, 1)),
    created_at   TEXT NOT NULL DEFAULT (date('now')),
    FOREIGN KEY (user_id)     REFERENCES users(user_id),
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
);

-- 4. Recipes
CREATE TABLE IF NOT EXISTS recipes (
    recipe_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    recipe_name  TEXT NOT NULL UNIQUE,
    instructions TEXT
);

-- 5. Recipe ingredients
CREATE TABLE IF NOT EXISTS recipe_ingredients (
    recipe_ingredient_id INTEGER PRIMARY KEY AUTOINCREMENT,
    recipe_id       INTEGER NOT NULL,
    ingredient_name TEXT NOT NULL,             -- matched to items.item_name (case-insensitive)
    FOREIGN KEY (recipe_id) REFERENCES recipes(recipe_id) ON DELETE CASCADE
);

-- 6. Waste log (written when the user marks an item as thrown away)
CREATE TABLE IF NOT EXISTS waste_log (
    waste_id     INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id      INTEGER NOT NULL,
    item_id      INTEGER NOT NULL,
    quantity     REAL NOT NULL CHECK (quantity > 0),
    unit_price   REAL NOT NULL,                -- price copied at time of waste
    waste_cost   REAL NOT NULL,                -- quantity * unit_price
    date_wasted  TEXT NOT NULL DEFAULT (date('now')),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (item_id) REFERENCES items(item_id)
);

CREATE INDEX IF NOT EXISTS idx_items_user_deleted ON items(user_id, is_deleted);
CREATE INDEX IF NOT EXISTS idx_items_expiry       ON items(expiry_date);
CREATE INDEX IF NOT EXISTS idx_waste_date         ON waste_log(date_wasted);

-- ---------------------------------------------------------------
-- Sample data (matches the storyboard in the proposal)
-- ---------------------------------------------------------------

-- Password for student01 is: password123 (SHA-256 hash below). Change it.
INSERT INTO users (username, password_hash) VALUES
    ('student01', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f');

INSERT INTO categories (category_name) VALUES
    ('Meat'), ('Dairy'), ('Vegetables'), ('Dry Goods'), ('Bakery'), ('Condiments');

INSERT INTO items (user_id, category_id, item_name, quantity, unit, unit_price, expiry_date, min_stock) VALUES
    (1, 1, 'Chicken Breast', 1, 'pack', 12.00, date('now', '+1 day'),   1),
    (1, 2, 'Fresh Milk 1L',  2, 'pcs',   6.50, date('now', '+2 days'),  1),
    (1, 2, 'Eggs',           6, 'pcs',   0.80, date('now', '+5 days'),  6),
    (1, 3, 'Spinach',        1, 'pack',  3.50, date('now', '+6 days'),  1),
    (1, 2, 'Yogurt Cup',     1, 'pcs',   2.50, date('now', '-1 day'),   1),
    (1, 4, 'Brown Rice',     1, 'kg',    9.00, date('now', '+210 days'),1),
    (1, 6, 'Cooking Oil',    0, 'bottle',8.00, date('now', '+180 days'),2),
    (1, 5, 'Bread',          1, 'loaf',  3.00, date('now', '+4 days'),  3);


-- Additional demo inventory: 42 more items (50 inventory items total).
INSERT INTO items (user_id, category_id, item_name, quantity, unit, unit_price, expiry_date, min_stock) VALUES
    (1, 1, 'Beef Mince', 1, 'pack', 14.50, date('now', '+2 days'), 1),
    (1, 1, 'Chicken Wings', 1, 'pack', 11.00, date('now', '+3 days'), 1),
    (1, 1, 'Fish Fillet', 2, 'pack', 16.00, date('now', '+4 days'), 2),
    (1, 1, 'Prawns', 0.5, 'kg', 18.00, date('now', '+5 days'), 0.5),
    (1, 2, 'Sausages', 1, 'pack', 8.90, date('now', '+8 days'), 1),
    (1, 1, 'Cheddar Cheese', 1, 'pack', 9.50, date('now', '+12 days'), 1),
    (1, 1, 'Butter', 1, 'block', 7.20, date('now', '+20 days'), 1),
    (1, 2, 'Yogurt Drink', 2, 'bottle', 3.20, date('now', '+6 days'), 2),
    (1, 1, 'Fresh Cream', 1, 'carton', 8.50, date('now', '+9 days'), 1),
    (1, 4, 'Carrots', 5, 'pcs', 0.80, date('now', '+10 days'), 2),
    (1, 2, 'Potatoes', 2, 'kg', 4.50, date('now', '+30 days'), 2),
    (1, 6, 'Tomatoes', 6, 'pcs', 0.70, date('now', '+5 days'), 2),
    (1, 1, 'Onions', 1, 'kg', 3.80, date('now', '+45 days'), 1),
    (1, 1, 'Garlic', 2, 'bulb', 1.20, date('now', '+60 days'), 2),
    (1, 1, 'Broccoli', 1, 'pack', 4.20, date('now', '+3 days'), 1),
    (1, 1, 'Cabbage', 1, 'pcs', 3.50, date('now', '+14 days'), 1),
    (1, 2, 'Cucumber', 2, 'pcs', 1.50, date('now', '+4 days'), 2),
    (1, 2, 'Capsicum', 3, 'pcs', 2.00, date('now', '+6 days'), 2),
    (1, 1, 'Mushrooms', 1, 'pack', 5.50, date('now', '+2 days'), 1),
    (1, 1, 'Lettuce', 1, 'head', 3.00, date('now', '+3 days'), 1),
    (1, 1, 'Oats', 1, 'pack', 6.90, date('now', '+120 days'), 1),
    (1, 1, 'Pasta', 2, 'pack', 4.00, date('now', '+180 days'), 2),
    (1, 1, 'Spaghetti', 1, 'pack', 3.80, date('now', '+150 days'), 1),
    (1, 1, 'Flour', 1, 'kg', 3.20, date('now', '+180 days'), 1),
    (1, 1, 'Sugar', 1, 'kg', 3.50, date('now', '+240 days'), 1),
    (1, 1, 'Salt', 1, 'pack', 1.50, date('now', '+365 days'), 1),
    (1, 2, 'Canned Tuna', 3, 'can', 5.20, date('now', '+300 days'), 2),
    (1, 1, 'Baked Beans', 2, 'can', 3.40, date('now', '+270 days'), 2),
    (1, 1, 'Cornflakes', 1, 'box', 8.90, date('now', '+90 days'), 1),
    (1, 1, 'Peanut Butter', 1, 'jar', 10.50, date('now', '+150 days'), 1),
    (1, 1, 'Jam', 1, 'jar', 7.00, date('now', '+120 days'), 1),
    (1, 1, 'Tomato Sauce', 1, 'bottle', 4.50, date('now', '+180 days'), 1),
    (1, 1, 'Mayonnaise', 1, 'jar', 8.00, date('now', '+60 days'), 1),
    (1, 1, 'Soy Sauce', 1, 'bottle', 5.50, date('now', '+300 days'), 1),
    (1, 1, 'Chilli Sauce', 1, 'bottle', 4.80, date('now', '+180 days'), 1),
    (1, 3, 'Instant Noodles', 5, 'pack', 1.20, date('now', '+240 days'), 2),
    (1, 1, 'Crackers', 2, 'pack', 3.00, date('now', '+120 days'), 2),
    (1, 1, 'Tortilla Wraps', 1, 'pack', 7.50, date('now', '+8 days'), 1),
    (1, 1, 'Frozen Peas', 1, 'pack', 5.00, date('now', '+90 days'), 1),
    (1, 1, 'Frozen Nuggets', 1, 'pack', 12.00, date('now', '+120 days'), 1),
    (1, 1, 'Ice Cream', 1, 'tub', 13.00, date('now', '+45 days'), 1),
    (1, 6, 'Mineral Water', 6, 'bottle', 1.00, date('now', '+365 days'), 2);

INSERT INTO recipes (recipe_name, instructions) VALUES
    ('Chicken Fried Rice',   'Stir-fry rice with diced chicken, scrambled egg and spinach.'),
    ('Creamy Chicken Soup',  'Simmer chicken in milk until tender and season to taste.'),
    ('Cheesy Omelette',      'Whisk eggs with milk and cook in a pan with a little oil.');

INSERT INTO recipe_ingredients (recipe_id, ingredient_name) VALUES
    (1, 'Chicken Breast'), (1, 'Eggs'), (1, 'Spinach'), (1, 'Brown Rice'),
    (2, 'Chicken Breast'), (2, 'Fresh Milk 1L'), (2, 'Cooking Oil'),
    (3, 'Eggs'), (3, 'Fresh Milk 1L'), (3, 'Cooking Oil');

-- Sample waste history for the bar chart (item_id 5 = Yogurt Cup)
INSERT INTO waste_log (user_id, item_id, quantity, unit_price, waste_cost, date_wasted) VALUES
    (1, 5, 3, 6.00, 18.00, date('now', 'start of month', '-4 months', '+10 days')),
    (1, 5, 2, 6.25, 12.50, date('now', 'start of month', '-3 months', '+10 days')),
    (1, 5, 3, 3.00,  9.00, date('now', 'start of month', '-2 months', '+10 days')),
    (1, 5, 1, 6.50,  6.50, date('now', 'start of month', '-1 months', '+10 days'));
