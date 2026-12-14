package dao;

import config.DatabaseConnection;

import model.Card;
import model.CardDetails;
import model.Animal;
import model.Observation;

import model.enums.Rarity;
import model.enums.ObservationStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CardDAO {

    private static final String BASE_QUERY = """
        SELECT
            c.id AS card_id,
            c.observation_id,
            c.rarity AS card_rarity,
            c.is_favorite AS card_favorite,
            c.created_at AS card_created_at,
            c.updated_at AS card_updated_at,

            o.id AS obs_id,
            o.trainer_id,
            o.animal_id,
            o.breed_id,
            o.variant_id,
            o.photo_url,
            o.confidence,
            o.photo_quality,
            o.status,
            o.xp_earned,
            o.is_favorite AS obs_favorite,
            o.created_at AS obs_created_at,

            a.id AS species_id,
            a.group_id,
            a.name AS animal_name,
            a.scientific_name,
            a.description,
            a.habitat,
            a.diet,
            a.rarity AS animal_rarity,
            a.image_url,

            g.name AS group_name,
            b.name AS breed_name,
            v.name AS variant_name

        FROM cards c

        INNER JOIN observations o
            ON c.observation_id = o.id

        INNER JOIN animals a
            ON o.animal_id = a.id

        INNER JOIN animal_groups g
            ON a.group_id = g.id

        LEFT JOIN breeds b
            ON o.breed_id = b.id

        LEFT JOIN variants v
            ON o.variant_id = v.id
        """;

    private Card mapCard(ResultSet result)
            throws SQLException {

        return new Card(

                result.getInt("card_id"),

                result.getInt("observation_id"),

                Rarity.valueOf(
                        result.getString("card_rarity")
                                .toUpperCase(Locale.ROOT)
                ),

                result.getBoolean("card_favorite"),

                result.getObject(
                        "card_created_at",
                        LocalDateTime.class
                ),

                result.getObject(
                        "card_updated_at",
                        LocalDateTime.class
                )
        );
    }

    private CardDetails mapCardDetails(ResultSet result)
            throws SQLException {

        Card card = mapCard(result);

        Observation observation = new Observation(

                result.getInt("obs_id"),

                result.getInt("trainer_id"),

                result.getObject("animal_id", Integer.class),

                result.getObject("breed_id", Integer.class),

                result.getObject("variant_id", Integer.class),

                result.getString("photo_url"),

                result.getBigDecimal("confidence"),

                result.getObject("photo_quality", Integer.class),

                ObservationStatus.valueOf(
                        result.getString("status")
                                .toUpperCase(Locale.ROOT)
                ),

                result.getInt("xp_earned"),

                result.getBoolean("obs_favorite"),

                result.getObject(
                        "obs_created_at",
                        LocalDateTime.class
                )
        );

        Animal animal = new Animal(

                result.getInt("species_id"),

                result.getInt("group_id"),

                result.getString("animal_name"),

                result.getString("scientific_name"),

                result.getString("description"),

                result.getString("habitat"),

                result.getString("diet"),

                Rarity.valueOf(
                        result.getString("animal_rarity")
                                .toUpperCase(Locale.ROOT)
                ),

                result.getString("image_url")
        );

        return new CardDetails(

                card,

                observation,

                animal,

                result.getString("group_name"),

                result.getString("breed_name"),

                result.getString("variant_name")
        );
    }

    public boolean insert(
            Connection connection,
            int observationId,
            Rarity rarity) throws SQLException {

        String sql = """
            INSERT INTO cards (
                observation_id,
                rarity
            )

            SELECT id, ?
            FROM observations

            WHERE id = ?
                AND status = 'approved'
                AND animal_id IS NOT NULL
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(
                    1,
                    rarity.name().toLowerCase(Locale.ROOT)
            );

            statement.setInt(2, observationId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                return false;
            }

            throw e;
        }
    }

    public CardDetails findByObservationId(
            Connection connection,
            int observationId) throws SQLException {

        String sql = BASE_QUERY + """
            WHERE c.observation_id = ?
                AND o.status = 'approved'
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, observationId);

            try (ResultSet result =
                         statement.executeQuery()) {

                if (result.next()) {

                    return mapCardDetails(result);
                }
            }
        }

        return null;
    }

    public List<CardDetails> findAllByTrainer(
            int trainerId) throws SQLException {

        List<CardDetails> cards = new ArrayList<>();

        String sql = BASE_QUERY + """
            WHERE o.trainer_id = ?
                AND o.status = 'approved'

            ORDER BY c.created_at DESC, c.id DESC
            """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, trainerId);

            try (ResultSet result =
                         statement.executeQuery()) {

                while (result.next()) {

                    cards.add(mapCardDetails(result));
                }
            }
        }

        return cards;
    }

    public CardDetails findById(
            int trainerId,
            int cardId) throws SQLException {

        String sql = BASE_QUERY + """
            WHERE c.id = ?
                AND o.trainer_id = ?
                AND o.status = 'approved'
            """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, cardId);

            statement.setInt(2, trainerId);

            try (ResultSet result =
                         statement.executeQuery()) {

                if (result.next()) {

                    return mapCardDetails(result);
                }
            }
        }

        return null;
    }

    public boolean updateFavorite(
            int trainerId,
            int cardId,
            boolean favorite) throws SQLException {

        String sql = """
            UPDATE cards c

            INNER JOIN observations o
                ON c.observation_id = o.id

            SET c.is_favorite = ?

            WHERE c.id = ?
                AND o.trainer_id = ?
                AND o.status = 'approved'
            """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setBoolean(1, favorite);

            statement.setInt(2, cardId);

            statement.setInt(3, trainerId);

            return statement.executeUpdate() > 0;
        }
    }


}