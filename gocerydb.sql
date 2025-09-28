
CREATE DATABASE grocerydb;
USE grocerydb;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(64) NOT NULL 
);

INSERT INTO users (email, password)
VALUES ('user@example.com', SHA2('pass123', 256));
INSERT INTO users (email, password)
VALUES ('user1@gmail.com', SHA2('1234', 256));
CREATE TABLE menu (
    id INT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(50) NOT NULL,
    food_name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    rating DECIMAL(2,1) DEFAULT 0.0
);

-- Insert sample food items
INSERT INTO menu (category, food_name, price, rating) VALUES 
('Beverage', 'Coca Cola', 30.00, 4.5),
('Beverage', 'Pepsi', 28.00, 4.3),
('Beverage', 'Fanta', 20.00, 4.2),
('Beverage', 'Milkshake', 40.00, 4.4),
('Snacks', 'Cheetos', 10.00, 4.0),
('Snacks', 'Hide and seek', 40.00, 4.0),
('Snacks', 'Good day', 20.00, 4.0),
('Snacks', 'Lays Chips', 10.00, 4.0),
('Staples', 'Basmati Rice 1kg', 90.00, 4.7),
('Staples', 'Rice 1kg', 60.00, 4.7),
('Staples', 'Wheat flour 1kg', 100.00, 4.7),
('Staples', 'Turmeric powder', 50.00, 4.7),
('Staples', 'Chilli powder', 50.00, 4.7),
('Staples', 'Sunflower oil 1l', 120.00, 4.7),
('Staples', 'Mustard oil', 140.00, 4.7),
('Dairy', 'Milk 1l', 35.00, 4.2),
('Dairy', 'Butter 100g', 50.00, 4.2),
('Dairy', 'Curd', 10.00, 4.2),
('Dairy', 'Panner 350g', 140.00, 4.2)
;


CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    food_name VARCHAR(100),
    quantity INT,
    total_price DOUBLE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

drop table menu ;
drop table orders;