package dao;

import config.DatabaseConnection;
import model.Animal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import model.enums.Rarity;
import java.util.Locale;

public class AnimalDAO {

    public List<Animal> findAll() throws SQLException {

        List<Animal> animals = new ArrayList<>();

        String sql = "SELECT * FROM animals ORDER BY name";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {
                animals.add(mapAnimal(result));
            }
        }

        return animals;
    }

    private Animal mapAnimal(ResultSet result) throws SQLException {

        return new Animal(
                result.getInt("id"),
                result.getInt("group_id"),
                result.getString("name"),
                result.getString("scientific_name"),
                result.getString("description"),
                result.getString("habitat"),
                result.getString("diet"),
                Rarity.valueOf(
                        result.getString("rarity").toUpperCase(Locale.ROOT)
                ),
                result.getString("image_url")
        );
    }

    public List<Animal> findByName(String name) throws SQLException {

        List<Animal> animals = new ArrayList<>();

        String sql = """
            SELECT * FROM animals
            WHERE name LIKE ?
            OR scientific_name LIKE ?
            ORDER BY name
            """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            String search = "%" + name + "%";

            statement.setString(1, search);
            statement.setString(2, search);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    animals.add(mapAnimal(result));
                }
            }
        }

        return animals;
    }

    public List<Animal> findByRarity(Rarity rarity)
            throws SQLException {

        List<Animal> animals = new ArrayList<>();

        String sql = """
            SELECT * FROM animals
            WHERE rarity = ?
            ORDER BY name
            """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    rarity.name().toLowerCase(Locale.ROOT)
            );

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    animals.add(mapAnimal(result));
                }
            }
        }

        return animals;
    }

    public Animal findById(int id) throws SQLException {

        String sql = "SELECT * FROM animals WHERE id = ?";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapAnimal(result);
                }
            }
        }

        return null;
    }

    public String findGroupName(int animalId)
            throws SQLException {

        String sql = """
            SELECT g.name AS group_name
            FROM animals a
            INNER JOIN animal_groups g
                ON a.group_id = g.id
            WHERE a.id = ?
            """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, animalId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getString("group_name");
                }
            }
        }

        return null;
    }

    public List<Animal> findByGroup(int groupId)
            throws SQLException {

        List<Animal> animals = new ArrayList<>();

        String sql = """
            SELECT * FROM animals
            WHERE group_id = ?
            ORDER BY name
            """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, groupId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    animals.add(mapAnimal(result));
                }
            }
        }

        return animals;
    }
}