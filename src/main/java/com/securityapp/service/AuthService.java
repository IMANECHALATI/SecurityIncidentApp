package com.securityapp.service;

import com.securityapp.dao.UserDAO;
import com.securityapp.model.User;
import com.securityapp.util.PasswordUtil;

/**
 * Règles de connexion. Aucune requête SQL ici : on passe par UserDAO.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Renvoie l'utilisateur si le compte existe, est actif et que le mot de passe est correct.
     * Sinon renvoie null, sans dire pourquoi (pour ne pas aider un attaquant).
     */
    public User login(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isEmpty()) {
            return null;
        }
        User user = userDAO.findByUsername(username.trim());
        if (user == null || !user.isActif()) {
            return null;
        }
        return PasswordUtil.verify(password, user.getPasswordHash()) ? user : null;
    }
}
