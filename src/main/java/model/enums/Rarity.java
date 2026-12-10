package model.enums;

public enum Rarity {

    COMMON("Comum", 50),
    UNCOMMON("Incomum", 75),
    RARE("Raro", 100),
    EPIC("Épico", 150),
    LEGENDARY("Lendário", 200);

    private final String displayName;
    private final int xpReward;

    Rarity(String displayName, int xpReward) {
        this.displayName = displayName;
        this.xpReward = xpReward;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getXpReward() {
        return xpReward;
    }
}