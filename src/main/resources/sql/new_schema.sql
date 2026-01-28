--deleting the column id_dish of ingredient
ALTER TABLE ingredient DROP COLUMN id_dish;

-- update for the table Dish
ALTER TABLE dish ADD COLUMN selling_price DECIMAL(10, 2);

--create dish_ingredient table
CREATE TABLE dish_ingredient (
    id SERIAL PRIMARY KEY,
    id_dish INT REFERENCES dish(id) NOT NULL,
    id_ingredient INT REFERENCES ingredient(id) NOT NULL,
    quantity_required DECIMAL (10, 2) NOT NULL,
    unit VARCHAR(150) NOT NULL
);

-- values of dish_ingredient
INSERT INTO dish_ingredient(id_dish, id_ingredient, quantity_required, unit) VALUES
                                                                                 (1, 1, 0.20, 'KG'),
                                                                                 (1, 2, 0.15, 'KG'),
                                                                                 (2, 3, 1, 'KG'),
                                                                                 (4, 4, 0.30, 'KG'),
                                                                                 (4, 5, 0.20, 'KG');
-- Update of values in Dish
UPDATE dish SET selling_price = 3500.00 WHERE id = 1;
UPDATE dish SET selling_price = 12000.00 WHERE id = 2;
UPDATE dish SET selling_price = NULL WHERE id = 3;
UPDATE dish SET selling_price = 8000.00 WHERE id = 4;
UPDATE dish SET selling_price = NULL WHERE id = 5;