package com.securityapp.controller;

import com.securityapp.dao.UserDAO;
import com.securityapp.model.Role;
import com.securityapp.model.User;
import com.securityapp.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * CRUD des comptes. AuthorizationFilter réserve /users et /users/* à l'ADMIN.
 *   GET  /users            liste
 *   GET  /users/new        formulaire vide
 *   GET  /users/edit?id=1  formulaire rempli
 *   POST /users/save       création ou modification
 *   POST /users/delete     suppression
 */
@WebServlet({"/users", "/users/*"})
public class UserServlet extends HttpServlet {

    private static final int MOT_DE_PASSE_MIN = 8;

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (chemin(request)) {
            case "/" -> afficherListe(request, response);
            case "/new" -> afficherFormulaire(request, response, new User());
            case "/edit" -> {
                User compte = trouver(request);
                if (compte == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                } else {
                    afficherFormulaire(request, response, compte);
                }
            }
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        switch (chemin(request)) {
            case "/save" -> enregistrer(request, response);
            case "/delete" -> supprimer(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void enregistrer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean creation = texte(request, "id").isEmpty();
        User compte = creation ? new User() : trouver(request);
        if (compte == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String erreur = remplir(compte, request, creation);
        if (erreur != null) {
            request.setAttribute("error", erreur);
            afficherFormulaire(request, response, compte);
            return;
        }
        if (creation) {
            userDAO.save(compte);
        } else {
            userDAO.update(compte);
            if (estMonCompte(request, compte)) {
                // Le menu affiche le nom gardé en session : on le met à jour
                request.getSession().setAttribute("user", compte);
            }
        }
        response.sendRedirect(request.getContextPath() + "/users");
    }

    private void supprimer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User compte = trouver(request);
        if (compte == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        } else if (estMonCompte(request, compte)) {
            request.setAttribute("error", "Vous ne pouvez pas supprimer votre propre compte.");
            afficherListe(request, response);
        } else {
            // Ses logs et ses incidents sont gardés : MySQL met leur identifiant d'utilisateur à NULL
            userDAO.delete(compte.getId());
            response.sendRedirect(request.getContextPath() + "/users");
        }
    }

    /** Copie le formulaire dans le compte. Renvoie un message d'erreur, ou null si tout est correct. */
    private String remplir(User compte, HttpServletRequest request, boolean creation) {
        String username = texte(request, "username");
        String email = texte(request, "email");
        String motDePasse = request.getParameter("password"); // pas de trim : un espace peut être voulu
        boolean motDePasseVide = motDePasse == null || motDePasse.isEmpty();

        compte.setUsername(username);
        compte.setEmail(email);
        compte.setActif(request.getParameter("actif") != null);
        try {
            compte.setRole(Role.valueOf(texte(request, "role")));
        } catch (IllegalArgumentException e) {
            return "Le rôle est obligatoire.";
        }

        if (username.isEmpty()) return "Le nom d'utilisateur est obligatoire.";
        if (username.length() > 50) return "Le nom d'utilisateur ne doit pas dépasser 50 caractères.";
        if (!email.matches("[^@\\s]+@[^@\\s]+")) return "L'adresse email est invalide.";
        if (email.length() > 100) return "L'email ne doit pas dépasser 100 caractères.";
        if (creation && motDePasseVide) return "Le mot de passe est obligatoire.";
        if (!motDePasseVide && motDePasse.length() < MOT_DE_PASSE_MIN) {
            return "Le mot de passe doit contenir au moins " + MOT_DE_PASSE_MIN + " caractères.";
        }

        User memeNom = userDAO.findByUsername(username);
        if (memeNom != null && !memeNom.getId().equals(compte.getId())) {
            return "Ce nom d'utilisateur est déjà pris.";
        }
        User memeEmail = userDAO.findByEmail(email);
        if (memeEmail != null && !memeEmail.getId().equals(compte.getId())) {
            return "Cet email est déjà utilisé.";
        }
        // Ainsi il reste toujours au moins un administrateur actif
        if (estMonCompte(request, compte) && (!compte.isActif() || !compte.isAdmin())) {
            return "Vous ne pouvez pas désactiver votre propre compte ni changer votre rôle.";
        }

        // En modification, un mot de passe vide garde l'ancien
        if (!motDePasseVide) compte.setPasswordHash(PasswordUtil.hash(motDePasse));
        return null;
    }

    private void afficherListe(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("users", userDAO.findAll());
        request.getRequestDispatcher("/views/users/list.jsp").forward(request, response);
    }

    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response, User compte)
            throws ServletException, IOException {
        request.setAttribute("compte", compte);
        request.setAttribute("roles", Role.values());
        request.getRequestDispatcher("/views/users/form.jsp").forward(request, response);
    }

    /** Vrai si ce compte est celui de l'administrateur connecté. */
    private static boolean estMonCompte(HttpServletRequest request, User compte) {
        User connecte = (User) request.getSession().getAttribute("user");
        return connecte.getId().equals(compte.getId());
    }

    /** Compte du paramètre "id", ou null si l'identifiant est invalide ou inconnu. */
    private User trouver(HttpServletRequest request) {
        try {
            return userDAO.findById(Long.valueOf(texte(request, "id")));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String chemin(HttpServletRequest request) {
        return request.getPathInfo() == null ? "/" : request.getPathInfo();
    }

    private static String texte(HttpServletRequest request, String nom) {
        String valeur = request.getParameter(nom);
        return valeur == null ? "" : valeur.trim();
    }
}
