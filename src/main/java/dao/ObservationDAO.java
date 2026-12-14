package dao;

import model.Observation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Locale;

import config.DatabaseConnection;

import model.ObservationHistoryEntry;
import model.enums.ObservationStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import model.HistoryFilter;
import model.PageResult;

import java.sql.Statement;


public class ObservationDAO {

    public int insert(
            Connection connection,
            Observation observation) throws SQLException {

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
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS
                     )) {

            statement.setInt(
                    1,
                    observation.getTrainerId()
            );

            statement.setObject(
                    2,
                    observation.getAnimalId(),
                    Types.INTEGER
            );

            statement.setObject(
                    3,
                    observation.getBreedId(),
                    Types.INTEGER
            );

            statement.setObject(
                    4,
                    observation.getVariantId(),
                    Types.INTEGER
            );

            statement.setString(
                    5,
                    observation.getPhotoUrl()
            );

            statement.setBigDecimal(
                    6,
                    observation.getConfidence()
            );

            statement.setObject(
                    7,
                    observation.getPhotoQuality(),
                    Types.INTEGER
            );

            statement.setString(
                    8,
                    observation.getStatus()
                            .name()
                            .toLowerCase(Locale.ROOT)
            );

            statement.setInt(
                    9,
                    observation.getXpEarned()
            );

            statement.setBoolean(
                    10,
                    observation.isFavorite()
            );

            int affectedRows = statement.executeUpdate();

            if (affectedRows != 1) {

                throw new SQLException(
                        "Não foi possível inserir a observação."
                );
            }

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {

                    int generatedId = keys.getInt(1);

                    observation.setId(generatedId);

                    return generatedId;
                }
            }

            throw new SQLException(
                    "Não foi possível recuperar o ID da observação."
            );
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

    private Observation mapObservation(ResultSet result)
            throws SQLException {

        return new Observation(
                result.getInt("id"),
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

                result.getBoolean("is_favorite"),

                result.getObject(
                        "created_at",
                        LocalDateTime.class
                )
        );
    }

    private ObservationHistoryEntry mapHistoryEntry(
            ResultSet result) throws SQLException {

        Observation observation = mapObservation(result);

        return new ObservationHistoryEntry(
                observation,
                result.getString("animal_name"),
                result.getString("breed_name"),
                result.getString("variant_name")
        );
    }

    public PageResult<ObservationHistoryEntry> findHistory(
            int trainerId,
            HistoryFilter filter,
            int page,
            int pageSize) throws SQLException {

        if (page < 1) {

            throw new IllegalArgumentException(
                    "A página deve ser maior que zero."
            );
        }

        if (pageSize < 1 || pageSize > 100) {

            throw new IllegalArgumentException(
                    "Quantidade por página inválida."
            );
        }

        long offset = (long) (page - 1) * pageSize;

        List<ObservationHistoryEntry> history =
                new ArrayList<>();

        List<Object> parameters = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
            SELECT
                o.*,
                a.name AS animal_name,
                b.name AS breed_name,
                v.name AS variant_name

            FROM observations o

            LEFT JOIN animals a
                ON o.animal_id = a.id

            LEFT JOIN breeds b
                ON o.breed_id = b.id

            LEFT JOIN variants v
                ON o.variant_id = v.id
            """);

        appendHistoryFilters(
                sql, parameters, trainerId, filter
        );

        sql.append(" ORDER BY ")
                .append(getHistoryOrderBy(filter));

        sql.append(" LIMIT ? OFFSET ?");

        parameters.add(pageSize);
        parameters.add(offset);

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql.toString())
        ) {

            bindParameters(statement, parameters);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    history.add(mapHistoryEntry(result));
                }
            }

            long totalItems = countHistory(
                    connection, trainerId, filter
            );

            return new PageResult<>(
                    history,
                    page,
                    pageSize,
                    totalItems
            );
        }
    }

    private void appendHistoryFilters(
            StringBuilder sql,
            List<Object> parameters,
            int trainerId,
            HistoryFilter filter) {

        sql.append(" WHERE o.trainer_id = ?");

        parameters.add(trainerId);

        if (filter.getAnimalId() != null) {

            sql.append(" AND o.animal_id = ?");

            parameters.add(filter.getAnimalId());
        }

        if (filter.getStatus() != null) {

            sql.append(" AND o.status = ?");

            parameters.add(
                    filter.getStatus()
                            .name()
                            .toLowerCase(Locale.ROOT)
            );
        }

        if (filter.isFavoritesOnly()) {

            sql.append(" AND o.is_favorite = TRUE");
        }

        if (filter.getStartDate() != null) {

            sql.append(" AND o.created_at >= ?");

            parameters.add(
                    filter.getStartDate().atStartOfDay()
            );
        }

        if (filter.getEndDate() != null) {

            sql.append(" AND o.created_at < ?");

            parameters.add(
                    filter.getEndDate()
                            .plusDays(1)
                            .atStartOfDay()
            );
        }
    }

    private String getHistoryOrderBy(HistoryFilter filter) {

        return switch (filter.getSort()) {

            case NEWEST_FIRST ->
                    "o.created_at DESC, o.id DESC";

            case OLDEST_FIRST ->
                    "o.created_at ASC, o.id ASC";

            case HIGHEST_XP ->
                    "o.xp_earned DESC, o.id DESC";

            case LOWEST_XP ->
                    "o.xp_earned ASC, o.id DESC";
        };
    }

    private void bindParameters(
            PreparedStatement statement,
            List<Object> parameters) throws SQLException {

        for (int i = 0; i < parameters.size(); i++) {

            statement.setObject(
                    i + 1,
                    parameters.get(i)
            );
        }
    }

    private long countHistory(
            Connection connection,
            int trainerId,
            HistoryFilter filter) throws SQLException {

        List<Object> parameters = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
            SELECT COUNT(*) AS total
            FROM observations o
            """);

        appendHistoryFilters(
                sql, parameters, trainerId, filter
        );

        try (PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {

            bindParameters(statement, parameters);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return result.getLong("total");
                }
            }
        }

        return 0;
    }

    public boolean updateFavorite(
            int trainerId,
            int observationId,
            boolean favorite) throws SQLException {

        String sql = """
            UPDATE observations
            SET is_favorite = ?
            WHERE id = ?
            AND trainer_id = ?
            """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setBoolean(1, favorite);
            statement.setInt(2, observationId);
            statement.setInt(3, trainerId);

            int affectedRows = statement.executeUpdate();

            return affectedRows > 0;
        }
    }

    public ObservationHistoryEntry findHistoryEntryById(
            int trainerId,
            int observationId) throws SQLException {

        String sql = """
            SELECT
                o.*,
                a.name AS animal_name,
                b.name AS breed_name,
                v.name AS variant_name

            FROM observations o

            LEFT JOIN animals a
                ON o.animal_id = a.id

            LEFT JOIN breeds b
                ON o.breed_id = b.id

            LEFT JOIN variants v
                ON o.variant_id = v.id

            WHERE o.id = ?
            AND o.trainer_id = ?
            """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, observationId);
            statement.setInt(2, trainerId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return mapHistoryEntry(result);
                }
            }
        }

        return null;
    }
}