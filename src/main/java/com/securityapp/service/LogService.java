package com.securityapp.service;

import com.securityapp.dao.LogDAO;
import com.securityapp.dao.UserDAO;
import com.securityapp.model.EventType;
import com.securityapp.model.Log;
import com.securityapp.model.User;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Enregistrement et recherche des événements de connexion.
 */
public class LogService {

    private static final int USERNAME_MAX = 50; // taille de la colonne logs.username

    private final LogDAO logDAO = new LogDAO();
    private final UserDAO userDAO = new UserDAO();

    /** Appelé par LoginServlet à chaque tentative de connexion, réussie ou non. */
    public void enregistrerTentative(String username, String ip, boolean succes) {
        String nom = (username == null) ? "" : username.trim();
        User user = nom.isEmpty() ? null : userDAO.findByUsername(nom);

        String description;
        if (succes) {
            description = "Connexion reussie";
        } else if (user == null) {
            description = "Utilisateur inconnu";
        } else if (!user.isActif()) {
            description = "Compte desactive";
        } else {
            description = "Mot de passe incorrect";
        }

        // Un nom trop long ferait échouer l'INSERT : on le coupe
        if (nom.length() > USERNAME_MAX) nom = nom.substring(0, USERNAME_MAX);

        logDAO.save(new Log(
                succes ? EventType.LOGIN_SUCCESS : EventType.LOGIN_FAILURE,
                nom.isEmpty() ? null : nom,
                ip,
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), // DATETIME n'a pas de fraction de seconde
                description,
                user));
    }

    public List<Log> rechercher(EventType type, String ip, LocalDateTime debut, LocalDateTime fin) {
        return logDAO.findByFiltres(type, ip, debut, fin);
    }
}
