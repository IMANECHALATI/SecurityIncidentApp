package com.securityapp.controller;

import com.securityapp.dao.DetectionRuleDAO;
import com.securityapp.dao.UserDAO;
import com.securityapp.model.Gravite;
import com.securityapp.model.Incident;
import com.securityapp.model.Role;
import com.securityapp.model.Statut;
import com.securityapp.model.User;
import com.securityapp.service.IncidentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * Pages des incidents, ouvertes aux deux rôles. Seule la suppression est réservée à l'ADMIN.
 *   GET  /incidents              liste, avec recherche et filtres
 *   GET  /incidents/detail?id=1  détail
 *   GET  /incidents/new          formulaire vide
 *   GET  /incidents/edit?id=1    formulaire rempli
 *   POST /incidents/save         création ou modification
 *   POST /incidents/status       changement de statut
 *   POST /incidents/delete       suppression (ADMIN)
 */
@WebServlet({"/incidents", "/incidents/*"})
public class IncidentServlet extends HttpServlet {

    private final IncidentService incidentService = new IncidentService();
    private final DetectionRuleDAO ruleDAO = new DetectionRuleDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (chemin(request)) {
            case "/" -> afficherListe(request, response);
            case "/new" -> afficherFormulaire(request, response, new Incident());
            case "/detail", "/edit" -> {
                Incident incident = trouver(request);
                if (incident == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                } else if (chemin(request).equals("/edit")) {
                    afficherFormulaire(request, response, incident);
                } else {
                    afficherDetail(request, response, incident);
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
            case "/status" -> changerStatut(request, response);
            case "/delete" -> supprimer(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ---------- Actions ----------

    private void enregistrer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean creation = texte(request, "id").isEmpty();
        Incident incident = creation ? new Incident() : trouver(request);
        if (incident == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String description = texte(request, "description");
        String ip = texte(request, "ipAddress");
        incident.setTitle(texte(request, "title"));
        incident.setDescription(description.isEmpty() ? null : description);
        incident.setIpAddress(ip.isEmpty() ? null : ip);
        try {
            incident.setSeverity(lireEnum(Gravite.class, texte(request, "severity")));
            Long analysteId = lireId(texte(request, "assignedUserId"));
            Long ancienId = incident.getAssignedUser() == null ? null : incident.getAssignedUser().getId();

            if (creation) {
                incidentService.creer(incident);
            } else {
                incidentService.modifier(incident);
            }
            // Seulement si l'affectation change : affecter() peut aussi passer l'incident EN_COURS
            if (!Objects.equals(analysteId, ancienId)) {
                incidentService.affecter(incident.getId(), analysteId);
            }
            response.sendRedirect(request.getContextPath() + "/incidents/detail?id=" + incident.getId());
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            afficherFormulaire(request, response, incident);
        }
    }

    private void changerStatut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Incident incident = trouver(request);
        if (incident == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            incidentService.changerStatut(incident.getId(), lireEnum(Statut.class, texte(request, "status")));
            response.sendRedirect(request.getContextPath() + "/incidents/detail?id=" + incident.getId());
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            afficherDetail(request, response, incident);
        }
    }

    /** Le contrôle du rôle est fait ici, côté serveur : cacher le bouton dans la page ne suffit pas. */
    private void supprimer(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (!user.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Incident incident = trouver(request);
        if (incident == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        incidentService.supprimer(incident.getId());
        response.sendRedirect(request.getContextPath() + "/incidents");
    }

    // ---------- Affichage ----------

    private void afficherListe(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("gravites", Gravite.values());
        request.setAttribute("statuts", Statut.values());
        try {
            Gravite gravite = lireEnum(Gravite.class, texte(request, "gravite"));
            Statut statut = lireEnum(Statut.class, texte(request, "statut"));
            request.setAttribute("incidents", incidentService.rechercher(texte(request, "motCle"), gravite, statut));
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("incidents", List.of());
        }
        request.getRequestDispatcher("/views/incidents/list.jsp").forward(request, response);
    }

    private void afficherDetail(HttpServletRequest request, HttpServletResponse response, Incident incident)
            throws ServletException, IOException {
        request.setAttribute("incident", incident);
        request.setAttribute("statuts", Statut.values());
        if (incident.getRuleId() != null) {
            request.setAttribute("rule", ruleDAO.findById(incident.getRuleId()));
        }
        request.getRequestDispatcher("/views/incidents/detail.jsp").forward(request, response);
    }

    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response, Incident incident)
            throws ServletException, IOException {
        request.setAttribute("incident", incident);
        request.setAttribute("gravites", Gravite.values());
        request.setAttribute("analystes", analystesPour(incident));
        request.getRequestDispatcher("/views/incidents/form.jsp").forward(request, response);
    }

    /** Analystes actifs, plus la personne déjà affectée (même désactivée), pour ne pas la perdre. */
    private List<User> analystesPour(Incident incident) {
        Long affecteId = incident.getAssignedUser() == null ? null : incident.getAssignedUser().getId();
        return userDAO.findAll().stream()
                .filter(u -> (u.isActif() && u.getRole() == Role.ANALYSTE) || u.getId().equals(affecteId))
                .toList();
    }

    // ---------- Lecture des paramètres ----------

    /** Incident du paramètre "id", ou null si l'identifiant est invalide ou inconnu. */
    private Incident trouver(HttpServletRequest request) {
        try {
            return incidentService.trouver(Long.valueOf(texte(request, "id")));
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

    /** null si le texte est vide ; message en français si la valeur n'existe pas. */
    private static <E extends Enum<E>> E lireEnum(Class<E> type, String texte) {
        if (texte.isEmpty()) return null;
        try {
            return Enum.valueOf(type, texte);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Valeur inconnue pour la gravité ou le statut.");
        }
    }

    private static Long lireId(String texte) {
        if (texte.isEmpty()) return null;
        try {
            return Long.valueOf(texte);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Analyste invalide.");
        }
    }
}
