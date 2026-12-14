package dao;

import config.DatabaseConnection;
import model.Variant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VariantDAO {

    public List<Variant> findByAnimalId(int animalId)
            throws SQLException {

        List<Variant> variants = new ArrayList<>();

        String sql = """
                SELECT * FROM variants
                WHERE animal_id = ?
                ORDER BY name
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, animalId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    variants.add(new Variant(
                            result.getInt("id"),
                            result.getInt("animal_id"),
                            result.getObject("breed_id", Integer.class),
                            result.getString("name"),
                            result.getString("image_url")
                    ));
                }
            }
        }

        return variants;
    }

    public Variant findById(int id) throws SQLException {

        String sql = """
            SELECT * FROM variants
            WHERE id = ?
            """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return new Variant(
                            result.getInt("id"),
                            result.getInt("animal_id"),
                            result.getObject("breed_id", Integer.class),
                            result.getString("name"),
                            result.getString("image_url")
                    );
                }
            }
        }

        return null;
    }
}