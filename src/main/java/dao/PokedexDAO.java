package dao;

import config.DatabaseConnection;

import model.Animal;
import model.PokedexEntry;
import model.CollectionProgress;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import model.GroupProgress;

import model.AnimalDiscoveryDetails;
import model.DiscoveryEntry;
import model.Breed;
import model.Variant;

import java.time.LocalDateTime;

public class PokedexDAO {

    private final AnimalDAO animalDAO = new AnimalDAO();

    public List<PokedexEntry> findAllEntries(int trainerId)
            throws SQLException {

        List<PokedexEntry> entries = new ArrayList<>();

        String sql = """
            SELECT
                a.*,
                EXISTS (
                    SELECT 1
                    FROM observations o
                    WHERE o.animal_id = a.id
                    AND o.trainer_id = ?
                    AND o.status = 'approved'
                ) AS discovered
            FROM animals a
            ORDER BY a.name
            """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, trainerId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Animal animal = animalDAO.mapAnimal(result);

                    boolean discovered =
                            result.getBoolean("discovered");

                    PokedexEntry entry = new PokedexEntry(
                            animal,
                            discovered
                    );

                    entries.add(entry);
                }
            }
        }

        return entries;
    }

    public CollectionProgress getCollectionProgress(int trainerId)
            throws SQLException {

        String sql = """
            SELECT
                COUNT(DISTINCT animal_id) AS discovered_animals,
                COUNT(DISTINCT breed_id) AS discovered_breeds,
                COUNT(DISTINCT variant_id) AS discovered_variants,

                (SELECT COUNT(*) FROM animals) AS total_animals,
                (SELECT COUNT(*) FROM breeds) AS total_breeds,
                (SELECT COUNT(*) FROM variants) AS total_variants

            FROM observations
            WHERE trainer_id = ?
            AND status = 'approved'
            """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, trainerId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return new CollectionProgress(
                            result.getInt("discovered_animals"),
                            result.getInt("total_animals"),

                            result.getInt("discovered_breeds"),
                            result.getInt("total_breeds"),

                            result.getInt("discovered_variants"),
                            result.getInt("total_variants")
                    );
                }
            }
        }

        throw new SQLException(
                "Não foi possível recuperar o progresso da coleção."
        );
    }

    public List<GroupProgress> getGroupProgress(int trainerId)
            throws SQLException {

        List<GroupProgress> groups = new ArrayList<>();

        String sql = """
            SELECT
                g.id AS group_id,
                g.name AS group_name,

                COUNT(DISTINCT a.id) AS total_animals,

                COUNT(DISTINCT o.animal_id) AS discovered_animals

            FROM animal_groups g

            LEFT JOIN animals a
                ON a.group_id = g.id

            LEFT JOIN observations o
                ON o.animal_id = a.id
                AND o.trainer_id = ?
                AND o.status = 'approved'

            GROUP BY g.id, g.name

            ORDER BY g.name
            """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, trainerId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    GroupProgress group = new GroupProgress(
                            result.getInt("group_id"),
                            result.getString("group_name"),
                            result.getInt("discovered_animals"),
                            result.getInt("total_animals")
                    );

                    groups.add(group);
                }
            }
        }

        return groups;
    }

    public AnimalDiscoveryDetails getAnimalDetails(
            int trainerId,
            int animalId) throws SQLException {

        String sql = """
            SELECT
                COUNT(*) AS total_observations,
                MIN(created_at) AS first_discovery,
                MAX(created_at) AS last_discovery,
                COALESCE(SUM(xp_earned), 0) AS total_xp
            FROM observations
            WHERE trainer_id = ?
            AND animal_id = ?
            AND status = 'approved'
            """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, trainerId);
            statement.setInt(2, animalId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return new AnimalDiscoveryDetails(
                            result.getInt("total_observations"),
                            result.getInt("total_xp"),

                            result.getObject(
                                    "first_discovery",
                                    LocalDateTime.class
                            ),

                            result.getObject(
                                    "last_discovery",
                                    LocalDateTime.class
                            )
                    );
                }
            }
        }

        throw new SQLException(
                "Não foi possível recuperar os detalhes."
        );
    }

    public List<DiscoveryEntry<Breed>> getBreedEntries(
            int trainerId,
            int animalId) throws SQLException {

        List<DiscoveryEntry<Breed>> entries =
                new ArrayList<>();

        String sql = """
            SELECT
                b.*,
                EXISTS (
                    SELECT 1
                    FROM observations o
                    WHERE o.breed_id = b.id
                    AND o.trainer_id = ?
                    AND o.status = 'approved'
                ) AS discovered
            FROM breeds b
            WHERE b.animal_id = ?
            ORDER BY b.name
            """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, trainerId);
            statement.setInt(2, animalId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Breed breed = new Breed(
                            result.getInt("id"),
                            result.getInt("animal_id"),
                            result.getString("name")
                    );

                    entries.add(
                            new DiscoveryEntry<>(
                                    breed,
                                    result.getBoolean("discovered")
                            )
                    );
                }
            }
        }

        return entries;
    }

    public List<DiscoveryEntry<Variant>> getVariantEntries(
            int trainerId,
            int animalId) throws SQLException {

        List<DiscoveryEntry<Variant>> entries =
                new ArrayList<>();

        String sql = """
            SELECT
                v.*,
                EXISTS (
                    SELECT 1
                    FROM observations o
                    WHERE o.variant_id = v.id
                    AND o.trainer_id = ?
                    AND o.status = 'approved'
                ) AS discovered
            FROM variants v
            WHERE v.animal_id = ?
            ORDER BY v.name
            """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, trainerId);
            statement.setInt(2, animalId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Variant variant = new Variant(
                            result.getInt("id"),
                            result.getInt("animal_id"),
                            result.getObject("breed_id", Integer.class),
                            result.getString("name"),
                            result.getString("image_url")
                    );

                    entries.add(
                            new DiscoveryEntry<>(
                                    variant,
                                    result.getBoolean("discovered")
                            )
                    );
                }
            }
        }

        return entries;
    }
}