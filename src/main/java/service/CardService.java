package service;

import dao.CardDAO;

import model.CardDetails;
import model.Observation;
import model.Animal;

import model.enums.Rarity;
import model.enums.PhotoQuality;
import model.enums.ObservationStatus;

import java.sql.Connection;
import java.sql.SQLException;

import java.util.List;

import model.CardFilter;
import model.enums.CardSort;

import java.util.Comparator;

import model.CardStatistics;

import java.util.Map;
import java.util.EnumMap;
import java.util.HashMap;
import java.time.LocalDate;

public class CardService {

    private final CardDAO cardDAO = new CardDAO();

    public Rarity calculateRarity(
            Rarity animalRarity,
            Integer photoQuality) {

        if (animalRarity == null) {

            throw new IllegalArgumentException(
                    "A raridade do animal é obrigatória."
            );
        }

        if (photoQuality == null) {
            return animalRarity;
        }

        PhotoQuality quality =
                PhotoQuality.fromStars(photoQuality);

        int baseRank = animalRarity.ordinal();

        int modifier = quality.getRarityModifier();

        Rarity[] rarities = Rarity.values();

        int finalRank = Math.max(
                0,
                Math.min(
                        rarities.length - 1,
                        baseRank + modifier
                )
        );

        return rarities[finalRank];
    }

    public CardDetails generateCard(
            Connection connection,
            Observation observation,
            Animal animal) throws SQLException {

        if (connection.getAutoCommit()) {

            throw new IllegalStateException(
                    "A geração da carta exige uma transação."
            );
        }

        if (observation == null || animal == null) {

            throw new IllegalArgumentException(
                    "Observação e animal são obrigatórios."
            );
        }

        if (observation.getId() <= 0) {

            throw new IllegalArgumentException(
                    "A observação precisa estar registrada."
            );
        }

        if (observation.getStatus()
                != ObservationStatus.APPROVED) {

            throw new IllegalArgumentException(
                    "A observação precisa estar aprovada."
            );
        }

        if (observation.getAnimalId() == null
                || observation.getAnimalId() != animal.getId()) {

            throw new IllegalArgumentException(
                    "O animal não corresponde à observação."
            );
        }

        CardDetails existingCard =
                cardDAO.findByObservationId(
                        connection,
                        observation.getId()
                );

        if (existingCard != null) {
            return existingCard;
        }

        Rarity cardRarity = calculateRarity(
                animal.getRarity(),
                observation.getPhotoQuality()
        );

        cardDAO.insert(
                connection,
                observation.getId(),
                cardRarity
        );

        CardDetails generatedCard =
                cardDAO.findByObservationId(
                        connection,
                        observation.getId()
                );

        if (generatedCard == null) {

            throw new SQLException(
                    "Não foi possível gerar a carta."
            );
        }

        return generatedCard;
    }

    public List<CardDetails> getCollection(
            int trainerId) throws SQLException {

        if (trainerId <= 0) {

            throw new IllegalArgumentException(
                    "Treinador inválido."
            );
        }

        return cardDAO.findAllByTrainer(trainerId);
    }

    public CardDetails getCardDetails(
            int trainerId,
            int cardId) throws SQLException {

        if (trainerId <= 0) {

            throw new IllegalArgumentException(
                    "Treinador inválido."
            );
        }

        if (cardId <= 0) {

            throw new IllegalArgumentException(
                    "ID da carta inválido."
            );
        }

        CardDetails details =
                cardDAO.findById(trainerId, cardId);

        if (details == null) {

            throw new IllegalArgumentException(
                    "Carta não encontrada na sua coleção."
            );
        }

        return details;
    }

    public void setFavorite(
            int trainerId,
            int cardId,
            boolean favorite) throws SQLException {

        getCardDetails(trainerId, cardId);

        boolean updated = cardDAO.updateFavorite(
                trainerId,
                cardId,
                favorite
        );

        if (!updated) {

            CardDetails details =
                    getCardDetails(trainerId, cardId);

            if (details.getCard().isFavorite() != favorite) {

                throw new IllegalStateException(
                        "Não foi possível atualizar a carta."
                );
            }
        }
    }

    public void favorite(
            int trainerId,
            int cardId) throws SQLException {

        setFavorite(trainerId, cardId, true);
    }

    public void unfavorite(
            int trainerId,
            int cardId) throws SQLException {

        setFavorite(trainerId, cardId, false);
    }

    private void validateFilter(CardFilter filter) {

        if (filter == null) {

            throw new IllegalArgumentException(
                    "O filtro é obrigatório."
            );
        }

        if (filter.getAnimalId() != null
                && filter.getAnimalId() <= 0) {

            throw new IllegalArgumentException(
                    "Animal inválido."
            );
        }

        if (filter.getGroupId() != null
                && filter.getGroupId() <= 0) {

            throw new IllegalArgumentException(
                    "Grupo inválido."
            );
        }

        if (filter.getStartDate() != null
                && filter.getEndDate() != null
                && filter.getStartDate()
                .isAfter(filter.getEndDate())) {

            throw new IllegalArgumentException(
                    "O intervalo de datas é inválido."
            );
        }

        if (filter.isUnassessedOnly()
                && filter.getPhotoQuality() != null) {

            throw new IllegalArgumentException(
                    "Não é possível filtrar por estrelas "
                            + "e por fotos não avaliadas simultaneamente."
            );
        }

        if (filter.getSort() == null) {

            throw new IllegalArgumentException(
                    "Ordenação inválida."
            );
        }
    }

    public List<CardDetails> filterByCardRarity(
            List<CardDetails> cards,
            Rarity rarity) {

        if (rarity == null) {
            return cards;
        }

        return cards.stream()
                .filter(details ->
                        details.getCard().getRarity() == rarity
                )
                .toList();
    }

    public List<CardDetails> filterByAnimalRarity(
            List<CardDetails> cards,
            Rarity rarity) {

        if (rarity == null) {
            return cards;
        }

        return cards.stream()
                .filter(details ->
                        details.getAnimal().getRarity() == rarity
                )
                .toList();
    }

    public List<CardDetails> filterByPhotoQuality(
            List<CardDetails> cards,
            PhotoQuality quality) {

        if (quality == null) {
            return cards;
        }

        return cards.stream()
                .filter(details ->
                        details.getPhotoQuality() == quality
                )
                .toList();
    }

    public List<CardDetails> filterByAnimal(
            List<CardDetails> cards,
            Integer animalId) {

        if (animalId == null) {
            return cards;
        }

        return cards.stream()
                .filter(details ->
                        details.getAnimal().getId() == animalId
                )
                .toList();
    }

    public List<CardDetails> filterByGroup(
            List<CardDetails> cards,
            Integer groupId) {

        if (groupId == null) {
            return cards;
        }

        return cards.stream()
                .filter(details ->
                        details.getAnimal().getGroupId() == groupId
                )
                .toList();
    }


    public List<CardDetails> filterByFavorites(
            List<CardDetails> cards,
            boolean favoritesOnly) {

        if (!favoritesOnly) {
            return cards;
        }

        return cards.stream()
                .filter(details ->
                        details.getCard().isFavorite()
                )
                .toList();
    }

    public List<CardDetails> filterByUnassessed(
            List<CardDetails> cards,
            boolean unassessedOnly) {

        if (!unassessedOnly) {
            return cards;
        }

        return cards.stream()
                .filter(details ->
                        !details.hasPhotoQuality()
                )
                .toList();
    }

    public List<CardDetails> filterByDate(
            List<CardDetails> cards,
            LocalDate startDate,
            LocalDate endDate) {

        return cards.stream()
                .filter(details -> {

                    LocalDate cardDate = details.getCard()
                            .getCreatedAt()
                            .toLocalDate();

                    boolean validStart =
                            startDate == null
                                    || !cardDate.isBefore(startDate);

                    boolean validEnd =
                            endDate == null
                                    || !cardDate.isAfter(endDate);

                    return validStart && validEnd;
                })
                .toList();
    }

    public List<CardDetails> sortCards(
            List<CardDetails> cards,
            CardSort sort) {

        Comparator<CardDetails> comparator = switch (sort) {

            case NEWEST_FIRST -> Comparator
                    .comparing(
                            (CardDetails details) ->
                                    details.getCard().getCreatedAt()
                    )
                    .reversed();

            case OLDEST_FIRST -> Comparator.comparing(
                    details -> details.getCard().getCreatedAt()
            );

            case HIGHEST_RARITY -> Comparator
                    .comparing(
                            (CardDetails details) ->
                                    details.getCard().getRarity()
                    )
                    .reversed();

            case LOWEST_RARITY -> Comparator.comparing(
                    details -> details.getCard().getRarity()
            );

            case HIGHEST_QUALITY -> Comparator.comparing(
                    details -> details.getObservation()
                            .getPhotoQuality(),

                    Comparator.nullsLast(
                            Comparator.reverseOrder()
                    )
            );

            case LOWEST_QUALITY -> Comparator.comparing(
                    details -> details.getObservation()
                            .getPhotoQuality(),

                    Comparator.nullsLast(
                            Comparator.naturalOrder()
                    )
            );

            case ANIMAL_NAME -> Comparator.comparing(
                    details -> details.getAnimal().getName(),

                    String.CASE_INSENSITIVE_ORDER
            );
        };

        comparator = comparator.thenComparingInt(
                details -> details.getCard().getId()
        );

        return cards.stream()
                .sorted(comparator)
                .toList();
    }

    public List<CardDetails> getCollection(
            int trainerId,
            CardFilter filter) throws SQLException {

        validateFilter(filter);

        List<CardDetails> cards =
                getCollection(trainerId);

        cards = filterByCardRarity(
                cards,
                filter.getCardRarity()
        );

        cards = filterByAnimalRarity(
                cards,
                filter.getAnimalRarity()
        );

        cards = filterByPhotoQuality(
                cards,
                filter.getPhotoQuality()
        );

        cards = filterByAnimal(
                cards,
                filter.getAnimalId()
        );

        cards = filterByGroup(
                cards,
                filter.getGroupId()
        );

        cards = filterByFavorites(
                cards,
                filter.isFavoritesOnly()
        );

        cards = filterByUnassessed(
                cards,
                filter.isUnassessedOnly()
        );

        cards = filterByDate(
                cards,
                filter.getStartDate(),
                filter.getEndDate()
        );

        return sortCards(
                cards,
                filter.getSort()
        );
    }

    public CardFilter createDefaultFilter() {

        return new CardFilter();
    }

    public Map<Rarity, Integer> getRarityDistribution(
            List<CardDetails> cards) {

        Map<Rarity, Integer> distribution =
                new EnumMap<>(Rarity.class);

        for (Rarity rarity : Rarity.values()) {

            distribution.put(rarity, 0);
        }

        for (CardDetails details : cards) {

            Rarity rarity = details.getCard().getRarity();

            distribution.merge(rarity, 1, Integer::sum);
        }

        return distribution;
    }

    public Map<PhotoQuality, Integer> getQualityDistribution(
            List<CardDetails> cards) {

        Map<PhotoQuality, Integer> distribution =
                new EnumMap<>(PhotoQuality.class);

        for (PhotoQuality quality : PhotoQuality.values()) {

            distribution.put(quality, 0);
        }

        for (CardDetails details : cards) {

            PhotoQuality quality = details.getPhotoQuality();

            if (quality != null) {

                distribution.merge(
                        quality,
                        1,
                        Integer::sum
                );
            }
        }

        return distribution;
    }

    public Map<String, Integer> getGroupDistribution(
            List<CardDetails> cards) {

        Map<String, Integer> distribution =
                new HashMap<>();

        for (CardDetails details : cards) {

            String groupName = details.getGroupName();

            distribution.merge(
                    groupName,
                    1,
                    Integer::sum
            );
        }

        return distribution;
    }

    public double calculateAveragePhotoQuality(
            List<CardDetails> cards) {

        return cards.stream()

                .filter(CardDetails::hasPhotoQuality)

                .mapToInt(details ->
                        details.getPhotoQuality().getStars()
                )

                .average()

                .orElse(0.0);
    }

    public CardStatistics getStatistics(
            List<CardDetails> cards) {

        int totalCards = cards.size();

        int uniqueSpecies = (int) cards.stream()

                .map(details ->
                        details.getAnimal().getId()
                )

                .distinct()

                .count();

        int favoriteCards = (int) cards.stream()

                .filter(details ->
                        details.getCard().isFavorite()
                )

                .count();

        int assessedCards = (int) cards.stream()

                .filter(CardDetails::hasPhotoQuality)

                .count();

        double averagePhotoQuality =
                calculateAveragePhotoQuality(cards);

        Map<Rarity, Integer> rarityDistribution =
                getRarityDistribution(cards);

        Map<PhotoQuality, Integer> qualityDistribution =
                getQualityDistribution(cards);

        Map<String, Integer> groupDistribution =
                getGroupDistribution(cards);

        return new CardStatistics(

                totalCards,

                uniqueSpecies,

                favoriteCards,

                assessedCards,

                averagePhotoQuality,

                rarityDistribution,

                qualityDistribution,

                groupDistribution
        );
    }

    public CardStatistics getStatistics(
            int trainerId) throws SQLException {

        List<CardDetails> cards =
                getCollection(trainerId);

        return getStatistics(cards);
    }
}