package view;

import dao.AnimalDAO;

import model.Animal;
import model.HistoryFilter;
import model.Observation;
import model.ObservationHistoryEntry;
import model.PageResult;

import model.enums.HistorySort;
import model.enums.ObservationStatus;

import service.HistoryService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import java.util.List;
import java.util.Scanner;

public class HistoryView {

    private static final int PAGE_SIZE = 5;

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final DateTimeFormatter INPUT_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    private final HistoryService historyService =
            new HistoryService();

    private final AnimalDAO animalDAO =
            new AnimalDAO();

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

    private String formatValue(Object value) {

        return value == null
                ? "Não informado"
                : value.toString();
    }

    private String formatDate(LocalDateTime date) {

        if (date == null) {

            return "Não registrada";
        }

        return date.format(DATE_FORMATTER);
    }

    private String formatStatus(ObservationStatus status) {

        return switch (status) {

            case APPROVED -> "Aprovada";

            case PENDING -> "Pendente";

            case REJECTED -> "Rejeitada";
        };
    }

    private void showEntries(
            PageResult<ObservationHistoryEntry> result) {

        System.out.println(
                "\nTotal de observações: "
                        + result.getTotalItems()
        );

        if (result.getItems().isEmpty()) {

            System.out.println(
                    "Nenhuma observação encontrada."
            );

            return;
        }

        System.out.println(
                "Página: " + result.getPage()
                        + "/" + result.getTotalPages()
        );

        System.out.println("--------------------------------");

        for (ObservationHistoryEntry entry :
                result.getItems()) {

            Observation observation =
                    entry.getObservation();

            String favorite = observation.isFavorite()
                    ? " | ♥"
                    : "";

            System.out.printf(
                    "#%d | %s | %s | +%d XP%s%n",

                    observation.getId(),

                    formatValue(entry.getAnimalName()),

                    formatStatus(observation.getStatus()),

                    observation.getXpEarned(),

                    favorite
            );
        }
    }

    private Integer selectAnimal(Scanner scanner)
            throws SQLException {

        List<Animal> animals = animalDAO.findAll();

        System.out.println("\n====== ESPÉCIES ======");

        System.out.println("[0] Todas as espécies");

        for (Animal animal : animals) {

            System.out.printf(
                    "[%d] %s%n",
                    animal.getId(),
                    animal.getName()
            );
        }

        System.out.print("\nEscolha uma espécie: ");

        int animalId = readNumber(scanner);

        if (animalId == 0) {

            return null;
        }

        for (Animal animal : animals) {

            if (animal.getId() == animalId) {

                return animalId;
            }
        }

        throw new IllegalArgumentException(
                "Espécie inválida."
        );
    }

    private ObservationStatus selectStatus(
            Scanner scanner) {

        System.out.println("\n====== STATUS ======");

        System.out.println("[0] Todos");
        System.out.println("[1] Aprovadas");
        System.out.println("[2] Pendentes");
        System.out.println("[3] Rejeitadas");

        System.out.print("\nEscolha um status: ");

        return switch (readNumber(scanner)) {

            case 0 -> null;

            case 1 -> ObservationStatus.APPROVED;

            case 2 -> ObservationStatus.PENDING;

            case 3 -> ObservationStatus.REJECTED;

            default -> throw new IllegalArgumentException(
                    "Status inválido."
            );
        };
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
                    "Data inválida. Utilize DD/MM/AAAA."
            );
        }
    }

    private void selectDateRange(
            Scanner scanner,
            HistoryFilter filter) {

        System.out.println("\n====== PERÍODO ======");

        System.out.println(
                "Deixe em branco para não limitar a data."
        );

        System.out.print("Data inicial (DD/MM/AAAA): ");

        LocalDate startDate = readDate(scanner);

        System.out.print("Data final (DD/MM/AAAA): ");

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

    private HistorySort selectSort(Scanner scanner) {

        System.out.println("\n====== ORDENAÇÃO ======");

        System.out.println("[1] Mais recentes");
        System.out.println("[2] Mais antigas");
        System.out.println("[3] Maior XP");
        System.out.println("[4] Menor XP");

        System.out.print("\nEscolha uma opção: ");

        return switch (readNumber(scanner)) {

            case 1 -> HistorySort.NEWEST_FIRST;

            case 2 -> HistorySort.OLDEST_FIRST;

            case 3 -> HistorySort.HIGHEST_XP;

            case 4 -> HistorySort.LOWEST_XP;

            default -> throw new IllegalArgumentException(
                    "Ordenação inválida."
            );
        };
    }

    private void showDetails(
            Scanner scanner,
            int trainerId) throws SQLException {

        System.out.print("\nID da observação: ");

        int observationId = readNumber(scanner);

        ObservationHistoryEntry entry =
                historyService.getObservationDetails(
                        trainerId,
                        observationId
                );

        Observation observation =
                entry.getObservation();

        System.out.println("\n====== DETALHES ======");

        System.out.println(
                "ID: " + observation.getId()
        );

        System.out.println(
                "Animal: " + formatValue(entry.getAnimalName())
        );

        System.out.println(
                "Raça: " + formatValue(entry.getBreedName())
        );

        System.out.println(
                "Variante: " + formatValue(entry.getVariantName())
        );

        System.out.println(
                "Foto: " + formatValue(observation.getPhotoUrl())
        );

        System.out.println(
                "Confiança da IA: "
                        + formatValue(observation.getConfidence())
        );

        System.out.println(
                "Qualidade da foto: "
                        + formatValue(observation.getPhotoQuality())
        );

        System.out.println(
                "Status: "
                        + formatStatus(observation.getStatus())
        );

        System.out.println(
                "XP recebido: " + observation.getXpEarned()
        );

        System.out.println(
                "Favorito: "
                        + (observation.isFavorite() ? "Sim" : "Não")
        );

        System.out.println(
                "Data: " + formatDate(observation.getCreatedAt())
        );

        System.out.print("\nPressione Enter para continuar...");

        scanner.nextLine();
    }

    private void changeFavorite(
            Scanner scanner,
            int trainerId,
            boolean favorite) throws SQLException {

        System.out.print("\nID da observação: ");

        int observationId = readNumber(scanner);

        historyService.setFavorite(
                trainerId,
                observationId,
                favorite
        );

        if (favorite) {

            System.out.println(
                    "Observação favoritada com sucesso!"
            );

        } else {

            System.out.println(
                    "Observação removida dos favoritos!"
            );
        }
    }

    private void showOptions(HistoryFilter filter) {

        System.out.println("--------------------------------");

        System.out.println("[1] Filtrar por espécie");
        System.out.println("[2] Filtrar por status");
        System.out.println("[3] Filtrar por data");

        System.out.println(
                "[4] Somente favoritos: "
                        + (filter.isFavoritesOnly() ? "Sim" : "Não")
        );

        System.out.println("[5] Alterar ordenação");
        System.out.println("[6] Visualizar detalhes");
        System.out.println("[7] Favoritar observação");
        System.out.println("[8] Desfavoritar observação");
        System.out.println("[9] Limpar filtros");

        System.out.println("[N] Próxima página");
        System.out.println("[P] Página anterior");

        System.out.println("[0] Voltar");

        System.out.print("\nEscolha uma opção: ");
    }

    public void showMenu(
            Scanner scanner,
            int trainerId) {

        HistoryFilter filter =
                historyService.createDefaultFilter();

        int page = 1;

        boolean running = true;

        while (running) {

            try {

                PageResult<ObservationHistoryEntry> result =
                        historyService.getHistory(
                                trainerId,
                                filter,
                                page,
                                PAGE_SIZE
                        );

                // Corrige páginas que deixaram de existir
                if (page > 1
                        && page > result.getTotalPages()) {

                    page = (int) Math.max(
                            1,
                            result.getTotalPages()
                    );

                    continue;
                }

                System.out.println("\n================================");
                System.out.println("     HISTÓRICO DE DESCOBERTAS");
                System.out.println("================================");

                showEntries(result);

                showOptions(filter);

                String option = scanner.nextLine().strip();

                switch (option.toUpperCase(java.util.Locale.ROOT)) {

                    case "1" -> {

                        filter.setAnimalId(
                                selectAnimal(scanner)
                        );

                        page = 1;
                    }

                    case "2" -> {

                        filter.setStatus(
                                selectStatus(scanner)
                        );

                        page = 1;
                    }

                    case "3" -> {

                        selectDateRange(scanner, filter);

                        page = 1;
                    }

                    case "4" -> {

                        filter.setFavoritesOnly(
                                !filter.isFavoritesOnly()
                        );

                        page = 1;
                    }

                    case "5" -> {

                        filter.setSort(
                                selectSort(scanner)
                        );

                        page = 1;
                    }

                    case "6" -> showDetails(
                            scanner,
                            trainerId
                    );

                    case "7" -> changeFavorite(
                            scanner,
                            trainerId,
                            true
                    );

                    case "8" -> changeFavorite(
                            scanner,
                            trainerId,
                            false
                    );

                    case "9" -> {

                        filter =
                                historyService.createDefaultFilter();

                        page = 1;

                        System.out.println(
                                "Filtros removidos!"
                        );
                    }

                    case "N" -> {

                        if (result.hasNext()) {

                            page++;

                        } else {

                            System.out.println(
                                    "Você já está na última página."
                            );
                        }
                    }

                    case "P" -> {

                        if (result.hasPrevious()) {

                            page--;

                        } else {

                            System.out.println(
                                    "Você já está na primeira página."
                            );
                        }
                    }

                    case "0" -> running = false;

                    default -> System.out.println(
                            "Opção inválida!"
                    );
                }

            } catch (IllegalArgumentException
                     | IllegalStateException e) {

                System.out.println(e.getMessage());

            } catch (SQLException e) {

                System.out.println(
                        "Erro ao consultar o histórico."
                );

                return;
            }
        }
    }
}