package model;

import model.enums.RequirementType;

public class Achievement {

    private final int id;

    private final String name;
    private final String description;
    private final String iconUrl;

    private final RequirementType requirementType;

    private final int requirementValue;
    private final int xpReward;

    public Achievement(
            int id,
            String name,
            String description,
            String iconUrl,
            RequirementType requirementType,
            int requirementValue,
            int xpReward) {

        this.id = id;
        this.name = name;
        this.description = description;
        this.iconUrl = iconUrl;
        this.requirementType = requirementType;
        this.requirementValue = requirementValue;
        this.xpReward = xpReward;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public RequirementType getRequirementType() {
        return requirementType;
    }

    public int getRequirementValue() {
        return requirementValue;
    }

    public int getXpReward() {
        return xpReward;
    }
}