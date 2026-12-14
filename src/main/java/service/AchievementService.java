package service;

import config.DatabaseConnection;

import dao.AchievementDAO;

import model.Achievement;
import model.AchievementProgress;
import model.TrainerAchievement;

import model.enums.RequirementType;

import java.sql.Connection;
import java.sql.SQLException;

import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import model.AchievementUnlockResult;

import dao.TrainerDAO;

import model.AchievementRewardResult;
import model.Trainer;
import model.AchievementStatistics;

import model.enums.AchievementFilter;
import model.enums.AchievementSort;

import java.util.Comparator;

public class AchievementService {

    private final AchievementDAO achievementDAO =
            new AchievementDAO();

    private final TrainerDAO trainerDAO =
            new TrainerDAO();

    private final XpService xpService =
            new XpService();

    private Map<Integer, LocalDateTime> mapUnlockedAchievements(
            List<TrainerAchievement> unlocked) {

        Map<Integer, LocalDateTime> unlockedMap =
                new HashMap<>();

        for (TrainerAchievement entry : unlocked) {

            unlockedMap.put(
                    entry.getAchievementId(),
                    entry.getUnlockedAt()
            );
        }

        return unlockedMap;
    }

    public List<AchievementProgress> getAchievements(
            Connection connection,
            int trainerId) throws SQLException {

        List<Achievement> achievements =
                achievementDAO.findAll(connection);

        List<TrainerAchievement> unlocked =
                achievementDAO.findUnlockedByTrainer(
                        connection,
                        trainerId
                );

        Map<Integer, LocalDateTime> unlockedMap =
                mapUnlockedAchievements(unlocked);

        Map<RequirementType, Integer> progress =
                achievementDAO.getRequirementProgress(
                        connection,
                        trainerId
                );

        List<AchievementProgress> entries =
                new ArrayList<>();

        for (Achievement achievement : achievements) {

            int currentValue = progress.getOrDefault(
                    achievement.getRequirementType(),
                    0
            );

            LocalDateTime unlockedAt =
                    unlockedMap.get(achievement.getId());

            AchievementProgress entry =
                    new AchievementProgress(
                            achievement,
                            currentValue,
                            unlockedAt
                    );

            entries.add(entry);
        }

        return entries;
    }

    public List<AchievementProgress> getAchievements(
            int trainerId) throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            return getAchievements(
                    connection,
                    trainerId
            );
        }
    }

    public List<AchievementProgress> getEligibleAchievements(
            Connection connection,
            int trainerId) throws SQLException {

        return getAchievements(connection, trainerId)
                .stream()
                .filter(entry -> !entry.isUnlocked())
                .filter(AchievementProgress::meetsRequirement)
                .toList();
    }

    public AchievementUnlockResult unlockEligibleAchievements(
            Connection connection,
            int trainerId) throws SQLException {

        if (connection.getAutoCommit()) {

            throw new IllegalStateException(
                    "O desbloqueio exige uma transação."
            );
        }

        List<AchievementProgress> eligible =
                getEligibleAchievements(
                        connection,
                        trainerId
                );

        List<Achievement> newlyUnlocked =
                new ArrayList<>();

        for (AchievementProgress entry : eligible) {

            Achievement achievement =
                    entry.getAchievement();

            boolean unlocked = achievementDAO.unlock(
                    connection,
                    trainerId,
                    achievement.getId()
            );

            if (unlocked) {

                newlyUnlocked.add(achievement);
            }
        }

        return new AchievementUnlockResult(
                newlyUnlocked
        );
    }

    public AchievementRewardResult processAchievements(
            Connection connection,
            int trainerId) throws SQLException {

        if (connection.getAutoCommit()) {

            throw new IllegalStateException(
                    "O processamento exige uma transação."
            );
        }

        int previousXp = trainerDAO.findXpForUpdate(
                connection,
                trainerId
        );

        int previousLevel =
                xpService.calculateLevel(previousXp);

        int currentXp = previousXp;

        int currentLevel = previousLevel;

        List<Achievement> allUnlocked =
                new ArrayList<>();

        while (true) {

            AchievementUnlockResult result =
                    unlockEligibleAchievements(
                            connection,
                            trainerId
                    );

            if (!result.hasNewAchievements()) {

                break;
            }

            allUnlocked.addAll(
                    result.getUnlockedAchievements()
            );

            currentXp += result.getTotalXp();

            currentLevel =
                    xpService.calculateLevel(currentXp);

            trainerDAO.updateProgress(
                    connection,
                    trainerId,
                    currentXp,
                    currentLevel
            );
        }

        return new AchievementRewardResult(
                allUnlocked,
                previousXp,
                currentXp,
                previousLevel,
                currentLevel
        );
    }

    public AchievementRewardResult processAchievements(
            Trainer trainer) throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                AchievementRewardResult result =
                        processAchievements(
                                connection,
                                trainer.getId()
                        );

                connection.commit();

                trainer.updateProgress(
                        result.getFinalXp(),
                        result.getFinalLevel()
                );

                return result;

            } catch (SQLException | RuntimeException e) {

                connection.rollback();

                throw e;
            }
        }
    }
    public AchievementStatistics getStatistics(
            List<AchievementProgress> entries) {

        int unlocked = (int) entries.stream()
                .filter(AchievementProgress::isUnlocked)
                .count();

        int totalXp = entries.stream()
                .filter(AchievementProgress::isUnlocked)
                .mapToInt(entry ->
                        entry.getAchievement().getXpReward()
                )
                .sum();

        return new AchievementStatistics(
                entries.size(),
                unlocked,
                totalXp
        );
    }

    public List<AchievementProgress> filterByStatus(
            List<AchievementProgress> entries,
            AchievementFilter filter) {

        return switch (filter) {

            case ALL -> entries;

            case UNLOCKED -> entries.stream()
                    .filter(AchievementProgress::isUnlocked)
                    .toList();

            case LOCKED -> entries.stream()
                    .filter(entry -> !entry.isUnlocked())
                    .toList();
        };
    }

    public List<AchievementProgress> filterByRequirement(
            List<AchievementProgress> entries,
            RequirementType requirementType) {

        if (requirementType == null) {

            return entries;
        }

        return entries.stream()
                .filter(entry ->
                        entry.getAchievement()
                                .getRequirementType()
                                == requirementType
                )
                .toList();
    }

    public List<AchievementProgress> sortAchievements(
            List<AchievementProgress> entries,
            AchievementSort sort) {

        Comparator<AchievementProgress> comparator =
                switch (sort) {

                    case NAME -> Comparator.comparing(
                            entry -> entry.getAchievement().getName(),
                            String.CASE_INSENSITIVE_ORDER
                    );

                    case PROGRESS -> Comparator.comparingDouble(
                            AchievementProgress::getPercentage
                    ).reversed();

                    case HIGHEST_XP -> Comparator.comparingInt(
                            (AchievementProgress entry) ->
                                    entry.getAchievement().getXpReward()
                    ).reversed();

                    case RECENTLY_UNLOCKED -> Comparator.comparing(
                            AchievementProgress::getUnlockedAt,
                            Comparator.nullsLast(
                                    Comparator.reverseOrder()
                            )
                    );
                };

        return entries.stream()
                .sorted(comparator)
                .toList();
    }
}