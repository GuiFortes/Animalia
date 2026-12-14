package model;

import model.enums.Rarity;

public class Animal {

    private int id;
    private int groupId;
    private String name;
    private String scientificName;
    private String description;
    private String habitat;
    private String diet;
    private Rarity rarity;
    private String imageUrl;

    public Animal(int id, int groupId, String name,
                  String scientificName, String description,
                  String habitat, String diet,
                  Rarity rarity, String imageUrl) {

        this.id = id;
        this.groupId = groupId;
        this.name = name;
        this.scientificName = scientificName;
        this.description = description;
        this.habitat = habitat;
        this.diet = diet;
        this.rarity = rarity;
        this.imageUrl = imageUrl;
    }

    public int getId() {
        return id;
    }

    public int getGroupId() {
        return groupId;
    }

    public String getName() {
        return name;
    }

    public String getScientificName() {
        return scientificName;
    }

    public String getDescription() {
        return description;
    }

    public String getHabitat() {
        return habitat;
    }

    public String getDiet() {
        return diet;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}