package dao;

import config.DatabaseConnection;
import model.Trainer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

public class TrainerDAO {

    public void insert(Trainer trainer) throws SQLException {

        String sql = """
                INSERT INTO trainers
                (username, email, password_hash)
                VALUES (?, ?, ?)
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, trainer.getUsername());
            statement.setString(2, trainer.getEmail());
            statement.setString(3, trainer.getPasswordHash());

            statement.executeUpdate();
        }
    }

    public Trainer findByEmail(String email) throws SQLException {

        String sql = "SELECT * FROM trainers WHERE email = ?";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return new Trainer(
                            result.getInt("id"),
                            result.getString("username"),
                            result.getString("email"),
                            result.getString("password_hash"),
                            result.getString("avatar_url"),
                            result.getString("bio"),
                            result.getInt("xp"),
                            result.getInt("level")
                    );
                }
            }
        }

        return null;
    }

    public boolean updateProfile(int id, String username, String bio)
            throws SQLException {

        String sql = """
            UPDATE trainers
            SET username = ?, bio = ?
            WHERE id = ?
            """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, username);
            statement.setString(2, bio);
            statement.setInt(3, id);

            int affectedRows = statement.executeUpdate();

            return affectedRows > 0;
        }
    }

    public int findXpForUpdate(
            Connection connection, int trainerId)
            throws SQLException {

        String sql = """
            SELECT xp
            FROM trainers
            WHERE id = ?
            FOR UPDATE
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, trainerId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("xp");
                }
            }
        }

        throw new SQLException("Treinador não encontrado.");
    }

    public void updateProgress(
            Connection connection,
            int trainerId,
            int xp,
            int level) throws SQLException {

        String sql = """
            UPDATE trainers
            SET xp = ?, level = ?
            WHERE id = ?
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, xp);
            statement.setInt(2, level);
            statement.setInt(3, trainerId);

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException(
                        "Não foi possível atualizar o treinador."
                );
            }
        }
    }
}