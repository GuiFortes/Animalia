package model;

import model.enums.Rarity;

import java.time.LocalDateTime;

public class Card {

    private final int id;
    private final int observationId;

    private final Rarity rarity;

    private boolean favorite;

    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public Card(
            int id,
            int observationId,
            Rarity rarity,
            boolean favorite,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.id = id;
        this.observationId = observationId;
        this.rarity = rarity;
        this.favorite = favorite;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() {
        return id;
    }

    public int getObservationId() {
        return observationId;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public String getSerialNumber() {

        return String.format("#%06d", id);
    }
}