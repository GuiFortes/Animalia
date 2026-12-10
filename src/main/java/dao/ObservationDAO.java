package dao;

import model.Observation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Locale;

public class ObservationDAO {

    public void insert(Connection connection, Observation observation)
            throws SQLException {

        String sql = """
            INSERT INTO observations (
                trainer_id,
                animal_id,
                breed_id,
                variant_id,
                photo_url,
                confidence,
                photo_quality,
                status,
                xp_earned,
                is_favorite
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, observation.getTrainerId());

            statement.setObject(2, observation.getAnimalId(), Types.INTEGER);
            statement.setObject(3, observation.getBreedId(), Types.INTEGER);
            statement.setObject(4, observation.getVariantId(), Types.INTEGER);

            statement.setString(5, observation.getPhotoUrl());
            statement.setBigDecimal(6, observation.getConfidence());

            statement.setObject(7, observation.getPhotoQuality(), Types.INTEGER);

            statement.setString(8,
                    observation.getStatus().name().toLowerCase(Locale.ROOT));

            statement.setInt(9, observation.getXpEarned());
            statement.setBoolean(10, observation.isFavorite());

            statement.executeUpdate();
        }
    }

    public boolean hasDiscoveredAnimal(
            Connection connection, int trainerId, int animalId)
            throws SQLException {

        String sql = """
            SELECT 1
            FROM observations
            WHERE trainer_id = ?
              AND animal_id = ?
              AND status = 'approved'
            LIMIT 1
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, trainerId);
            statement.setInt(2, animalId);

            try (ResultSet result = statement.executeQuery()) {

                return result.next();
            }
        }
    }

    public boolean hasDiscoveredBreed(
            Connection connection, int trainerId, int breedId)
            throws SQLException {

        String sql = """
            SELECT 1
            FROM observations
            WHERE trainer_id = ?
              AND breed_id = ?
              AND status = 'approved'
            LIMIT 1
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, trainerId);
            statement.setInt(2, breedId);

            try (ResultSet result = statement.executeQuery()) {

                return result.next();
            }
        }
    }

    public boolean hasDiscoveredVariant(
            Connection connection, int trainerId, int variantId)
            throws SQLException {

        String sql = """
            SELECT 1
            FROM observations
            WHERE trainer_id = ?
              AND variant_id = ?
              AND status = 'approved'
            LIMIT 1
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, trainerId);
            statement.setInt(2, variantId);

            try (ResultSet result = statement.executeQuery()) {

                return result.next();
            }
        }
    }
}