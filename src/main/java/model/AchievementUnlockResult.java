package model;

import java.util.List;

public class AchievementUnlockResult {

    private final List<Achievement> unlockedAchievements;

    public AchievementUnlockResult(
            List<Achievement> unlockedAchievements) {

        this.unlockedAchievements =
                List.copyOf(unlockedAchievements);
    }

    public List<Achievement> getUnlockedAchievements() {

        return unlockedAchievements;
    }

    public int getTotalXp() {

        return unlockedAchievements.stream()
                .mapToInt(Achievement::getXpReward)
                .sum();
    }

    public int getTotalUnlocked() {

        return unlockedAchievements.size();
    }

    public boolean hasNewAchievements() {

        return !unlockedAchievements.isEmpty();
    }
}