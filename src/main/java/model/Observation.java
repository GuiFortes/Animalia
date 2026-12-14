package model;

import model.enums.ObservationStatus;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public class Observation {

    private int id;
    private int trainerId;
    private Integer animalId;
    private Integer breedId;
    private Integer variantId;
    private String photoUrl;
    private BigDecimal confidence;
    private Integer photoQuality;
    private ObservationStatus status;
    private int xpEarned;
    private boolean favorite;
    private LocalDateTime createdAt;

    public Observation(int trainerId, Integer animalId,
                       Integer breedId, Integer variantId,
                       String photoUrl) {

        this.trainerId = trainerId;
        this.animalId = animalId;
        this.breedId = breedId;
        this.variantId = variantId;
        this.photoUrl = photoUrl;
        this.status = ObservationStatus.PENDING;
        this.xpEarned = 0;
        this.favorite = false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTrainerId() {
        return trainerId;
    }

    public Integer getAnimalId() {
        return animalId;
    }

    public Integer getBreedId() {
        return breedId;
    }

    public Integer getVariantId() {
        return variantId;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public BigDecimal getConfidence() {
        return confidence;
    }

    public Integer getPhotoQuality() {
        return photoQuality;
    }

    public ObservationStatus getStatus() {
        return status;
    }

    public int getXpEarned() {
        return xpEarned;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setStatus(ObservationStatus status) {
        this.status = status;
    }

    public void setXpEarned(int xpEarned) {
        this.xpEarned = xpEarned;
    }

    public void setConfidence(BigDecimal confidence) {
        this.confidence = confidence;
    }

    public void setPhotoQuality(Integer photoQuality) {
        this.photoQuality = photoQuality;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public Observation(
            int id,
            int trainerId,
            Integer animalId,
            Integer breedId,
            Integer variantId,
            String photoUrl,
            BigDecimal confidence,
            Integer photoQuality,
            ObservationStatus status,
            int xpEarned,
            boolean favorite,
            LocalDateTime createdAt) {

        this.id = id;
        this.trainerId = trainerId;
        this.animalId = animalId;
        this.breedId = breedId;
        this.variantId = variantId;
        this.photoUrl = photoUrl;
        this.confidence = confidence;
        this.photoQuality = photoQuality;
        this.status = status;
        this.xpEarned = xpEarned;
        this.favorite = favorite;
        this.createdAt = createdAt;
    }
}