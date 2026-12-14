package view;

import dao.AnimalDAO;
import dao.AnimalGroupDAO;

import model.Animal;
import model.AnimalGroup;
import model.CardDetails;
import model.CardFilter;
import model.CardStatistics;

import model.enums.Rarity;
import model.enums.PhotoQuality;
import model.enums.CardSort;

import service.CardService;

import java.sql.SQLException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class CardView {

    private final CardService cardService =
            new CardService();

    private final AnimalDAO animalDAO =
            new AnimalDAO();

    private final AnimalGroupDAO groupDAO =
            new AnimalGroupDAO();

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final DateTimeFormatter INPUT_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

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

    private String formatValue(String value) {

        return value == null
                ? "Não informado"
                : value;
    }

    private String formatDate(LocalDateTime date) {

        return date == null
                ? "Não informada"
                : date.format(DATE_FORMATTER);
    }

    private String formatQuality(PhotoQuality quality) {

        if (quality == null) {

            return "Não avaliada";
        }

        return "★".repeat(quality.getStars())
                + "☆".repeat(5 - quality.getStars());
    }

    private void waitForEnter(Scanner scanner) {

        System.out.println(
                "\nPressione ENTER para continuar."
        );

        scanner.nextLine();
    }

    private void showCards(List<CardDetails> cards) {

        System.out.println(
                "\n========== CARTAS =========="
        );

        System.out.println(
                "Cartas encontradas: " + cards.size()
        );

        if (cards.isEmpty()) {

            System.out.println(
                    "Nenhuma carta encontrada."
            );

            return;
        }

        for (CardDetails details : cards) {

            System.out.printf(
                    "%s | %s | %s | %s %s%n",

                    details.getCard().getSerialNumber(),

                    details.getAnimal().getName(),

                    details.getCard()
                            .getRarity()
                            .getDisplayName(),

                    formatQuality(
                            details.getPhotoQuality()
                    ),

                    details.getCard().isFavorite()
                            ? "♥"
                            : ""
            );
        }
    }

    private Rarity selectRarity(Scanner scanner) {

        Rarity[] rarities = Rarity.values();

        System.out.println("\n--- RARIDADE ---");

        System.out.println("0 - Todas");

        for (int i = 0; i < rarities.length; i++) {

            System.out.println(
                    (i + 1) + " - "
                            + rarities[i].getDisplayName()
            );
        }

        System.out.print("Escolha: ");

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

    private void selectQuality(
            Scanner scanner,
            CardFilter filter) {

        System.out.println("\n--- QUALIDADE ---");

        System.out.println("0 - Todas");

        for (PhotoQuality quality : PhotoQuality.values()) {

            System.out.println(
                    quality.getStars()
                            + " - "
                            + quality.getDisplayName()
            );
        }

        System.out.println("6 - Não avaliadas");

        System.out.print("Escolha: ");

        int option = readNumber(scanner);

        if (option < 0 || option > 6) {

            throw new IllegalArgumentException(
                    "Opção inválida."
            );
        }

        if (option == 0) {

            filter.setPhotoQuality(null);
            filter.setUnassessedOnly(false);

        } else if (option == 6) {

            filter.setPhotoQuality(null);
            filter.setUnassessedOnly(true);

        } else {

            filter.setPhotoQuality(
                    PhotoQuality.fromStars(option)
            );

            filter.setUnassessedOnly(false);
        }
    }

    private Integer selectAnimal(Scanner scanner)
            throws SQLException {

        List<Animal> animals = animalDAO.findAll();

        System.out.println("\n--- ESPÉCIES ---");

        System.out.println("0 - Todas");

        for (Animal animal : animals) {

            System.out.println(
                    animal.getId()
                            + " - "
                            + animal.getName()
            );
        }

        System.out.print("Escolha o ID: ");

        int animalId = readNumber(scanner);

        if (animalId == 0) {
            return null;
        }

        boolean exists = animals.stream()

                .anyMatch(animal ->
                        animal.getId() == animalId
                );

        if (!exists) {

            throw new IllegalArgumentException(
                    "Animal não encontrado."
            );
        }

        return animalId;
    }

    private Integer selectGroup(Scanner scanner)
            throws SQLException {

        List<AnimalGroup> groups = groupDAO.findAll();

        System.out.println("\n--- GRUPOS ---");

        System.out.println("0 - Todos");

        for (AnimalGroup group : groups) {

            System.out.println(
                    group.getId()
                            + " - "
                            + group.getName()
            );
        }

        System.out.print("Escolha o ID: ");

        int groupId = readNumber(scanner);

        if (groupId == 0) {
            return null;
        }

        boolean exists = groups.stream()

                .anyMatch(group ->
                        group.getId() == groupId
                );

        if (!exists) {

            throw new IllegalArgumentException(
                    "Grupo não encontrado."
            );
        }

        return groupId;
    }

    private CardSort selectSort(Scanner scanner) {

        System.out.println("\n--- ORDENAÇÃO ---");

        System.out.println("1 - Mais recentes");
        System.out.println("2 - Mais antigas");
        System.out.println("3 - Maior raridade");
        System.out.println("4 - Menor raridade");
        System.out.println("5 - Maior qualidade");
        System.out.println("6 - Menor qualidade");
        System.out.println("7 - Nome do animal");

        System.out.print("Escolha: ");

        return switch (readNumber(scanner)) {

            case 1 -> CardSort.NEWEST_FIRST;

            case 2 -> CardSort.OLDEST_FIRST;

            case 3 -> CardSort.HIGHEST_RARITY;

            case 4 -> CardSort.LOWEST_RARITY;

            case 5 -> CardSort.HIGHEST_QUALITY;

            case 6 -> CardSort.LOWEST_QUALITY;

            case 7 -> CardSort.ANIMAL_NAME;

            default -> throw new IllegalArgumentException(
                    "Ordenação inválida."
            );
        };
    }

    private void showDetails(
            Scanner scanner,
            int trainerId) throws SQLException {

        System.out.print("Digite o ID da carta: ");

        int cardId = readNumber(scanner);

        CardDetails details =
                cardService.getCardDetails(
                        trainerId,
                        cardId
                );

        System.out.println(
                "\n========== DETALHES DA CARTA =========="
        );

        System.out.println(
                "Número: "
                        + details.getCard().getSerialNumber()
        );

        System.out.println(
                "Animal: " + details.getAnimal().getName()
        );

        System.out.println(
                "Nome científico: "
                        + details.getAnimal().getScientificName()
        );

        System.out.println(
                "Grupo: " + details.getGroupName()
        );

        System.out.println(
                "Raça: " + formatValue(details.getBreedName())
        );

        System.out.println(
                "Variante: " + formatValue(details.getVariantName())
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

        System.out.println(
                "Qualidade: "
                        + formatQuality(details.getPhotoQuality())
        );

        System.out.println(
                "Fotografia: " + details.getPhotoUrl()
        );

        System.out.println(
                "Data da observação: "
                        + formatDate(
                        details.getObservation().getCreatedAt()
                )
        );

        System.out.println(
                "Data de obtenção: "
                        + formatDate(
                        details.getCard().getCreatedAt()
                )
        );

        System.out.println(
                "Favorita: "
                        + (details.getCard().isFavorite()
                        ? "Sim"
                        : "Não")
        );

        waitForEnter(scanner);
    }

    private void changeFavorite(
            Scanner scanner,
            int trainerId,
            boolean favorite) throws SQLException {

        System.out.print("Digite o ID da carta: ");

        int cardId = readNumber(scanner);

        cardService.setFavorite(
                trainerId,
                cardId,
                favorite
        );

        System.out.println(
                favorite
                        ? "Carta adicionada aos favoritos!"
                        : "Carta removida dos favoritos!"
        );
    }

    private void showStatistics(
            Scanner scanner,
            int trainerId) throws SQLException {

        CardStatistics stats =
                cardService.getStatistics(trainerId);

        System.out.println(
                "\n========== ESTATÍSTICAS =========="
        );

        System.out.println(
                "Total de cartas: " + stats.getTotalCards()
        );

        System.out.println(
                "Espécies únicas: " + stats.getUniqueSpecies()
        );

        System.out.println(
                "Cartas repetidas: " + stats.getRepeatedCards()
        );

        System.out.printf(
                "Favoritas: %d (%.1f%%)%n",
                stats.getFavoriteCards(),
                stats.getFavoritePercentage()
        );

        System.out.printf(
                "Fotos avaliadas: %d (%.1f%%)%n",
                stats.getAssessedCards(),
                stats.getAssessedPercentage()
        );

        System.out.println(
                "Fotos não avaliadas: "
                        + stats.getUnassessedCards()
        );

        if (stats.hasAssessedCards()) {

            System.out.printf(
                    "Qualidade média: %.2f estrelas%n",
                    stats.getAveragePhotoQuality()
            );

        } else {

            System.out.println(
                    "Qualidade média: Não avaliada"
            );
        }

        System.out.println("\n--- RARIDADES ---");

        for (Rarity rarity : Rarity.values()) {

            int count = stats.getRarityDistribution()
                    .getOrDefault(rarity, 0);

            double percentage =
                    stats.getRarityPercentage(rarity);

            System.out.printf(
                    "%s: %d (%.1f%%)%n",
                    rarity.getDisplayName(),
                    count,
                    percentage
            );
        }

        System.out.println("\n--- QUALIDADE ---");

        for (PhotoQuality quality : PhotoQuality.values()) {

            int count = stats.getQualityDistribution()
                    .getOrDefault(quality, 0);

            System.out.printf(
                    "%d estrela(s): %d%n",
                    quality.getStars(),
                    count
            );
        }

        System.out.println("\n--- GRUPOS ---");

        stats.getGroupDistribution()

                .entrySet()

                .stream()

                .sorted(Map.Entry.comparingByKey())

                .forEach(entry ->

                        System.out.println(
                                entry.getKey()
                                        + ": "
                                        + entry.getValue()
                        )
                );

        waitForEnter(scanner);
    }

    private void showActiveFilters(CardFilter filter) {

        System.out.println("\n--- FILTROS ATIVOS ---");

        System.out.println(
                "Raridade da carta: "
                        + (filter.getCardRarity() == null
                        ? "Todas"
                        : filter.getCardRarity().getDisplayName())
        );

        System.out.println(
                "Raridade da espécie: "
                        + (filter.getAnimalRarity() == null
                        ? "Todas"
                        : filter.getAnimalRarity().getDisplayName())
        );

        String quality = "Todas";

        if (filter.isUnassessedOnly()) {

            quality = "Não avaliadas";

        } else if (filter.getPhotoQuality() != null) {

            quality = formatQuality(filter.getPhotoQuality());
        }

        System.out.println("Qualidade: " + quality);

        System.out.println(
                "Espécie: "
                        + (filter.getAnimalId() == null
                        ? "Todas"
                        : filter.getAnimalId())
        );

        System.out.println(
                "Grupo: "
                        + (filter.getGroupId() == null
                        ? "Todos"
                        : filter.getGroupId())
        );

        System.out.println(
                "Apenas favoritas: "
                        + (filter.isFavoritesOnly()
                        ? "Sim"
                        : "Não")
        );

        System.out.println(
                "Data inicial: "
                        + (filter.getStartDate() == null
                        ? "Sem limite"
                        : filter.getStartDate()
                        .format(INPUT_DATE_FORMATTER))
        );

        System.out.println(
                "Data final: "
                        + (filter.getEndDate() == null
                        ? "Sem limite"
                        : filter.getEndDate()
                        .format(INPUT_DATE_FORMATTER))
        );

        System.out.println(
                "Ordenação: " + filter.getSort()
        );
    }

    private void showOptions() {

        System.out.println("\n--- OPÇÕES ---");

        System.out.println("1 - Listar cartas");
        System.out.println("2 - Filtrar por raridade da carta");
        System.out.println("3 - Filtrar por raridade da espécie");
        System.out.println("4 - Filtrar por qualidade");
        System.out.println("5 - Filtrar por espécie");
        System.out.println("6 - Filtrar por grupo");
        System.out.println("7 - Alternar filtro de favoritos");
        System.out.println("8 - Filtrar por data");
        System.out.println("9 - Alterar ordenação");
        System.out.println("10 - Detalhes de uma carta");
        System.out.println("11 - Favoritar carta");
        System.out.println("12 - Remover dos favoritos");
        System.out.println("13 - Estatísticas da coleção");
        System.out.println("14 - Limpar filtros");
        System.out.println("0 - Voltar");

        System.out.print("Escolha: ");
    }

    public void showMenu(
            Scanner scanner,
            int trainerId) {

        CardFilter filter =
                cardService.createDefaultFilter();

        boolean running = true;

        while (running) {

            try {

                CardStatistics stats =
                        cardService.getStatistics(trainerId);

                System.out.println(
                        "\n========== MINHA COLEÇÃO =========="
                );

                System.out.println(
                        "Total de cartas: " + stats.getTotalCards()
                );

                System.out.println(
                        "Espécies representadas: "
                                + stats.getUniqueSpecies()
                );

                System.out.println(
                        "Favoritas: " + stats.getFavoriteCards()
                );

                showActiveFilters(filter);

                showOptions();

                int option = readNumber(scanner);

                switch (option) {

                    case 1 -> {

                        List<CardDetails> cards =
                                cardService.getCollection(
                                        trainerId,
                                        filter
                                );

                        showCards(cards);

                        waitForEnter(scanner);
                    }

                    case 2 -> filter.setCardRarity(
                            selectRarity(scanner)
                    );

                    case 3 -> filter.setAnimalRarity(
                            selectRarity(scanner)
                    );

                    case 4 -> selectQuality(
                            scanner,
                            filter
                    );

                    case 5 -> filter.setAnimalId(
                            selectAnimal(scanner)
                    );

                    case 6 -> filter.setGroupId(
                            selectGroup(scanner)
                    );

                    case 7 -> {

                        filter.setFavoritesOnly(
                                !filter.isFavoritesOnly()
                        );

                        System.out.println(
                                "Filtro de favoritos atualizado."
                        );
                    }

                    case 8 -> selectDateRange(
                            scanner,
                            filter
                    );

                    case 9 -> filter.setSort(
                            selectSort(scanner)
                    );

                    case 10 -> showDetails(
                            scanner,
                            trainerId
                    );

                    case 11 -> changeFavorite(
                            scanner,
                            trainerId,
                            true
                    );

                    case 12 -> changeFavorite(
                            scanner,
                            trainerId,
                            false
                    );

                    case 13 -> showStatistics(
                            scanner,
                            trainerId
                    );

                    case 14 -> {

                        filter =
                                cardService.createDefaultFilter();

                        System.out.println(
                                "Filtros removidos!"
                        );
                    }

                    case 0 -> running = false;

                    default -> System.out.println(
                            "Opção inválida."
                    );
                }

            } catch (IllegalArgumentException
                     | IllegalStateException e) {

                System.out.println(
                        "Erro: " + e.getMessage()
                );

            } catch (SQLException e) {

                System.out.println(
                        "Erro no banco: " + e.getMessage()
                );

                return;
            }
        }
    }
    private LocalDate readDate(Scanner scanner) {

        String input = scanner.nextLine().strip();

        if (input.isEmpty()) {
            return null;
        }

        try {
            return LocalDate.parse(
                    input,
                    INPUT_DATE_FORMATTER
            );

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Data inválida. Utilize dd/MM/yyyy."
            );
        }
    }

    private void selectDateRange(
            Scanner scanner,
            CardFilter filter) {

        System.out.print(
                "Data inicial (ENTER para ignorar): "
        );

        LocalDate startDate = readDate(scanner);

        System.out.print(
                "Data final (ENTER para ignorar): "
        );

        LocalDate endDate = readDate(scanner);

        if (startDate != null
                && endDate != null
                && startDate.isAfter(endDate)) {

            throw new IllegalArgumentException(
                    "A data inicial não pode ser posterior à final."
            );
        }

        filter.setStartDate(startDate);
        filter.setEndDate(endDate);
    }
}