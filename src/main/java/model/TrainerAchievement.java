package model;

import java.time.LocalDateTime;

public class TrainerAchievement {

    private final int trainerId;
    private final int achievementId;

    private final LocalDateTime unlockedAt;

    public TrainerAchievement(
            int trainerId,
            int achievementId,
            LocalDateTime unlockedAt) {

        this.trainerId = trainerId;
        this.achievementId = achievementId;
        this.unlockedAt = unlockedAt;
    }

    public int getTrainerId() {
        return trainerId;
    }

    public int getAchievementId() {
        return achievementId;
    }

    public LocalDateTime getUnlockedAt() {
        return unlockedAt;
    }
}