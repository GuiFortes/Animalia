package model;

import java.time.LocalDateTime;

public class AchievementProgress {

    private final Achievement achievement;

    private final int currentValue;

    private final LocalDateTime unlockedAt;

    public AchievementProgress(
            Achievement achievement,
            int currentValue,
            LocalDateTime unlockedAt) {

        this.achievement = achievement;
        this.currentValue = currentValue;
        this.unlockedAt = unlockedAt;
    }

    public Achievement getAchievement() {
        return achievement;
    }

    public int getCurrentValue() {
        return currentValue;
    }

    public LocalDateTime getUnlockedAt() {
        return unlockedAt;
    }

    public boolean isUnlocked() {

        return unlockedAt != null;
    }

    public boolean meetsRequirement() {

        return currentValue >=
                achievement.getRequirementValue();
    }

    public double getPercentage() {

        int requiredValue =
                achievement.getRequirementValue();

        if (requiredValue <= 0 || isUnlocked()) {

            return 100.0;
        }

        double percentage =
                (double) currentValue / requiredValue * 100;

        return Math.min(100.0, percentage);
    }

    public int getRemainingValue() {

        if (isUnlocked()) {

            return 0;
        }

        return Math.max(
                0,
                achievement.getRequirementValue()
                        - currentValue
        );
    }
}