package dao;

import config.DatabaseConnection;
import model.Animal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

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

                Animal animal = new Animal(
                        result.getInt("id"),
                        result.getInt("group_id"),
                        result.getString("name"),
                        result.getString("scientific_name"),
                        result.getString("description"),
                        result.getString("habitat"),
                        result.getString("diet"),
                        result.getString("rarity"),
                        result.getString("image_url")
                );

                animals.add(animal);
            }
        }

        return animals;
    }
}