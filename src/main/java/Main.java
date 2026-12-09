import model.Trainer;
import java.util.Scanner;
import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;
import dao.AnimalDAO;
import model.Animal;
import java.util.List;
import service.AuthService;
import java.sql.SQLIntegrityConstraintViolationException;
import model.Trainer;
import service.TrainerService;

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

                case "3" -> showAnimals();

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

    public static void showAnimals() {

        AnimalDAO animalDAO = new AnimalDAO();

        try {
            List<Animal> animals = animalDAO.findAll();

            System.out.println("\n====== CATÁLOGO ======");
            System.out.println("Total de animais: " + animals.size());

            for (Animal animal : animals) {
                System.out.println("------------------------");
                System.out.println("ID: " + animal.getId());
                System.out.println("Nome: " + animal.getName());
                System.out.println("Nome científico: " + animal.getScientificName());
                System.out.println("Raridade: " + animal.getRarity());
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar animais.");
            System.out.println(e.getMessage());
        }
    }

    public static void showTrainerMenu(Scanner scanner, Trainer trainer) {

        boolean loggedIn = true;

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
            System.out.println("[0] Sair da conta");

            System.out.print("\nEscolha uma opção: ");

            String option = scanner.nextLine();

            switch (option) {

                case "1" -> showProfile(trainer);

                case "2" -> showAnimals();

                case "3" -> editProfile(scanner, trainer);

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