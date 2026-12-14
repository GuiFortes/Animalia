package model;

public class AchievementStatistics {

    private final int totalAchievements;
    private final int unlockedAchievements;
    private final int totalXpEarned;

    public AchievementStatistics(
            int totalAchievements,
            int unlockedAchievements,
            int totalXpEarned) {

        this.totalAchievements = totalAchievements;

        this.unlockedAchievements = unlockedAchievements;

        this.totalXpEarned = totalXpEarned;
    }

    public int getTotalAchievements() {
        return totalAchievements;
    }

    public int getUnlockedAchievements() {
        return unlockedAchievements;
    }

    public int getLockedAchievements() {

        return totalAchievements - unlockedAchievements;
    }

    public int getTotalXpEarned() {
        return totalXpEarned;
    }

    public double getCompletionPercentage() {

        if (totalAchievements == 0) {
            return 0;
        }

        return (double) unlockedAchievements
                / totalAchievements * 100;
    }
}