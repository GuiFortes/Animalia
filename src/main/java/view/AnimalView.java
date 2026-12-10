package view;

import dao.AnimalDAO;
import model.Animal;
import model.enums.Rarity;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import dao.AnimalGroupDAO;
import dao.BreedDAO;
import dao.VariantDAO;

import model.AnimalGroup;
import model.Breed;
import model.Variant;

public class AnimalView {

    private final AnimalDAO animalDAO = new AnimalDAO();
    private final AnimalGroupDAO groupDAO = new AnimalGroupDAO();
    private final BreedDAO breedDAO = new BreedDAO();
    private final VariantDAO variantDAO = new VariantDAO();

    public void showMenu(Scanner scanner) {

        boolean running = true;

        while (running) {

            System.out.println("\n====== CATÁLOGO ======");

            System.out.println("[1] Listar todos");
            System.out.println("[2] Pesquisar animal");
            System.out.println("[3] Filtrar por raridade");
            System.out.println("[4] Detalhes de um animal");
            System.out.println("[5] Filtrar por grupo");
            System.out.println("[0] Voltar");

            System.out.print("\nEscolha uma opção: ");

            String option = scanner.nextLine();

            try {

                switch (option) {

                    case "1" -> showList(animalDAO.findAll());

                    case "2" -> searchAnimals(scanner);

                    case "3" -> filterByRarity(scanner);

                    case "4" -> showDetails(scanner);

                    case "5" -> filterByGroup(scanner);

                    case "0" -> running = false;

                    default -> System.out.println("Opção inválida.");
                }

            } catch (SQLException e) {

                System.out.println("Erro ao consultar o catálogo.");

            } catch (IllegalArgumentException e) {

                System.out.println(e.getMessage());
            }
        }
    }

    private void showList(List<Animal> animals) {

        if (animals.isEmpty()) {
            System.out.println("Nenhum animal encontrado.");
            return;
        }

        System.out.println("\nTotal: " + animals.size());

        for (Animal animal : animals) {

            System.out.println("------------------------");

            System.out.println("ID: " + animal.getId());

            System.out.println("Nome: " + animal.getName());

            System.out.println("Nome científico: "
                    + animal.getScientificName());

            System.out.println("Raridade: "
                    + animal.getRarity().getDisplayName());
        }
    }

    private void searchAnimals(Scanner scanner)
            throws SQLException {

        System.out.print("Nome do animal: ");

        String name = scanner.nextLine().strip();

        if (name.isBlank()) {
            throw new IllegalArgumentException(
                    "Informe um nome para pesquisar."
            );
        }

        showList(animalDAO.findByName(name));
    }

    private void filterByRarity(Scanner scanner)
            throws SQLException {

        Rarity[] rarities = Rarity.values();

        System.out.println("\n====== RARIDADES ======");

        for (int i = 0; i < rarities.length; i++) {

            System.out.println(
                    "[" + (i + 1) + "] "
                            + rarities[i].getDisplayName()
            );
        }

        System.out.print("Escolha uma raridade: ");

        int option = readNumber(scanner);

        if (option < 1 || option > rarities.length) {
            throw new IllegalArgumentException(
                    "Raridade inválida."
            );
        }

        Rarity rarity = rarities[option - 1];

        showList(animalDAO.findByRarity(rarity));
    }

    private void showDetails(Scanner scanner)
            throws SQLException {

        System.out.print("ID do animal: ");

        int id = readNumber(scanner);

        Animal animal = animalDAO.findById(id);

        if (animal == null) {
            System.out.println("Animal não encontrado.");
            return;
        }

        System.out.println("\n====== FICHA DO ANIMAL ======");

        System.out.println("ID: " + animal.getId());
        System.out.println("Nome: " + animal.getName());
        System.out.println("Nome científico: "
                + animal.getScientificName());
        System.out.println("Descrição: " + animal.getDescription());
        System.out.println("Habitat: " + animal.getHabitat());
        System.out.println("Alimentação: " + animal.getDiet());
        System.out.println("Raridade: "
                + animal.getRarity().getDisplayName());
        System.out.println("XP da primeira descoberta: "
                + animal.getRarity().getXpReward());
        System.out.println("Grupo: "
                + animalDAO.findGroupName(animal.getId()));

        showBreedsAndVariants(animal.getId());
    }

    private int readNumber(Scanner scanner) {

        try {

            return Integer.parseInt(scanner.nextLine().strip());

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Digite um número válido."
            );
        }
    }

    private void filterByGroup(Scanner scanner)
            throws SQLException {

        List<AnimalGroup> groups = groupDAO.findAll();

        System.out.println("\n====== GRUPOS ======");

        for (AnimalGroup group : groups) {

            System.out.println(
                    "[" + group.getId() + "] " + group.getName()
            );
        }

        System.out.print("Escolha um grupo: ");

        int groupId = readNumber(scanner);

        boolean exists = false;

        for (AnimalGroup group : groups) {

            if (group.getId() == groupId) {
                exists = true;
                break;
            }
        }

        if (!exists) {
            throw new IllegalArgumentException("Grupo inválido.");
        }

        showList(animalDAO.findByGroup(groupId));
    }

    private void showBreedsAndVariants(int animalId)
            throws SQLException {

        List<Breed> breeds = breedDAO.findByAnimalId(animalId);

        List<Variant> variants = variantDAO.findByAnimalId(animalId);

        System.out.println("\n====== RAÇAS ======");

        if (breeds.isEmpty()) {

            System.out.println("Nenhuma raça cadastrada.");

        } else {

            for (Breed breed : breeds) {

                System.out.println(
                        "[" + breed.getId() + "] " + breed.getName()
                );
            }
        }

        System.out.println("\n====== VARIANTES ======");

        if (variants.isEmpty()) {

            System.out.println("Nenhuma variante cadastrada.");

        } else {

            for (Variant variant : variants) {

                System.out.println(
                        "[" + variant.getId() + "] " + variant.getName()
                );
            }
        }
    }
}