package view;

import dao.AnimalDAO;
import dao.BreedDAO;
import dao.VariantDAO;

import model.Animal;
import model.Breed;
import model.Variant;
import model.Trainer;

import service.ObservationService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import java.util.Objects;

import model.DiscoveryResult;
import model.Achievement;
import model.CardDetails;
import model.enums.PhotoQuality;

public class ObservationView {

    private final AnimalDAO animalDAO = new AnimalDAO();
    private final BreedDAO breedDAO = new BreedDAO();
    private final VariantDAO variantDAO = new VariantDAO();

    private final ObservationService observationService =
            new ObservationService();

    private Animal selectAnimal(Scanner scanner)
            throws SQLException {

        List<Animal> animals = animalDAO.findAll();

        System.out.println("\n====== ESPÉCIES ======");

        for (Animal animal : animals) {

            System.out.println(
                    "[" + animal.getId() + "] "
                            + animal.getName()
            );
        }

        System.out.println("[0] Cancelar");

        System.out.print("Escolha o animal: ");

        int animalId = readNumber(scanner);

        if (animalId == 0) {
            return null;
        }

        Animal animal = animalDAO.findById(animalId);

        if (animal == null) {

            throw new IllegalArgumentException(
                    "Animal não encontrado."
            );
        }

        return animal;
    }

    private Integer selectBreed(
            Scanner scanner, int animalId)
            throws SQLException {

        List<Breed> breeds =
                breedDAO.findByAnimalId(animalId);

        if (breeds.isEmpty()) {
            return null;
        }

        System.out.println("\n====== RAÇAS ======");

        for (Breed breed : breeds) {

            System.out.println(
                    "[" + breed.getId() + "] "
                            + breed.getName()
            );
        }

        System.out.println("[0] Nenhuma raça");

        System.out.print("Escolha a raça: ");

        int breedId = readNumber(scanner);

        if (breedId == 0) {
            return null;
        }

        for (Breed breed : breeds) {

            if (breed.getId() == breedId) {
                return breedId;
            }
        }

        throw new IllegalArgumentException(
                "Raça inválida."
        );
    }

    public void registerDiscovery(
            Scanner scanner, Trainer trainer) {

        try {

            System.out.println(
                    "\n====== NOVA DESCOBERTA ======"
            );

            Animal animal = selectAnimal(scanner);

            if (animal == null) {

                System.out.println("Descoberta cancelada.");
                return;
            }

            Integer breedId = selectBreed(
                    scanner,
                    animal.getId()
            );

            Integer variantId = selectVariant(
                    scanner,
                    animal.getId(),
                    breedId
            );

            System.out.print("URL da imagem: ");

            String photoUrl = scanner.nextLine().strip();

            System.out.println("\n====== CONFIRMAÇÃO ======");

            System.out.println("Animal: " + animal.getName());

            if (breedId != null) {

                Breed breed = breedDAO.findById(breedId);

                System.out.println("Raça: " + breed.getName());
            }

            if (variantId != null) {

                Variant variant = variantDAO.findById(variantId);

                System.out.println(
                        "Variante: " + variant.getName()
                );
            }

            System.out.print("Confirmar descoberta? (s/n): ");

            String confirmation = scanner.nextLine().strip();

            if (!confirmation.equalsIgnoreCase("s")) {

                System.out.println("Descoberta cancelada.");
                return;
            }

            DiscoveryResult result =
                    observationService.registerDiscovery(
                            trainer,
                            animal.getId(),
                            breedId,
                            variantId,
                            photoUrl
                    );

            showDiscoveryResult(result);

        } catch (IllegalArgumentException e) {

            System.out.println(e.getMessage());

        } catch (SQLException e) {

            System.out.println(
                    "Erro ao registrar descoberta."
            );

            System.out.println(e.getMessage());
        }
    }

    private void showDiscoveryResult(DiscoveryResult result) {

        System.out.println(
                "\n====== DESCOBERTA REGISTRADA ======"
        );

        System.out.println(
                "XP da descoberta: +" + result.getDiscoveryXp()
        );

        if (result.getDiscoveryXp() == 0) {

            System.out.println(
                    "Nenhuma nova espécie, raça ou variante."
            );
        }

        if (result.hasNewAchievements()) {

            System.out.println(
                    "\n====== NOVAS CONQUISTAS ======"
            );

            for (Achievement achievement :
                    result.getUnlockedAchievements()) {

                System.out.printf(
                        "%s | +%d XP%n",
                        achievement.getName(),
                        achievement.getXpReward()
                );

                System.out.println(
                        achievement.getDescription()
                );
            }

            System.out.println(
                    "\nXP das conquistas: +"
                            + result.getAchievementXp()
            );
        }

        System.out.println("\n--------------------------------");

        System.out.println(
                "XP recebido: +" + result.getTotalXp()
        );

        System.out.println(
                "XP total: " + result.getFinalXp()
        );

        System.out.println(
                "Nível atual: " + result.getFinalLevel()
        );

        if (result.hasLeveledUp()) {

            System.out.println(
                    "\nPARABÉNS! VOCÊ SUBIU DE NÍVEL!"
            );

            System.out.printf(
                    "Nível %d -> Nível %d%n",
                    result.getPreviousLevel(),
                    result.getFinalLevel()
            );
        }

        if (result.hasGeneratedCard()) {

            showGeneratedCard(
                    result.getGeneratedCard()
            );
        }
    }

    private int readNumber(Scanner scanner) {

        try {
            return Integer.parseInt(
                    scanner.nextLine().strip()
            );

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Digite um número válido."
            );
        }
    }

    private Integer selectVariant(
            Scanner scanner,
            int animalId,
            Integer breedId) throws SQLException {

        List<Variant> variants =
                variantDAO.findByAnimalId(animalId);

        List<Variant> availableVariants = variants.stream()
                .filter(variant ->
                        variant.getBreedId() == null
                                || Objects.equals(
                                variant.getBreedId(),
                                breedId
                        )
                )
                .toList();

        if (availableVariants.isEmpty()) {
            return null;
        }

        System.out.println("\n====== VARIANTES ======");

        for (Variant variant : availableVariants) {

            System.out.println(
                    "[" + variant.getId() + "] "
                            + variant.getName()
            );
        }

        System.out.println("[0] Nenhuma variante");

        System.out.print("Escolha a variante: ");

        int variantId = readNumber(scanner);

        if (variantId == 0) {
            return null;
        }

        for (Variant variant : availableVariants) {

            if (variant.getId() == variantId) {
                return variantId;
            }
        }

        throw new IllegalArgumentException(
                "Variante inválida."
        );
    }

    private void showGeneratedCard(CardDetails details) {

        System.out.println(
                "\n====== NOVA CARTA COLECIONÁVEL ======"
        );

        System.out.println(
                "Número: "
                        + details.getCard().getSerialNumber()
        );

        System.out.println(
                "Animal: "
                        + details.getAnimal().getName()
        );

        System.out.println(
                "Nome científico: "
                        + details.getAnimal().getScientificName()
        );

        System.out.println(
                "Grupo: " + details.getGroupName()
        );

        System.out.println(
                "Raridade da espécie: "
                        + details.getAnimal()
                        .getRarity()
                        .getDisplayName()
        );

        System.out.println(
                "Raridade da carta: "
                        + details.getCard()
                        .getRarity()
                        .getDisplayName()
        );

        if (details.getBreedName() != null) {

            System.out.println(
                    "Raça: " + details.getBreedName()
            );
        }

        if (details.getVariantName() != null) {

            System.out.println(
                    "Variante: " + details.getVariantName()
            );
        }

        PhotoQuality quality = details.getPhotoQuality();

        if (quality != null) {

            String stars =
                    "★".repeat(quality.getStars())
                            + "☆".repeat(5 - quality.getStars());

            System.out.println(
                    "Qualidade: "
                            + stars
                            + " - "
                            + quality.getDisplayName()
            );

        } else {

            System.out.println(
                    "Qualidade: Não avaliada"
            );
        }

        System.out.println(
                "Fotografia: " + details.getPhotoUrl()
        );

        System.out.println(
                "Carta adicionada à sua coleção!"
        );
    }
}