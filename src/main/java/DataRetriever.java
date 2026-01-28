import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DataRetriever {

    Dish findDishById(Integer id) {
        DBConnection dbConnection = new DBConnection();
        Connection connection = dbConnection.getConnection();
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    """
                            select dish.id as dish_id, dish.name as dish_name, dish_type, dish.selling_price as dish_price
                            from dish
                            where dish.id = ?;
                            """);
            preparedStatement.setInt(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                Dish dish = new Dish();
                dish.setId(resultSet.getInt("dish_id"));
                dish.setName(resultSet.getString("dish_name"));
                dish.setDishType(DishTypeEnum.valueOf(resultSet.getString("dish_type")));
                dish.setSellingPrice(resultSet.getObject("dish_price") == null
                        ? null : resultSet.getDouble("dish_price"));
                dish.setDishIngredients(findDishIngredientsByDishId(id));
                return dish;
            }
            dbConnection.closeConnection(connection);
            throw new RuntimeException("Dish not found " + id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    Dish saveDish(Dish toSave) {
        String upsertDishSql = """
                    INSERT INTO dish (id, name, dish_type, selling_price)
                    VALUES (?, ?, ?::dish_type, ?)
                    ON CONFLICT (id) DO UPDATE
                    SET name = EXCLUDED.name,
                        dish_type = EXCLUDED.dish_type,
                        selling_price = EXCLUDED.selling_price
                    RETURNING id
                """;

        try (Connection conn = new DBConnection().getConnection()) {
            conn.setAutoCommit(false);
            Integer dishId;
            try (PreparedStatement ps = conn.prepareStatement(upsertDishSql)) {
                if (toSave.getId() != null) {
                    ps.setInt(1, toSave.getId());
                } else {
                    ps.setInt(1, getNextSerialValue(conn, "dish", "id"));
                }
                ps.setString(3, toSave.getName());
                ps.setString(4, toSave.getDishType().name());
                if (toSave.getSellingPrice() != null) {
                    ps.setDouble(2, toSave.getSellingPrice());
                } else {
                    ps.setNull(2, Types.DOUBLE);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    dishId = rs.getInt(1);
                }
            }

            List<DishIngredient> newDishIngredients = toSave.getDishIngredients();
            detachDishIngredients(conn, dishId, newDishIngredients);
            attachDishIngredients(conn, dishId, newDishIngredients);

            conn.commit();
            return findDishById(dishId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Ingredient> createIngredients(List<Ingredient> newIngredients) {
        if (newIngredients == null || newIngredients.isEmpty()) {
            return List.of();
        }
        List<Ingredient> savedIngredients = new ArrayList<>();
        DBConnection dbConnection = new DBConnection();
        Connection conn = dbConnection.getConnection();
        try {
            conn.setAutoCommit(false);
            String insertSql = """
                        INSERT INTO ingredient (id, name, category, price)
                        VALUES (?, ?, ?::ingredient_category, ?)
                        RETURNING id
                    """;
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                for (Ingredient ingredient : newIngredients) {
                    if (ingredient.getId() != null) {
                        ps.setInt(1, ingredient.getId());
                    } else {
                        ps.setInt(1, getNextSerialValue(conn, "ingredient", "id"));
                    }
                    ps.setString(2, ingredient.getName());
                    ps.setString(3, ingredient.getCategory().name());
                    ps.setDouble(4, ingredient.getPrice());

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        int generatedId = rs.getInt(1);
                        ingredient.setId(generatedId);
                        savedIngredients.add(ingredient);
                    }
                }
                conn.commit();
                return savedIngredients;
            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            dbConnection.closeConnection(conn);
        }
    }

    private void detachDishIngredients(Connection conn, Integer dishId, List<DishIngredient> dishIngredients)
            throws SQLException {
        if (dishIngredients == null || dishIngredients.isEmpty()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM dish_ingredient WHERE id_dish = ?")) {
                ps.setInt(1, dishId);
                ps.executeUpdate();
            }
            return;
        }

        String baseSql = """
                    DELETE FROM dish_ingredient
                    WHERE id_dish = ? AND id_ingredient NOT IN (%s)
                """;

        String inClause = dishIngredients.stream()
                .map(di -> "?")
                .collect(Collectors.joining(","));

        String sql = String.format(baseSql, inClause);

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dishId);
            int index = 2;
            for (DishIngredient dishIngredient : dishIngredients) {
                ps.setInt(index++, dishIngredient.getIngredient().getId());
            }
            ps.executeUpdate();
        }
    }

    private void attachDishIngredients(Connection conn, Integer dishId, List<DishIngredient> dishIngredients)
            throws SQLException {
        if (dishIngredients == null || dishIngredients.isEmpty()) {
            return;
        }

        String attachSql = """
                    INSERT INTO dish_ingredient (id_dish, id_ingredient, quantity_required, unit)
                    VALUES (?, ?, ?, ?)
                    ON CONFLICT (id_dish, id_ingredient) DO UPDATE
                    SET quantity_required = EXCLUDED.quantity_required,
                        unit = EXCLUDED.unit
                """;

        try (PreparedStatement ps = conn.prepareStatement(attachSql)) {
            for (DishIngredient dishIngredient : dishIngredients) {
                ps.setInt(1, dishId);
                ps.setInt(2, dishIngredient.getIngredient().getId());
                ps.setDouble(3, dishIngredient.getQuantityRequired());
                ps.setString(4, dishIngredient.getUnit());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private List<DishIngredient> findDishIngredientsByDishId(Integer idDish) {
        DBConnection dbConnection = new DBConnection();
        Connection connection = dbConnection.getConnection();
        List<DishIngredient> dishIngredients = new ArrayList<>();
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    """
                            select di.id as di_id, di.quantity_required, di.unit,
                                   i.id as i_id, i.name as i_name, i.category as i_category, i.price as i_price
                            from dish_ingredient di
                            join ingredient i on di.id_ingredient = i.id
                            where di.id_dish = ?;
                            """);
            preparedStatement.setInt(1, idDish);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                DishIngredient dishIngredient = new DishIngredient();
                dishIngredient.setId(resultSet.getInt("di_id"));
                dishIngredient.setQuantityRequired(resultSet.getDouble("quantity_required"));
                dishIngredient.setUnit(resultSet.getString("unit"));

                Ingredient ingredient = new Ingredient();
                ingredient.setId(resultSet.getInt("i_id"));
                ingredient.setName(resultSet.getString("i_name"));
                ingredient.setCategory(CategoryEnum.valueOf(resultSet.getString("i_category")));
                ingredient.setPrice(resultSet.getDouble("i_price"));
                dishIngredient.setIngredient(ingredient);

                dishIngredients.add(dishIngredient);
            }
            dbConnection.closeConnection(connection);
            return dishIngredients;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public DishIngredient saveDishIngredient(DishIngredient dishIngredient) {
        DBConnection dbConnection = new DBConnection();
        Connection connection = dbConnection.getConnection();
        try {
            String upsertSql = """
                    INSERT INTO dish_ingredient (id, id_dish, id_ingredient, quantity_required, unit)
                    VALUES (?, ?, ?, ?, ?)
                    ON CONFLICT (id) DO UPDATE
                    SET id_dish = EXCLUDED.id_dish,
                        id_ingredient = EXCLUDED.id_ingredient,
                        quantity_required = EXCLUDED.quantity_required,
                        unit = EXCLUDED.unit
                    RETURNING id
                    """;

            PreparedStatement ps = connection.prepareStatement(upsertSql);
            if (dishIngredient.getId() != null) {
                ps.setInt(1, dishIngredient.getId());
            } else {
                ps.setInt(1, getNextSerialValue(connection, "dish_ingredient", "id"));
            }
            ps.setInt(2, dishIngredient.getDish().getId());
            ps.setInt(3, dishIngredient.getIngredient().getId());
            ps.setDouble(4, dishIngredient.getQuantityRequired());
            ps.setString(5, dishIngredient.getUnit());

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                dishIngredient.setId(rs.getInt(1));
            }

            dbConnection.closeConnection(connection);
            return dishIngredient;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<DishIngredient> findAllDishIngredients() {
        DBConnection dbConnection = new DBConnection();
        Connection connection = dbConnection.getConnection();
        List<DishIngredient> dishIngredients = new ArrayList<>();
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    """
                            select di.id as di_id, di.id_dish, di.id_ingredient, di.quantity_required, di.unit,
                                   i.name as i_name, i.category as i_category, i.price as i_price,
                                   d.name as d_name
                            from dish_ingredient di
                            join ingredient i on di.id_ingredient = i.id
                            join dish d on di.id_dish = d.id
                            order by di.id;
                            """);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                DishIngredient dishIngredient = new DishIngredient();
                dishIngredient.setId(resultSet.getInt("di_id"));
                dishIngredient.setQuantityRequired(resultSet.getDouble("quantity_required"));
                dishIngredient.setUnit(resultSet.getString("unit"));

                Dish dish = new Dish();
                dish.setId(resultSet.getInt("id_dish"));
                dish.setName(resultSet.getString("d_name"));
                dishIngredient.setDish(dish);

                Ingredient ingredient = new Ingredient();
                ingredient.setId(resultSet.getInt("id_ingredient"));
                ingredient.setName(resultSet.getString("i_name"));
                ingredient.setCategory(CategoryEnum.valueOf(resultSet.getString("i_category")));
                ingredient.setPrice(resultSet.getDouble("i_price"));
                dishIngredient.setIngredient(ingredient);

                dishIngredients.add(dishIngredient);
            }
            dbConnection.closeConnection(connection);
            return dishIngredients;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public DishIngredient findDishIngredientById(Integer id) {
        DBConnection dbConnection = new DBConnection();
        Connection connection = dbConnection.getConnection();
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    """
                            select di.id as di_id, di.id_dish, di.id_ingredient, di.quantity_required, di.unit,
                                   i.name as i_name, i.category as i_category, i.price as i_price,
                                   d.name as d_name, d.dish_type as d_type
                            from dish_ingredient di
                            join ingredient i on di.id_ingredient = i.id
                            join dish d on di.id_dish = d.id
                            where di.id = ?;
                            """);
            preparedStatement.setInt(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                DishIngredient dishIngredient = new DishIngredient();
                dishIngredient.setId(resultSet.getInt("di_id"));
                dishIngredient.setQuantityRequired(resultSet.getDouble("quantity_required"));
                dishIngredient.setUnit(resultSet.getString("unit"));

                Dish dish = new Dish();
                dish.setId(resultSet.getInt("id_dish"));
                dish.setName(resultSet.getString("d_name"));
                dish.setDishType(DishTypeEnum.valueOf(resultSet.getString("d_type")));
                dishIngredient.setDish(dish);

                Ingredient ingredient = new Ingredient();
                ingredient.setId(resultSet.getInt("id_ingredient"));
                ingredient.setName(resultSet.getString("i_name"));
                ingredient.setCategory(CategoryEnum.valueOf(resultSet.getString("i_category")));
                ingredient.setPrice(resultSet.getDouble("i_price"));
                dishIngredient.setIngredient(ingredient);

                dbConnection.closeConnection(connection);
                return dishIngredient;
            }
            dbConnection.closeConnection(connection);
            throw new RuntimeException("DishIngredient not found " + id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private String getSerialSequenceName(Connection conn, String tableName, String columnName)
            throws SQLException {

        String sql = "SELECT pg_get_serial_sequence(?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tableName);
            ps.setString(2, columnName);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }
        }
        return null;
    }

    private int getNextSerialValue(Connection conn, String tableName, String columnName)
            throws SQLException {

        String sequenceName = getSerialSequenceName(conn, tableName, columnName);
        if (sequenceName == null) {
            throw new IllegalArgumentException(
                    "Any sequence found for " + tableName + "." + columnName
            );
        }
        updateSequenceNextValue(conn, tableName, columnName, sequenceName);

        String nextValSql = "SELECT nextval(?)";

        try (PreparedStatement ps = conn.prepareStatement(nextValSql)) {
            ps.setString(1, sequenceName);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void updateSequenceNextValue(Connection conn, String tableName, String columnName, String sequenceName) throws SQLException {
        String setValSql = String.format(
                "SELECT setval('%s', (SELECT COALESCE(MAX(%s), 0) FROM %s))",
                sequenceName, columnName, tableName
        );

        try (PreparedStatement ps = conn.prepareStatement(setValSql)) {
            ps.executeQuery();
        }
    }


    Ingredient saveIngredient(Ingredient toSave) {
        String upsertIngredientSql = """
                INSERT INTO ingredient (id, name, price, category
                VALUES (?, ?, ?, ?::dish_type
                ON CONFLICT (id) DO UPDATE
                SET name = EXCLUDED.category
                price = EXCLUDED.price
                RETURNING id
                """;

        try (Connection con = new DBConnection().getConnection()) {
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return toSave;
    }

    ;
}