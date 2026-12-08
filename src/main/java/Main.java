import model.Trainer;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            showMenu();

            String option = scanner.nextLine();

            switch (option) {
                case "1" -> login(scanner);

                case "2" -> register(scanner);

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
        System.out.println("[0] Sair");

        System.out.print("\nEscolha uma opção: ");
    }

    public static void login(Scanner scanner) {
        System.out.println("\n====== LOGIN ======");

        System.out.print("E-mail: ");
        String email = scanner.nextLine();

        System.out.print("Senha: ");
        String password = scanner.nextLine();

        System.out.println("Login ainda não implementado.");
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

        if (!password.equals(confirmPassword)) {
            System.out.println("As senhas não coincidem!");
            return;
        }

        Trainer trainer = new Trainer(username, email);

        System.out.println("\nTreinador criado em memória!");
        System.out.println("Nome: " + trainer.getUsername());
        System.out.println("E-mail: " + trainer.getEmail());
        System.out.println("Nível: " + trainer.getLevel());
        System.out.println("XP: " + trainer.getXp());
    }
}