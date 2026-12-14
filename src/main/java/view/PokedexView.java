package view;

import model.Animal;
import model.PokedexEntry;
import model.CollectionProgress;

import model.enums.DiscoveryFilter;
import model.enums.PokedexSort;
import model.enums.Rarity;

import service.PokedexService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import model.GroupProgress;

import model.AnimalDiscoveryDetails;
import model.DiscoveryEntry;
import model.Breed;
import model.Variant;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PokedexView {

    private final PokedexService pokedexService =
            new PokedexService();


    private void showProgress(int trainerId)
            throws SQLException {

        CollectionProgress progress =
                pokedexService.getProgress(trainerId);

        System.out.println("\n====== MINHA POKÉDEX ======");

        showProgressLine(
                "Espécies",
                progress.getDiscoveredAnimals(),
                progress.getTotalAnimals()
        );

        showProgressLine(
                "Raças",
                progress.getDiscoveredBreeds(),
                progress.getTotalBreeds()
        );

        showProgressLine(
                "Variantes",
                progress.getDiscoveredVariants(),
                progress.getTotalVariants()
        );
    }

    private void showProgressLine(
            String label,
            int discovered,
            int total) {

        double percentage =
                pokedexService.calculatePercentage(
                        discovered,
                        total
                );

        System.out.printf(
                "%s: %d/%d (%.2f%%)%n",
                label,
                discovered,
                total,
                percentage
        );
    }

    private void showEntries(
            int trainerId,
            DiscoveryFilter filter,
            Rarity rarity,
            PokedexSort sort) throws SQLException {

        List<PokedexEntry> entries =
                pokedexService.getEntries(
                        trainerId,
                        filter,
                        rarity,
                        sort
                );

        System.out.println("\n====== COLEÇÃO ======");

        if (entries.isEmpty()) {
            System.out.println("Nenhum animal encontrado.");
            return;
        }

        System.out.println(
                "Animais encontrados: " + entries.size()
        );

        for (PokedexEntry entry : entries) {

            Animal animal = entry.getAnimal();

            String status = entry.isDiscovered()
                    ? "[DESCOBERTO]"
                    : "[BLOQUEADO]";

            System.out.printf(
                    "#%03d | %s | %s | %s%n",
                    animal.getId(),
                    animal.getName(),
                    animal.getRarity().getDisplayName(),
                    status
            );
        }
    }

    private Rarity selectRarity(Scanner scanner) {

        Rarity[] rarities = Rarity.values();

        System.out.println("\n====== RARIDADE ======");

        System.out.println("0 - Todas");

        for (int i = 0; i < rarities.length; i++) {

            System.out.println(
                    (i + 1) + " - "
                            + rarities[i].getDisplayName()
            );
        }

        System.out.print("Escolha uma raridade: ");

        int option = readNumber(scanner);

        if (option == 0) {
            return null;
        }

        if (option < 1 || option > rarities.length) {
            throw new IllegalArgumentException(
                    "Raridade inválida."
            );
        }

        return rarities[option - 1];
    }

    private PokedexSort selectSort(Scanner scanner) {

        System.out.println("\n====== ORDENAÇÃO ======");

        System.out.println("1 - Nome");
        System.out.println("2 - Raridade");
        System.out.println("3 - Descobertos primeiro");

        System.out.print("Escolha uma ordenação: ");

        int option = readNumber(scanner);

        return switch (option) {

            case 1 -> PokedexSort.NAME;

            case 2 -> PokedexSort.RARITY;

            case 3 -> PokedexSort.DISCOVERED_FIRST;

            default -> throw new IllegalArgumentException(
                    "Ordenação inválida."
            );
        };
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

    public void showMenu(
            Scanner scanner,
            int trainerId) {

        DiscoveryFilter filter = DiscoveryFilter.ALL;

        Rarity rarity = null;

        PokedexSort sort = PokedexSort.NAME;

        boolean running = true;

        while (running) {

            try {

                showProgress(trainerId);

                System.out.println(
                        "\n1 - Exibir coleção completa"
                );

                System.out.println(
                        "2 - Exibir espécies descobertas"
                );

                System.out.println(
                        "3 - Exibir espécies bloqueadas"
                );

                System.out.println(
                        "4 - Filtrar por raridade"
                );

                System.out.println(
                        "5 - Ordenar coleção"
                );

                System.out.println("6 - Progresso por grupo");

                System.out.println("7 - Detalhes de uma espécie");

                System.out.println("0 - Voltar");

                System.out.print("\nEscolha uma opção: ");

                String option = scanner.nextLine().strip();

                switch (option) {

                    case "1" -> {

                        filter = DiscoveryFilter.ALL;
                        rarity = null;

                        showEntries(
                                trainerId, filter, rarity, sort
                        );
                    }

                    case "2" -> {

                        filter = DiscoveryFilter.DISCOVERED;

                        showEntries(
                                trainerId, filter, rarity, sort
                        );
                    }

                    case "3" -> {

                        filter = DiscoveryFilter.UNDISCOVERED;

                        showEntries(
                                trainerId, filter, rarity, sort
                        );
                    }

                    case "4" -> {

                        rarity = selectRarity(scanner);

                        showEntries(
                                trainerId, filter, rarity, sort
                        );
                    }

                    case "5" -> {

                        sort = selectSort(scanner);

                        showEntries(
                                trainerId, filter, rarity, sort
                        );
                    }

                    case "6" -> showGroupProgress(trainerId);

                    case "7" -> showAnimalDetails(scanner, trainerId);

                    case "0" -> running = false;

                    default -> System.out.println(
                            "Opção inválida."
                    );
                }

            } catch (IllegalArgumentException e) {

                System.out.println(e.getMessage());

            } catch (SQLException e) {

                System.out.println(
                        "Erro ao consultar a Pokédex: "
                                + e.getMessage()
                );

                return;
            }
        }
    }

    private String createProgressBar(
            int discovered,
            int total) {

        int barSize = 20;

        double percentage =
                pokedexService.calculatePercentage(
                        discovered,
                        total
                );

        int filled = (int) (percentage / 100 * barSize);

        int empty = barSize - filled;

        return "["
                + "#".repeat(filled)
                + "-".repeat(empty)
                + "]";
    }

    private void showGroupProgress(int trainerId)
            throws SQLException {

        List<GroupProgress> groups =
                pokedexService.getGroupProgress(trainerId);

        System.out.println(
                "\n====== PROGRESSO POR GRUPO ======"
        );

        if (groups.isEmpty()) {

            System.out.println("Nenhum grupo encontrado.");

            return;
        }

        for (GroupProgress group : groups) {

            int discovered = group.getDiscoveredAnimals();

            int total = group.getTotalAnimals();

            double percentage =
                    pokedexService.calculatePercentage(
                            discovered,
                            total
                    );

            System.out.println("\n" + group.getGroupName());

            System.out.printf(
                    "%s %d/%d (%.2f%%)%n",
                    createProgressBar(discovered, total),
                    discovered,
                    total,
                    percentage
            );

            if (total > 0 && discovered == total) {

                System.out.println("Grupo completo!");
            }
        }
    }

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private String formatDate(LocalDateTime date) {

        if (date == null) {
            return "Não registrado";
        }

        return date.format(DATE_FORMATTER);
    }

    private void showBreedEntries(
            int trainerId,
            int animalId) throws SQLException {

        List<DiscoveryEntry<Breed>> entries =
                pokedexService.getBreedEntries(
                        trainerId,
                        animalId
                );

        System.out.println("\n====== RAÇAS ======");

        if (entries.isEmpty()) {

            System.out.println(
                    "Nenhuma raça cadastrada."
            );

            return;
        }

        long discovered = entries.stream()
                .filter(DiscoveryEntry::isDiscovered)
                .count();

        System.out.println(
                "Progresso: " + discovered
                        + "/" + entries.size()
        );

        for (DiscoveryEntry<Breed> entry : entries) {

            String status = entry.isDiscovered()
                    ? "[DESCOBERTO]"
                    : "[BLOQUEADO]";

            System.out.println(
                    entry.getItem().getName()
                            + " | " + status
            );
        }
    }

    private void showVariantEntries(
            int trainerId,
            int animalId) throws SQLException {

        List<DiscoveryEntry<Variant>> entries =
                pokedexService.getVariantEntries(
                        trainerId,
                        animalId
                );

        System.out.println("\n====== VARIANTES ======");

        if (entries.isEmpty()) {

            System.out.println(
                    "Nenhuma variante cadastrada."
            );

            return;
        }

        long discovered = entries.stream()
                .filter(DiscoveryEntry::isDiscovered)
                .count();

        System.out.println(
                "Progresso: " + discovered
                        + "/" + entries.size()
        );

        for (DiscoveryEntry<Variant> entry : entries) {

            String status = entry.isDiscovered()
                    ? "[DESCOBERTO]"
                    : "[BLOQUEADO]";

            System.out.println(
                    entry.getItem().getName()
                            + " | " + status
            );
        }
    }

    private void showAnimalDetails(
            Scanner scanner,
            int trainerId) throws SQLException {

        System.out.print("Informe o ID do animal: ");

        int animalId = readNumber(scanner);

        Animal animal =
                pokedexService.getAnimal(animalId);

        AnimalDiscoveryDetails details =
                pokedexService.getAnimalDetails(
                        trainerId,
                        animalId
                );

        System.out.println(
                "\n====== DETALHES DA DESCOBERTA ======"
        );

        System.out.println(
                "Animal: " + animal.getName()
        );

        System.out.println(
                "Nome científico: " + animal.getScientificName()
        );

        System.out.println(
                "Raridade: " + animal.getRarity().getDisplayName()
        );

        System.out.println(
                "Status: " + (details.isDiscovered()
                        ? "Descoberto"
                        : "Bloqueado")
        );

        System.out.println(
                "Observações aprovadas: "
                        + details.getTotalObservations()
        );

        System.out.println(
                "XP obtido: " + details.getTotalXp()
        );

        System.out.println(
                "Primeira descoberta: "
                        + formatDate(details.getFirstDiscovery())
        );

        System.out.println(
                "Última descoberta: "
                        + formatDate(details.getLastDiscovery())
        );

        showBreedEntries(trainerId, animalId);

        showVariantEntries(trainerId, animalId);
    }
}