package model;

import model.enums.PhotoQuality;

public class CardDetails {

    private final Card card;

    private final Observation observation;

    private final Animal animal;

    private final String groupName;
    private final String breedName;
    private final String variantName;

    public CardDetails(
            Card card,
            Observation observation,
            Animal animal,
            String groupName,
            String breedName,
            String variantName) {

        this.card = card;
        this.observation = observation;
        this.animal = animal;
        this.groupName = groupName;
        this.breedName = breedName;
        this.variantName = variantName;
    }

    public Card getCard() {
        return card;
    }

    public Observation getObservation() {
        return observation;
    }

    public Animal getAnimal() {
        return animal;
    }

    public String getGroupName() {
        return groupName;
    }

    public String getBreedName() {
        return breedName;
    }

    public String getVariantName() {
        return variantName;
    }

    public PhotoQuality getPhotoQuality() {

        Integer quality = observation.getPhotoQuality();

        if (quality == null) {
            return null;
        }

        return PhotoQuality.fromStars(quality);
    }

    public boolean hasPhotoQuality() {

        return observation.getPhotoQuality() != null;
    }

    public String getPhotoUrl() {

        return observation.getPhotoUrl();
    }
}