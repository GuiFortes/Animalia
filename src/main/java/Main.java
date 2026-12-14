import model.Trainer;
import java.util.Scanner;
import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import service.AuthService;
import service.TrainerService;
import view.AnimalView;
import service.XpService;
import view.ObservationView;
import view.PokedexView;
import view.HistoryView;
import service.AchievementService;

import model.Achievement;
import model.AchievementRewardResult;

import view.AchievementView;

public class Main {

    public static void main(String[] args) {
        testConnection();

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            showMenu();

            String option = scanner.nextLine();

            switch (option) {
                case "1" -> login(scanner);

                case "2" -> register(scanner);

                case "3" -> new AnimalView().showMenu(scanner);

                case "0" -> {
                    System.out.println("Até logo, treinador!");
                    running = false;
                }

                default -> {
                    System.out.println("Opção inválida!");
                }
            }
        }

        scanner.close();
    }

    public static void showMenu() {
        System.out.println("\n================================");
        System.out.println("            ANIMALIA");
        System.out.println("================================");

        System.out.println("[1] Entrar");
        System.out.println("[2] Criar conta");
        System.out.println("[3] Catálogo de animais");
        System.out.println("[0] Sair");

        System.out.print("\nEscolha uma opção: ");
    }

    public static void login(Scanner scanner) {

        System.out.println("\n====== LOGIN ======");

        System.out.print("E-mail: ");
        String email = scanner.nextLine();

        System.out.print("Senha: ");
        String password = scanner.nextLine();

        AuthService authService = new AuthService();

        try {

            Trainer trainer = authService.login(email, password);

            System.out.println("\nLogin realizado com sucesso!");

            showTrainerMenu(scanner, trainer);

        } catch (IllegalArgumentException e) {

            System.out.println(e.getMessage());

        } catch (SQLException e) {

            System.out.println("Erro ao realizar login.");
        }
    }

    public static void register(Scanner scanner) {

        System.out.println("\n====== CADASTRO ======");

        System.out.print("Nome de usuário: ");
        String username = scanner.nextLine();

        System.out.print("E-mail: ");
        String email = scanner.nextLine();

        System.out.print("Senha: ");
        String password = scanner.nextLine();

        System.out.print("Confirme sua senha: ");
        String confirmPassword = scanner.nextLine();

        AuthService authService = new AuthService();

        try {

            authService.register(
                    username,
                    email,
                    password,
                    confirmPassword
            );

            System.out.println("Treinador cadastrado com sucesso!");

        } catch (IllegalArgumentException e) {

            System.out.println(e.getMessage());

        } catch (SQLIntegrityConstraintViolationException e) {

            if (e.getErrorCode() == 1062) {
                System.out.println("Nome de usuário ou e-mail já cadastrado.");
            } else {
                System.out.println("Os dados violam uma restrição do banco.");
            }

        } catch (SQLException e) {

            System.out.println("Erro ao cadastrar treinador.");
        }
    }

    public static void testConnection() {
        try (Connection connection = DatabaseConnection.getConnection()) {
            System.out.println("Conexão com MySQL realizada com sucesso!");
        } catch (SQLException e) {
            System.out.println("Erro ao conectar com o banco de dados.");
            System.out.println(e.getMessage());
        }
    }


    public static void showTrainerMenu(Scanner scanner, Trainer trainer) {

        boolean loggedIn = true;

        try {

            AchievementService achievementService =
                    new AchievementService();

            AchievementRewardResult result =
                    achievementService.processAchievements(
                            trainer
                    );

            if (result.hasNewAchievements()) {

                System.out.println(
                        "\n====== CONQUISTAS DESBLOQUEADAS ======"
                );

                for (Achievement achievement :
                        result.getUnlockedAchievements()) {

                    System.out.printf(
                            "%s | +%d XP%n",
                            achievement.getName(),
                            achievement.getXpReward()
                    );
                }

                System.out.println(
                        "\nXP recebido: +" + result.getTotalXp()
                );

                if (result.hasLeveledUp()) {

                    System.out.printf(
                            "Você subiu do nível %d para o nível %d!%n",
                            result.getPreviousLevel(),
                            result.getFinalLevel()
                    );
                }
            }

        } catch (SQLException | RuntimeException e) {

            System.out.println(
                    "Erro ao processar conquistas: "
                            + e.getMessage()
            );
        }

        while (loggedIn) {

            System.out.println("\n================================");
            System.out.println("            ANIMALIA");
            System.out.println("================================");

            System.out.println("Treinador: " + trainer.getUsername());
            System.out.println("Nível: " + trainer.getLevel());
            System.out.println("XP: " + trainer.getXp());

            System.out.println("--------------------------------");

            System.out.println("[1] Meu perfil");
            System.out.println("[2] Catálogo de animais");
            System.out.println("[3] Editar perfil");
            System.out.println("[4] Registrar descoberta");
            System.out.println("[5] Minha Pokédex");
            System.out.println("[6] Meu histórico");
            System.out.println("[7] Minhas conquistas");
            System.out.println("[0] Sair da conta");

            System.out.print("\nEscolha uma opção: ");

            String option = scanner.nextLine();

            switch (option) {

                case "1" -> showProfile(trainer);

                case "2" -> new AnimalView().showMenu(scanner);

                case "3" -> editProfile(scanner, trainer);

                case "4" -> new ObservationView()
                        .registerDiscovery(scanner, trainer);

                case "5" -> new PokedexView()
                        .showMenu(scanner, trainer.getId());

                case "6" -> new HistoryView()
                        .showMenu(scanner, trainer.getId());

                case "7" -> new AchievementView()
                        .showMenu(scanner, trainer.getId());

                case "0" -> {
                    System.out.println("Logout realizado com sucesso!");
                    loggedIn = false;
                }

                default -> {
                    System.out.println("Opção inválida!");
                }
            }
        }
    }


    public static void showProfile(Trainer trainer) {

        System.out.println("\n====== MEU PERFIL ======");

        System.out.println("ID: " + trainer.getId());
        System.out.println("Nome: " + trainer.getUsername());
        System.out.println("E-mail: " + trainer.getEmail());
        System.out.println("Nível: " + trainer.getLevel());
        System.out.println("XP: " + trainer.getXp());

        String bio = trainer.getBio();

        if (bio == null || bio.isBlank()) {
            System.out.println("Bio: Nenhuma descrição");
        } else {
            System.out.println("Bio: " + bio);
        }

        XpService xpService = new XpService();

        System.out.println("Progresso do nível: "
                + xpService.calculateLevelProgress(trainer.getXp())
                + "/500 XP");

        System.out.println("XP para o próximo nível: "
                + xpService.calculateXpToNextLevel(trainer.getXp()));
    }

    public static void editProfile(Scanner scanner, Trainer trainer) {

        System.out.println("\n====== EDITAR PERFIL ======");

        System.out.println("Nome atual: " + trainer.getUsername());

        System.out.print("Novo nome de usuário: ");
        String username = scanner.nextLine();

        System.out.print("Nova biografia: ");
        String bio = scanner.nextLine();

        TrainerService trainerService = new TrainerService();

        try {

            trainerService.updateProfile(trainer, username, bio);

            System.out.println("Perfil atualizado com sucesso!");

        } catch (IllegalArgumentException | IllegalStateException e) {

            System.out.println(e.getMessage());

        } catch (SQLIntegrityConstraintViolationException e) {

            if (e.getErrorCode() == 1062) {
                System.out.println("Nome de usuário já utilizado.");
            } else {
                System.out.println("Os dados violam uma restrição do banco.");
            }

        } catch (SQLException e) {

            System.out.println("Erro ao atualizar perfil.");
        }
    }
}