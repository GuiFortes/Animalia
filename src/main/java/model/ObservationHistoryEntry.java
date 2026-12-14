package model;

public class ObservationHistoryEntry {

    private final Observation observation;

    private final String animalName;
    private final String breedName;
    private final String variantName;

    public ObservationHistoryEntry(
            Observation observation,
            String animalName,
            String breedName,
            String variantName) {

        this.observation = observation;
        this.animalName = animalName;
        this.breedName = breedName;
        this.variantName = variantName;
    }

    public Observation getObservation() {
        return observation;
    }

    public String getAnimalName() {
        return animalName;
    }

    public String getBreedName() {
        return breedName;
    }

    public String getVariantName() {
        return variantName;
    }
}