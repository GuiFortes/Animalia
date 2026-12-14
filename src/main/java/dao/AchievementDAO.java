package dao;

import config.DatabaseConnection;

import model.Achievement;
import model.TrainerAchievement;
import model.enums.RequirementType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.EnumMap;

public class AchievementDAO {

    private Achievement mapAchievement(ResultSet result)
            throws SQLException {

        return new Achievement(

                result.getInt("id"),

                result.getString("name"),

                result.getString("description"),

                result.getString("icon_url"),

                RequirementType.valueOf(
                        result.getString("requirement_type")
                                .toUpperCase(Locale.ROOT)
                ),

                result.getInt("requirement_value"),

                result.getInt("xp_reward")
        );
    }

    public List<Achievement> findAll(Connection connection)
            throws SQLException {

        List<Achievement> achievements = new ArrayList<>();

        String sql = """
            SELECT *
            FROM achievements
            ORDER BY requirement_type,
                     requirement_value,
                     id
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                achievements.add(
                        mapAchievement(result)
                );
            }
        }

        return achievements;
    }

    public Achievement findById(int achievementId)
            throws SQLException {

        String sql = """
            SELECT *
            FROM achievements
            WHERE id = ?
            """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, achievementId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return mapAchievement(result);
                }
            }
        }

        return null;
    }

    public List<TrainerAchievement> findUnlockedByTrainer(
            Connection connection,
            int trainerId) throws SQLException {

        List<TrainerAchievement> unlocked =
                new ArrayList<>();

        String sql = """
            SELECT *
            FROM trainer_achievements
            WHERE trainer_id = ?
            ORDER BY unlocked_at DESC,
                     achievement_id DESC
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, trainerId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    unlocked.add(
                            new TrainerAchievement(

                                    result.getInt("trainer_id"),

                                    result.getInt("achievement_id"),

                                    result.getObject(
                                            "unlocked_at",
                                            LocalDateTime.class
                                    )
                            )
                    );
                }
            }
        }

        return unlocked;
    }

    public List<TrainerAchievement> findUnlockedByTrainer(
            int trainerId) throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            return findUnlockedByTrainer(
                    connection,
                    trainerId
            );
        }
    }

    public boolean unlock(
            Connection connection,
            int trainerId,
            int achievementId) throws SQLException {

        String sql = """
            INSERT INTO trainer_achievements (
                trainer_id,
                achievement_id
            )
            VALUES (?, ?)
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, trainerId);

            statement.setInt(2, achievementId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {

                return false;
            }

            throw e;
        }
    }

    public List<Achievement> findAll()
            throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            return findAll(connection);
        }
    }

    public Map<RequirementType, Integer> getRequirementProgress(
            Connection connection,
            int trainerId) throws SQLException {

        Map<RequirementType, Integer> progress =
                new EnumMap<>(RequirementType.class);

        String sql = """
            SELECT
                COUNT(DISTINCT o.animal_id) AS species,
                COUNT(DISTINCT o.variant_id) AS variants,
                COUNT(o.id) AS observations,
                t.level AS trainer_level

            FROM trainers t

            LEFT JOIN observations o
                ON o.trainer_id = t.id
                AND o.status = 'approved'

            WHERE t.id = ?

            GROUP BY t.id, t.level
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, trainerId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    progress.put(
                            RequirementType.SPECIES,
                            result.getInt("species")
                    );

                    progress.put(
                            RequirementType.VARIANTS,
                            result.getInt("variants")
                    );

                    progress.put(
                            RequirementType.OBSERVATIONS,
                            result.getInt("observations")
                    );

                    progress.put(
                            RequirementType.LEVEL,
                            result.getInt("trainer_level")
                    );

                } else {

                    throw new SQLException(
                            "Treinador não encontrado."
                    );
                }
            }
        }

        return progress;
    }
}