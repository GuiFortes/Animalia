package model.enums;

public enum PhotoQuality {

    VERY_LOW(1, "Muito baixa"),
    LOW(2, "Baixa"),
    GOOD(3, "Boa"),
    EXCELLENT(4, "Excelente"),
    EXCEPTIONAL(5, "Excepcional");

    private final int stars;
    private final String displayName;

    PhotoQuality(int stars, String displayName) {

        this.stars = stars;
        this.displayName = displayName;
    }

    public int getStars() {
        return stars;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getRarityModifier() {
        return stars - 3;
    }

    public static PhotoQuality fromStars(int stars) {

        for (PhotoQuality quality : values()) {

            if (quality.getStars() == stars) {
                return quality;
            }
        }

        throw new IllegalArgumentException(
                "Qualidade fotográfica inválida."
        );
    }
}