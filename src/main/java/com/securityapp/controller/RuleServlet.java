package com.securityapp.controller;

import com.securityapp.dao.DetectionRuleDAO;
import com.securityapp.model.DetectionRule;
import com.securityapp.model.Gravite;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * CRUD des règles de détection. AuthorizationFilter réserve /rules et /rules/* à l'ADMIN.
 *   GET  /rules            liste
 *   GET  /rules/new        formulaire vide
 *   GET  /rules/edit?id=1  formulaire rempli
 *   POST /rules/save       création ou modification
 *   POST /rules/toggle     active ou désactive
 *   POST /rules/delete     suppression
 */
@WebServlet({"/rules", "/rules/*"})
public class RuleServlet extends HttpServlet {

    private final DetectionRuleDAO ruleDAO = new DetectionRuleDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (chemin(request)) {
            case "/" -> {
                request.setAttribute("rules", ruleDAO.findAll());
                request.getRequestDispatcher("/views/rules/list.jsp").forward(request, response);
            }
            case "/new" -> afficherFormulaire(request, response, new DetectionRule());
            case "/edit" -> {
                DetectionRule rule = trouver(request);
                if (rule == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                } else {
                    afficherFormulaire(request, response, rule);
                }
            }
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String chemin = chemin(request);
        if (chemin.equals("/save")) {
            enregistrer(request, response);
            return;
        }
        if (!chemin.equals("/toggle") && !chemin.equals("/delete")) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        DetectionRule rule = trouver(request);
        if (rule == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (chemin.equals("/toggle")) {
            rule.setActive(!rule.isActive());
            ruleDAO.update(rule);
        } else {
            ruleDAO.delete(rule.getId());
        }
        response.sendRedirect(request.getContextPath() + "/rules");
    }

    private void enregistrer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idTexte = request.getParameter("id");
        boolean creation = idTexte == null || idTexte.isBlank();
        DetectionRule rule = creation ? new DetectionRule() : trouver(request);
        if (rule == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String erreur = remplir(rule, request);
        if (erreur != null) {
            request.setAttribute("error", erreur);
            afficherFormulaire(request, response, rule);
            return;
        }
        if (creation) {
            ruleDAO.save(rule);
        } else {
            ruleDAO.update(rule);
        }
        response.sendRedirect(request.getContextPath() + "/rules");
    }

    /** Copie le formulaire dans la règle. Renvoie un message d'erreur, ou null si tout est correct. */
    private String remplir(DetectionRule rule, HttpServletRequest request) {
        String name = texte(request, "name");
        String description = texte(request, "description");
        Integer threshold = entierPositif(texte(request, "threshold"));
        Integer window = entierPositif(texte(request, "timeWindowMinutes"));

        rule.setName(name);
        rule.setDescription(description.isEmpty() ? null : description);
        rule.setActive(request.getParameter("active") != null);
        if (threshold != null) rule.setThreshold(threshold);
        if (window != null) rule.setTimeWindowMinutes(window);
        try {
            rule.setSeverity(Gravite.valueOf(texte(request, "severity")));
        } catch (IllegalArgumentException e) {
            return "La gravité est obligatoire.";
        }

        if (name.isEmpty()) return "Le nom est obligatoire.";
        if (name.length() > 100) return "Le nom ne doit pas dépasser 100 caractères.";
        if (description.length() > 255) return "La description ne doit pas dépasser 255 caractères.";
        if (threshold == null) return "Le seuil doit être un nombre entier supérieur à 0.";
        if (window == null) return "La période doit être un nombre entier de minutes supérieur à 0.";

        DetectionRule memeNom = ruleDAO.findByName(name);
        if (memeNom != null && !memeNom.getId().equals(rule.getId())) {
            return "Une règle porte déjà ce nom.";
        }
        return null;
    }

    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response, DetectionRule rule)
            throws ServletException, IOException {
        request.setAttribute("rule", rule);
        request.setAttribute("gravites", Gravite.values());
        request.getRequestDispatcher("/views/rules/form.jsp").forward(request, response);
    }

    /** Règle du paramètre "id", ou null si l'identifiant est invalide ou inconnu. */
    private DetectionRule trouver(HttpServletRequest request) {
        try {
            return ruleDAO.findById(Long.valueOf(texte(request, "id")));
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

    private static Integer entierPositif(String texte) {
        try {
            int n = Integer.parseInt(texte);
            return n > 0 ? n : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
