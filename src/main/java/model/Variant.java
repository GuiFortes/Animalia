package model;

public class Variant {

    private final int id;
    private final int animalId;
    private final Integer breedId;
    private final String name;
    private final String imageUrl;

    public Variant(int id, int animalId, Integer breedId,
                   String name, String imageUrl) {

        this.id = id;
        this.animalId = animalId;
        this.breedId = breedId;
        this.name = name;
        this.imageUrl = imageUrl;
    }

    public int getId() {
        return id;
    }

    public int getAnimalId() {
        return animalId;
    }

    public Integer getBreedId() {
        return breedId;
    }

    public String getName() {
        return name;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}