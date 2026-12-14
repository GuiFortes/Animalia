package model;

import model.enums.Rarity;
import model.enums.PhotoQuality;

import java.util.Map;

public class CardStatistics {

    private final int totalCards;
    private final int uniqueSpecies;
    private final int favoriteCards;
    private final int assessedCards;

    private final double averagePhotoQuality;

    private final Map<Rarity, Integer> rarityDistribution;

    private final Map<PhotoQuality, Integer> qualityDistribution;

    private final Map<String, Integer> groupDistribution;

    public CardStatistics(
            int totalCards,
            int uniqueSpecies,
            int favoriteCards,
            int assessedCards,
            double averagePhotoQuality,
            Map<Rarity, Integer> rarityDistribution,
            Map<PhotoQuality, Integer> qualityDistribution,
            Map<String, Integer> groupDistribution) {

        this.totalCards = totalCards;
        this.uniqueSpecies = uniqueSpecies;
        this.favoriteCards = favoriteCards;
        this.assessedCards = assessedCards;

        this.averagePhotoQuality = averagePhotoQuality;

        this.rarityDistribution =
                Map.copyOf(rarityDistribution);

        this.qualityDistribution =
                Map.copyOf(qualityDistribution);

        this.groupDistribution =
                Map.copyOf(groupDistribution);
    }

    public int getTotalCards() {
        return totalCards;
    }

    public int getUniqueSpecies() {
        return uniqueSpecies;
    }

    public int getFavoriteCards() {
        return favoriteCards;
    }

    public int getAssessedCards() {
        return assessedCards;
    }

    public double getAveragePhotoQuality() {
        return averagePhotoQuality;
    }

    public Map<Rarity, Integer> getRarityDistribution() {
        return rarityDistribution;
    }

    public Map<PhotoQuality, Integer> getQualityDistribution() {
        return qualityDistribution;
    }

    public Map<String, Integer> getGroupDistribution() {
        return groupDistribution;
    }

    public int getRepeatedCards() {
        return totalCards - uniqueSpecies;
    }

    public int getUnassessedCards() {
        return totalCards - assessedCards;
    }

    public boolean hasAssessedCards() {
        return assessedCards > 0;
    }

    public double getFavoritePercentage() {

        if (totalCards == 0) {
            return 0;
        }

        return (double) favoriteCards / totalCards * 100;
    }

    public double getAssessedPercentage() {

        if (totalCards == 0) {
            return 0;
        }

        return (double) assessedCards / totalCards * 100;
    }

    public double getRarityPercentage(Rarity rarity) {

        if (totalCards == 0) {
            return 0;
        }

        int count = rarityDistribution.getOrDefault(
                rarity,
                0
        );

        return (double) count / totalCards * 100;
    }
}