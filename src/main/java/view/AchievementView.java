package view;

import model.Achievement;
import model.AchievementProgress;
import model.AchievementStatistics;

import model.enums.AchievementFilter;
import model.enums.AchievementSort;
import model.enums.RequirementType;

import service.AchievementService;

import java.sql.SQLException;

import java.time.format.DateTimeFormatter;

import java.util.List;
import java.util.Scanner;

public class AchievementView {

    private final AchievementService achievementService =
            new AchievementService();

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private String createProgressBar(double percentage) {

        int size = 20;

        int filled = (int) (percentage / 100 * size);

        filled = Math.max(0, Math.min(size, filled));

        return "["
                + "#".repeat(filled)
                + "-".repeat(size - filled)
                + "]";
    }

    private void showStatistics(
            AchievementStatistics statistics) {

        System.out.println(
                "\n====== MINHAS CONQUISTAS ======"
        );

        System.out.printf(
                "Desbloqueadas: %d/%d%n",
                statistics.getUnlockedAchievements(),
                statistics.getTotalAchievements()
        );

        System.out.println(
                "Bloqueadas: "
                        + statistics.getLockedAchievements()
        );

        System.out.println(
                "XP das conquistas: "
                        + statistics.getTotalXpEarned()
        );

        System.out.printf(
                "Conclusão: %s %.1f%%%n",
                createProgressBar(
                        statistics.getCompletionPercentage()
                ),
                statistics.getCompletionPercentage()
        );
    }

    private void showList(
            List<AchievementProgress> entries) {

        if (entries.isEmpty()) {

            System.out.println(
                    "\nNenhuma conquista encontrada."
            );

            return;
        }

        System.out.println("\n====== CONQUISTAS ======");

        for (AchievementProgress entry : entries) {

            Achievement achievement =
                    entry.getAchievement();

            String status = entry.isUnlocked()
                    ? "DESBLOQUEADA"
                    : "BLOQUEADA";

            System.out.printf(
                    "%n#%d | %s | %s%n",
                    achievement.getId(),
                    achievement.getName(),
                    status
            );

            System.out.printf(
                    "%s: %d/%d%n",
                    achievement.getRequirementType()
                            .getDisplayName(),
                    entry.getCurrentValue(),
                    achievement.getRequirementValue()
            );

            System.out.printf(
                    "%s %.1f%% | +%d XP%n",
                    createProgressBar(entry.getPercentage()),
                    entry.getPercentage(),
                    achievement.getXpReward()
            );
        }

        System.out.println(
                "\nTotal exibido: " + entries.size()
        );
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

    private RequirementType selectRequirement(
            Scanner scanner) {

        RequirementType[] types =
                RequirementType.values();

        System.out.println("\n====== REQUISITOS ======");

        System.out.println("[0] Todos");

        for (int i = 0; i < types.length; i++) {

            System.out.printf(
                    "[%d] %s%n",
                    i + 1,
                    types[i].getDisplayName()
            );
        }

        int option = readNumber(scanner);

        if (option == 0) {

            return null;
        }

        if (option < 1 || option > types.length) {

            throw new IllegalArgumentException(
                    "Requisito inválido."
            );
        }

        return types[option - 1];
    }

    private AchievementSort selectSort(
            Scanner scanner) {

        System.out.println("\n====== ORDENAÇÃO ======");

        System.out.println("[1] Nome");

        System.out.println("[2] Maior progresso");

        System.out.println("[3] Maior recompensa de XP");

        System.out.println("[4] Desbloqueios recentes");

        return switch (readNumber(scanner)) {

            case 1 -> AchievementSort.NAME;

            case 2 -> AchievementSort.PROGRESS;

            case 3 -> AchievementSort.HIGHEST_XP;

            case 4 -> AchievementSort.RECENTLY_UNLOCKED;

            default -> throw new IllegalArgumentException(
                    "Ordenação inválida."
            );
        };
    }

    private void showDetails(
            Scanner scanner,
            List<AchievementProgress> entries) {

        System.out.print("\nID da conquista: ");

        int achievementId = readNumber(scanner);

        AchievementProgress entry = entries.stream()
                .filter(item ->
                        item.getAchievement().getId()
                                == achievementId
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Conquista não encontrada."
                        )
                );

        Achievement achievement = entry.getAchievement();

        System.out.println(
                "\n====== DETALHES DA CONQUISTA ======"
        );

        System.out.println(
                "Nome: " + achievement.getName()
        );

        System.out.println(
                "Descrição: " + achievement.getDescription()
        );

        System.out.println(
                "Requisito: "
                        + achievement.getRequirementType()
                        .getDisplayName()
        );

        System.out.println(
                "Progresso atual: " + entry.getCurrentValue()
        );

        System.out.println(
                "Valor necessário: "
                        + achievement.getRequirementValue()
        );

        System.out.println(
                "Restante: " + entry.getRemainingValue()
        );

        System.out.printf(
                "Progresso: %s %.1f%%%n",
                createProgressBar(entry.getPercentage()),
                entry.getPercentage()
        );

        System.out.println(
                "Recompensa: " + achievement.getXpReward() + " XP"
        );

        if (entry.isUnlocked()) {

            System.out.println("Status: DESBLOQUEADA");

            System.out.println(
                    "Desbloqueada em: "
                            + entry.getUnlockedAt()
                            .format(DATE_FORMATTER)
            );

        } else {

            System.out.println("Status: BLOQUEADA");
        }

        System.out.println(
                "\nPressione ENTER para voltar."
        );

        scanner.nextLine();
    }

    public void showMenu(
            Scanner scanner,
            int trainerId) {

        AchievementFilter filter =
                AchievementFilter.ALL;

        AchievementSort sort =
                AchievementSort.NAME;

        RequirementType requirementType = null;

        boolean running = true;

        while (running) {

            try {

                List<AchievementProgress> entries =
                        achievementService.getAchievements(
                                trainerId
                        );

                AchievementStatistics statistics =
                        achievementService.getStatistics(
                                entries
                        );

                List<AchievementProgress> filtered =
                        achievementService.filterByStatus(
                                entries,
                                filter
                        );

                filtered =
                        achievementService.filterByRequirement(
                                filtered,
                                requirementType
                        );

                filtered =
                        achievementService.sortAchievements(
                                filtered,
                                sort
                        );

                showStatistics(statistics);

                showList(filtered);

                System.out.println("\n====== OPÇÕES ======");

                System.out.println("[1] Todas as conquistas");

                System.out.println("[2] Desbloqueadas");

                System.out.println("[3] Bloqueadas");

                System.out.println("[4] Filtrar por requisito");

                System.out.println("[5] Alterar ordenação");

                System.out.println("[6] Detalhes da conquista");

                System.out.println("[7] Próximas conquistas");

                System.out.println("[8] Limpar filtros");

                System.out.println("[0] Voltar");

                System.out.print("\nEscolha: ");

                String option = scanner.nextLine().strip();

                switch (option) {

                    case "1" -> {

                        filter = AchievementFilter.ALL;

                        requirementType = null;
                    }

                    case "2" -> filter =
                            AchievementFilter.UNLOCKED;

                    case "3" -> filter =
                            AchievementFilter.LOCKED;

                    case "4" -> requirementType =
                            selectRequirement(scanner);

                    case "5" -> sort =
                            selectSort(scanner);

                    case "6" -> showDetails(
                            scanner,
                            entries
                    );

                    case "7" -> {

                        filter = AchievementFilter.LOCKED;

                        requirementType = null;

                        sort = AchievementSort.PROGRESS;
                    }

                    case "8" -> {

                        filter = AchievementFilter.ALL;

                        requirementType = null;

                        sort = AchievementSort.NAME;
                    }

                    case "0" -> running = false;

                    default -> System.out.println(
                            "Opção inválida."
                    );
                }

            } catch (IllegalArgumentException e) {

                System.out.println(e.getMessage());

            } catch (SQLException e) {

                System.out.println(
                        "Erro ao consultar conquistas: "
                                + e.getMessage()
                );

                return;
            }
        }
    }


}