package model;

public class Breed {

    private final int id;
    private final int animalId;
    private final String name;

    public Breed(int id, int animalId, String name) {
        this.id = id;
        this.animalId = animalId;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public int getAnimalId() {
        return animalId;
    }

    public String getName() {
        return name;
    }
}