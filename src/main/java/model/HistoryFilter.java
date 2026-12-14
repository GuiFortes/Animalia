package model;

import model.enums.ObservationStatus;
import model.enums.HistorySort;

import java.time.LocalDate;

public class HistoryFilter {

    private Integer animalId;
    private ObservationStatus status;
    private boolean favoritesOnly;

    private LocalDate startDate;
    private LocalDate endDate;

    private HistorySort sort = HistorySort.NEWEST_FIRST;

    public Integer getAnimalId() {
        return animalId;
    }

    public void setAnimalId(Integer animalId) {
        this.animalId = animalId;
    }

    public ObservationStatus getStatus() {
        return status;
    }

    public void setStatus(ObservationStatus status) {
        this.status = status;
    }

    public boolean isFavoritesOnly() {
        return favoritesOnly;
    }

    public void setFavoritesOnly(boolean favoritesOnly) {
        this.favoritesOnly = favoritesOnly;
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

    public HistorySort getSort() {
        return sort;
    }

    public void setSort(HistorySort sort) {
        this.sort = sort;
    }
}