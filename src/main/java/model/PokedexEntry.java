package model;

public class PokedexEntry {

    private final Animal animal;
    private final boolean discovered;

    public PokedexEntry(
            Animal animal,
            boolean discovered) {

        this.animal = animal;
        this.discovered = discovered;
    }

    public Animal getAnimal() {
        return animal;
    }

    public boolean isDiscovered() {
        return discovered;
    }
}