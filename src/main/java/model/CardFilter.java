package model;

import model.enums.Rarity;
import model.enums.PhotoQuality;
import model.enums.CardSort;

import java.time.LocalDate;

public class CardFilter {

    private Rarity cardRarity;
    private Rarity animalRarity;

    private PhotoQuality photoQuality;

    private Integer animalId;
    private Integer groupId;

    private boolean favoritesOnly;
    private boolean unassessedOnly;

    private LocalDate startDate;
    private LocalDate endDate;

    private CardSort sort = CardSort.NEWEST_FIRST;

    public Rarity getCardRarity() {
        return cardRarity;
    }

    public void setCardRarity(Rarity cardRarity) {
        this.cardRarity = cardRarity;
    }

    public Rarity getAnimalRarity() {
        return animalRarity;
    }

    public void setAnimalRarity(Rarity animalRarity) {
        this.animalRarity = animalRarity;
    }

    public PhotoQuality getPhotoQuality() {
        return photoQuality;
    }

    public void setPhotoQuality(PhotoQuality photoQuality) {
        this.photoQuality = photoQuality;
    }

    public Integer getAnimalId() {
        return animalId;
    }

    public void setAnimalId(Integer animalId) {
        this.animalId = animalId;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public boolean isFavoritesOnly() {
        return favoritesOnly;
    }

    public void setFavoritesOnly(boolean favoritesOnly) {
        this.favoritesOnly = favoritesOnly;
    }

    public boolean isUnassessedOnly() {
        return unassessedOnly;
    }

    public void setUnassessedOnly(boolean unassessedOnly) {
        this.unassessedOnly = unassessedOnly;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public CardSort getSort() {
        return sort;
    }

    public void setSort(CardSort sort) {
        this.sort = sort;
    }
}