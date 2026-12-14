package model;

import java.util.List;

public class DiscoveryResult {

    private final int discoveryXp;

    private final int previousXp;
    private final int finalXp;

    private final int previousLevel;
    private final int finalLevel;

    private final AchievementRewardResult achievementResult;
    private final CardDetails generatedCard;

    public DiscoveryResult(
            int discoveryXp,
            int previousXp,
            int finalXp,
            int previousLevel,
            int finalLevel,
            AchievementRewardResult achievementResult,
            CardDetails generatedCard) {

        this.discoveryXp = discoveryXp;
        this.previousXp = previousXp;
        this.finalXp = finalXp;
        this.previousLevel = previousLevel;
        this.finalLevel = finalLevel;
        this.achievementResult = achievementResult;
        this.generatedCard = generatedCard;
    }

    public int getDiscoveryXp() {
        return discoveryXp;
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

    public int getAchievementXp() {
        return achievementResult.getTotalXp();
    }

    public int getTotalXp() {
        return discoveryXp + getAchievementXp();
    }

    public List<Achievement> getUnlockedAchievements() {

        return achievementResult.getUnlockedAchievements();
    }

    public boolean hasNewAchievements() {

        return achievementResult.hasNewAchievements();
    }

    public boolean hasLeveledUp() {

        return finalLevel > previousLevel;
    }

    public int getLevelsGained() {

        return finalLevel - previousLevel;
    }

    public CardDetails getGeneratedCard() {
        return generatedCard;
    }

    public boolean hasGeneratedCard() {
        return generatedCard != null;
    }
}