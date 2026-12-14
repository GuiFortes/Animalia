package service;

import config.DatabaseConnection;

import dao.AnimalDAO;
import dao.BreedDAO;
import dao.VariantDAO;
import dao.ObservationDAO;
import dao.TrainerDAO;

import model.Animal;
import model.Breed;
import model.Variant;
import model.Observation;
import model.Trainer;
import model.enums.ObservationStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

import model.DiscoveryResult;
import model.AchievementRewardResult;
import model.CardDetails;

public class ObservationService {

    private final AnimalDAO animalDAO = new AnimalDAO();
    private final BreedDAO breedDAO = new BreedDAO();
    private final VariantDAO variantDAO = new VariantDAO();
    private final ObservationDAO observationDAO = new ObservationDAO();
    private final TrainerDAO trainerDAO = new TrainerDAO();
    private final AchievementService achievementService =
            new AchievementService();
    private final XpService xpService = new XpService();
    private final CardService cardService = new CardService();

    private Animal validateAnimal(int animalId)
            throws SQLException {

        Animal animal = animalDAO.findById(animalId);

        if (animal == null) {

            throw new IllegalArgumentException(
                    "Animal não encontrado."
            );
        }

        return animal;
    }

    private void validateBreed(int animalId, Integer breedId)
            throws SQLException {

        if (breedId == null) {
            return;
        }

        Breed breed = breedDAO.findById(breedId);

        if (breed == null) {

            throw new IllegalArgumentException(
                    "Raça não encontrada."
            );
        }

        if (breed.getAnimalId() != animalId) {

            throw new IllegalArgumentException(
                    "A raça não pertence ao animal selecionado."
            );
        }
    }

    private void validateVariant(
            int animalId,
            Integer breedId,
            Integer variantId) throws SQLException {

        if (variantId == null) {
            return;
        }

        Variant variant = variantDAO.findById(variantId);

        if (variant == null) {

            throw new IllegalArgumentException(
                    "Variante não encontrada."
            );
        }

        if (variant.getAnimalId() != animalId) {

            throw new IllegalArgumentException(
                    "A variante não pertence ao animal selecionado."
            );
        }

        if (variant.getBreedId() != null
                && !Objects.equals(variant.getBreedId(), breedId)) {

            throw new IllegalArgumentException(
                    "A variante não pertence à raça selecionada."
            );
        }
    }

    public DiscoveryResult registerDiscovery(
            Trainer trainer,
            int animalId,
            Integer breedId,
            Integer variantId,
            String photoUrl) throws SQLException {
        return registerDiscovery(trainer, animalId, breedId, variantId, photoUrl, null, null);
    }

    public DiscoveryResult registerDiscovery(Trainer trainer, int animalId, Integer breedId, Integer variantId, String photoUrl, Integer quality, java.math.BigDecimal confidence) throws SQLException {
        if (quality != null) model.enums.PhotoQuality.fromStars(quality);

        Animal animal = validateAnimal(animalId);

        validateBreed(animalId, breedId);

        validateVariant(animalId, breedId, variantId);

        if (photoUrl == null || photoUrl.isBlank()) {

            throw new IllegalArgumentException(
                    "Informe uma imagem para a descoberta."
            );
        }

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                int previousXp =
                        trainerDAO.findXpForUpdate(
                                connection,
                                trainer.getId()
                        );

                int previousLevel =
                        xpService.calculateLevel(previousXp);

                boolean newAnimal =
                        !observationDAO.hasDiscoveredAnimal(
                                connection,
                                trainer.getId(),
                                animalId
                        );

                boolean newBreed =
                        breedId != null
                                && !observationDAO.hasDiscoveredBreed(
                                connection,
                                trainer.getId(),
                                breedId
                        );

                boolean newVariant =
                        variantId != null
                                && !observationDAO.hasDiscoveredVariant(
                                connection,
                                trainer.getId(),
                                variantId
                        );

                int discoveryXp =
                        xpService.calculateReward(
                                animal.getRarity(),
                                newAnimal,
                                newBreed,
                                newVariant
                        );

                Observation observation = new Observation(
                        trainer.getId(),
                        animalId,
                        breedId,
                        variantId,
                        photoUrl
                );

                observation.setStatus(
                        ObservationStatus.APPROVED
                );

                observation.setXpEarned(discoveryXp);
                observation.setPhotoQuality(quality);
                observation.setConfidence(confidence);

                // Registrar observação e recuperar seu ID

                observationDAO.insert(
                        connection,
                        observation
                );

                // Gerar carta colecionável

                CardDetails generatedCard =
                        cardService.generateCard(
                                connection,
                                observation,
                                animal
                        );

                // Atualizar XP e nível

                int currentXp = previousXp + discoveryXp;

                int currentLevel =
                        xpService.calculateLevel(currentXp);

                if (discoveryXp > 0) {

                    trainerDAO.updateProgress(
                            connection,
                            trainer.getId(),
                            currentXp,
                            currentLevel
                    );
                }

                // Processar conquistas

                AchievementRewardResult achievementResult =
                        achievementService.processAchievements(
                                connection,
                                trainer.getId()
                        );

                int finalXp =
                        achievementResult.getFinalXp();

                int finalLevel =
                        achievementResult.getFinalLevel();

                DiscoveryResult result = new DiscoveryResult(
                        discoveryXp,
                        previousXp,
                        finalXp,
                        previousLevel,
                        finalLevel,
                        achievementResult,
                        generatedCard
                );

                connection.commit();

                trainer.updateProgress(
                        finalXp,
                        finalLevel
                );

                return result;

            } catch (SQLException | RuntimeException e) {

                connection.rollback();

                throw e;
            }
        }
    }
}

