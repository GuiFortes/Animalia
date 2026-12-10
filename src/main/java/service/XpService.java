package service;

import model.enums.Rarity;

public class XpService {

    private static final int XP_PER_LEVEL = 500;
    private static final int BREED_XP = 30;
    private static final int VARIANT_XP = 20;

    public int calculateReward(
            Rarity rarity,
            boolean newAnimal,
            boolean newBreed,
            boolean newVariant) {

        int xp = 0;

        if (newAnimal) {
            xp += rarity.getXpReward();
        }

        if (newBreed) {
            xp += BREED_XP;
        }

        if (newVariant) {
            xp += VARIANT_XP;
        }

        return xp;
    }

    public int calculateLevel(int totalXp) {
        return totalXp / XP_PER_LEVEL + 1;
    }

    public int calculateLevelProgress(int totalXp) {
        return totalXp % XP_PER_LEVEL;
    }

    public int calculateXpToNextLevel(int totalXp) {
        return XP_PER_LEVEL - calculateLevelProgress(totalXp);
    }
}