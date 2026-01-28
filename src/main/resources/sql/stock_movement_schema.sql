CREATE TABLE IF NOT EXISTS stock_movement (
    id SERIAL PRIMARY KEY,
    id_ingredient INT NOT NULL references ingredient(id),
    quantity DECIMAL(10,2) NOT NULL,
    type VARCHAR(3) NOT NULL CHECK (type IN ('IN', 'OUT')),
    unit VARCHAR(20) NOT NULL,
    creation_datetime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP


);




INSERT INTO stock_movement (id, id_ingredient, quantity, type, unit, creation_datetime) VALUES
(1, 1, 5.0, 'IN', 'KG', '2024-01-05 08:00:00'),
(2, 1, 0.2, 'OUT', 'KG', '2024-01-06 12:00:00'),
(3, 2, 4.0, 'IN', 'KG', '2024-01-05 08:00:00'),
(4, 2, 0.15, 'OUT', 'KG', '2024-01-06 12:00:00'),
(5, 3, 10.0, 'IN', 'KG', '2024-01-04 09:00:00'),
(6, 3, 1.0, 'OUT', 'KG', '2024-01-06 13:00:00'),
(7, 4, 3.0, 'IN', 'KG', '2024-01-05 10:00:00'),
(8, 4, 0.3, 'OUT', 'KG', '2024-01-06 14:00:00'),
(9, 5, 2.5, 'IN', 'KG', '2024-01-05 10:00:00'),
(10, 5, 0.2, 'OUT', 'KG', '2024-01-06 14:00:00')
ON CONFLICT (id) DO NOTHING;