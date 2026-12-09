package service;

import dao.TrainerDAO;
import model.Trainer;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.nio.charset.StandardCharsets;

public class AuthService {

    private final TrainerDAO trainerDAO = new TrainerDAO();

    public void register(String username, String email,
                         String password, String confirmPassword)
            throws SQLException {

        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Preencha todos os campos."
            );
        }

        if (!email.contains("@")) {
            throw new IllegalArgumentException(
                    "E-mail inválido."
            );
        }

        if (password.length() < 8) {
            throw new IllegalArgumentException(
                    "A senha deve possuir pelo menos 8 caracteres."
            );
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "A senha excede o limite de 72 bytes do BCrypt."
            );
        }

        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException(
                    "As senhas não coincidem."
            );
        }

        String passwordHash = BCrypt.hashpw(
                password,
                BCrypt.gensalt(12)
        );

        Trainer trainer = new Trainer(
                username,
                email,
                passwordHash
        );

        trainerDAO.insert(trainer);
    }

    public Trainer login(String email, String password)
            throws SQLException {

        if (email.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Preencha todos os campos."
            );
        }

        Trainer trainer = trainerDAO.findByEmail(email);

        if (trainer == null) {
            throw new IllegalArgumentException(
                    "E-mail ou senha incorretos."
            );
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72
                || !BCrypt.checkpw(password, trainer.getPasswordHash())) {

            throw new IllegalArgumentException(
                    "E-mail ou senha incorretos."
            );
        }

        return trainer;
    }
}