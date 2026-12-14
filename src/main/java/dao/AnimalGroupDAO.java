package dao;

import config.DatabaseConnection;
import model.AnimalGroup;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AnimalGroupDAO {

    public List<AnimalGroup> findAll() throws SQLException {

        List<AnimalGroup> groups = new ArrayList<>();

        String sql = """
                SELECT * FROM animal_groups
                ORDER BY name
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                groups.add(new AnimalGroup(
                        result.getInt("id"),
                        result.getString("name")
                ));
            }
        }

        return groups;
    }
}