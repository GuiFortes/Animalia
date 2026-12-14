package model;

import java.util.List;

public class AchievementRewardResult {

    private final List<Achievement> unlockedAchievements;

    private final int previousXp;
    private final int finalXp;

    private final int previousLevel;
    private final int finalLevel;

    public AchievementRewardResult(
            List<Achievement> unlockedAchievements,
            int previousXp,
            int finalXp,
            int previousLevel,
            int finalLevel) {

        this.unlockedAchievements =
                List.copyOf(unlockedAchievements);

        this.previousXp = previousXp;
        this.finalXp = finalXp;

        this.previousLevel = previousLevel;
        this.finalLevel = finalLevel;
    }

    public List<Achievement> getUnlockedAchievements() {
        return unlockedAchievements;
    }

    public int getPreviousXp() {
        return previousXp;
    }

    public int getFinalXp() {
        return finalXp;
    }

    public int getPreviousLevel() {
        return previousLevel;
    }

    public int getFinalLevel() {
        return finalLevel;
    }

    public int getTotalXp() {
        return finalXp - previousXp;
    }

    public int getTotalUnlocked() {
        return unlockedAchievements.size();
    }

    public boolean hasNewAchievements() {
        return !unlockedAchievements.isEmpty();
    }

    public boolean hasLeveledUp() {
        return finalLevel > previousLevel;
    }

    public int getLevelsGained() {
        return finalLevel - previousLevel;
    }
}