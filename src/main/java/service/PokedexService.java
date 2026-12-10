package service;

import dao.PokedexDAO;

import model.PokedexEntry;
import model.CollectionProgress;

import model.enums.DiscoveryFilter;
import model.enums.PokedexSort;
import model.enums.Rarity;

import java.sql.SQLException;

import java.util.List;
import java.util.Comparator;

import model.GroupProgress;

import dao.AnimalDAO;

import model.Animal;
import model.Breed;
import model.Variant;
import model.DiscoveryEntry;
import model.AnimalDiscoveryDetails;

public class PokedexService {

    private final PokedexDAO pokedexDAO = new PokedexDAO();

    public double calculatePercentage(int discovered, int total) {

        if (total == 0) {
            return 0.0;
        }

        return (double) discovered / total * 100;
    }

    public CollectionProgress getProgress(int trainerId)
            throws SQLException {

        return pokedexDAO.getCollectionProgress(trainerId);
    }

    public List<PokedexEntry> filterByDiscovery(
            List<PokedexEntry> entries,
            DiscoveryFilter filter) {

        return switch (filter) {

            case ALL -> entries;

            case DISCOVERED -> entries.stream()
                    .filter(entry -> entry.isDiscovered())
                    .toList();

            case UNDISCOVERED -> entries.stream()
                    .filter(entry -> !entry.isDiscovered())
                    .toList();
        };
    }

    public List<PokedexEntry> filterByRarity(
            List<PokedexEntry> entries,
            Rarity rarity) {

        if (rarity == null) {
            return entries;
        }

        return entries.stream()
                .filter(entry ->
                        entry.getAnimal().getRarity() == rarity
                )
                .toList();
    }

    public List<PokedexEntry> sortEntries(
            List<PokedexEntry> entries,
            PokedexSort sort) {

        Comparator<PokedexEntry> comparator = switch (sort) {

            case NAME -> Comparator.comparing(
                    entry -> entry.getAnimal().getName(),
                    String.CASE_INSENSITIVE_ORDER
            );

            case RARITY -> Comparator.comparing(
                    entry -> entry.getAnimal().getRarity()
            );

            case DISCOVERED_FIRST -> Comparator
                    .comparing(PokedexEntry::isDiscovered)
                    .reversed();
        };

        return entries.stream()
                .sorted(comparator)
                .toList();
    }

    public List<PokedexEntry> getEntries(
            int trainerId,
            DiscoveryFilter filter,
            Rarity rarity,
            PokedexSort sort) throws SQLException {

        List<PokedexEntry> entries =
                pokedexDAO.findAllEntries(trainerId);

        entries = filterByDiscovery(entries, filter);

        entries = filterByRarity(entries, rarity);

        entries = sortEntries(entries, sort);

        return entries;
    }

    public List<GroupProgress> getGroupProgress(int trainerId)
            throws SQLException {

        return pokedexDAO.getGroupProgress(trainerId);
    }

    private final AnimalDAO animalDAO = new AnimalDAO();

    public Animal getAnimal(int animalId)
            throws SQLException {

        Animal animal = animalDAO.findById(animalId);

        if (animal == null) {
            throw new IllegalArgumentException(
                    "Animal não encontrado."
            );
        }

        return animal;
    }

    public AnimalDiscoveryDetails getAnimalDetails(
            int trainerId,
            int animalId) throws SQLException {

        return pokedexDAO.getAnimalDetails(
                trainerId,
                animalId
        );
    }

    public List<DiscoveryEntry<Breed>> getBreedEntries(
            int trainerId,
            int animalId) throws SQLException {

        return pokedexDAO.getBreedEntries(
                trainerId,
                animalId
        );
    }

    public List<DiscoveryEntry<Variant>> getVariantEntries(
            int trainerId,
            int animalId) throws SQLException {

        return pokedexDAO.getVariantEntries(
                trainerId,
                animalId
        );
    }

}