package model;

public class CollectionProgress {

    private final int discoveredAnimals;
    private final int totalAnimals;

    private final int discoveredBreeds;
    private final int totalBreeds;

    private final int discoveredVariants;
    private final int totalVariants;

    public CollectionProgress(
            int discoveredAnimals,
            int totalAnimals,
            int discoveredBreeds,
            int totalBreeds,
            int discoveredVariants,
            int totalVariants) {

        this.discoveredAnimals = discoveredAnimals;
        this.totalAnimals = totalAnimals;

        this.discoveredBreeds = discoveredBreeds;
        this.totalBreeds = totalBreeds;

        this.discoveredVariants = discoveredVariants;
        this.totalVariants = totalVariants;
    }

    public int getDiscoveredAnimals() {
        return discoveredAnimals;
    }

    public int getTotalAnimals() {
        return totalAnimals;
    }

    public int getDiscoveredBreeds() {
        return discoveredBreeds;
    }

    public int getTotalBreeds() {
        return totalBreeds;
    }

    public int getDiscoveredVariants() {
        return discoveredVariants;
    }

    public int getTotalVariants() {
        return totalVariants;
    }
}