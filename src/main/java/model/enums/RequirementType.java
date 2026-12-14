package model.enums;

public enum RequirementType {

    SPECIES("Espécies descobertas"),
    VARIANTS("Variantes descobertas"),
    OBSERVATIONS("Observações aprovadas"),
    LEVEL("Nível do treinador");

    private final String displayName;

    RequirementType(String displayName) {

        this.displayName = displayName;
    }

    public String getDisplayName() {

        return displayName;
    }
}