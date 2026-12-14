package service;

import dao.TrainerDAO;
import model.Trainer;

import java.sql.SQLException;

public class TrainerService {

    private final TrainerDAO trainerDAO = new TrainerDAO();

    public void updateProfile(Trainer trainer, String username,
                              String bio) throws SQLException {

        username = username.strip();
        bio = bio.strip();

        if (username.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome de usuário não pode estar vazio."
            );
        }

        if (username.length() > 50) {
            throw new IllegalArgumentException(
                    "O nome de usuário deve ter até 50 caracteres."
            );
        }

        if (bio.length() > 500) {
            throw new IllegalArgumentException(
                    "A biografia deve ter até 500 caracteres."
            );
        }

        boolean updated = trainerDAO.updateProfile(
                trainer.getId(),
                username,
                bio
        );

        if (!updated) {
            throw new IllegalStateException(
                    "Não foi possível atualizar o perfil."
            );
        }

        trainer.setUsername(username);
        trainer.setBio(bio);
    }
}