package dao;

import config.DatabaseConnection;
import model.Breed;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BreedDAO {

    public List<Breed> findByAnimalId(int animalId)
            throws SQLException {

        List<Breed> breeds = new ArrayList<>();

        String sql = """
                SELECT * FROM breeds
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

                    breeds.add(new Breed(
                            result.getInt("id"),
                            result.getInt("animal_id"),
                            result.getString("name")
                    ));
                }
            }
        }

        return breeds;
    }

    public Breed findById(int id) throws SQLException {

        String sql = """
            SELECT * FROM breeds
            WHERE id = ?
            """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return new Breed(
                            result.getInt("id"),
                            result.getInt("animal_id"),
                            result.getString("name")
                    );
                }
            }
        }

        return null;
    }
}