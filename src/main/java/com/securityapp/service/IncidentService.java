package com.securityapp.service;

import com.securityapp.dao.IncidentDAO;
import com.securityapp.dao.UserDAO;
import com.securityapp.model.Alerte;
import com.securityapp.model.Gravite;
import com.securityapp.model.Incident;
import com.securityapp.model.Statut;
import com.securityapp.model.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Règles de gestion des incidents.
 * - Imane appelle creerDepuisAlerte(alerte) depuis DetectionService.
 * - Youssef appelle les méthodes compter...() depuis DashboardService.
 * Les erreurs de saisie lèvent une IllegalArgumentException avec un message en français,
 * à afficher tel quel dans la page.
 */
public class IncidentService {

    private final IncidentDAO incidentDAO = new IncidentDAO();
    private final UserDAO userDAO = new UserDAO();

    // ---------- Création automatique (contrat avec Imane) ----------

    /**
     * Crée un ticket à partir d'une alerte de détection.
     * Renvoie null, sans rien créer, si un incident OUVERT ou EN_COURS existe déjà
     * pour la même adresse IP et la même règle (règle anti-doublon).
     */
    public Incident creerDepuisAlerte(Alerte alerte) {
        if (alerte == null || alerte.getAdresseIP() == null || alerte.getGravite() == null) {
            throw new IllegalArgumentException("Alerte incomplète : adresse IP et gravité obligatoires.");
        }
        if (incidentDAO.existeOuvert(alerte.getAdresseIP(), alerte.getRuleId())) {
            return null;
        }
        Incident incident = new Incident();
        String type = (alerte.getTypeIncident() == null || alerte.getTypeIncident().isBlank())
                ? "Comportement suspect" : alerte.getTypeIncident();
        incident.setTitle(tronquer(type + " depuis " + alerte.getAdresseIP(), 150));
        incident.setDescription(alerte.getDescription());
        incident.setSeverity(alerte.getGravite());
        incident.setStatus(Statut.OUVERT);
        incident.setIpAddress(alerte.getAdresseIP());
        incident.setCreatedAt(alerte.getDateHeure() != null ? alerte.getDateHeure() : LocalDateTime.now());
        incident.setRuleId(alerte.getRuleId());
        return incidentDAO.save(incident);
    }

    // ---------- CRUD (pages de l'étape 5) ----------

    public Incident trouver(Long id) {
        return incidentDAO.findById(id);
    }

    public List<Incident> listerTous() {
        return incidentDAO.findAll();
    }

    public List<Incident> rechercher(String motCle, Gravite gravite, Statut statut) {
        return incidentDAO.findByFiltres(motCle, gravite, statut);
    }

    /** Création manuelle par un ADMIN (ex. phishing signalé). */
    public Incident creer(Incident incident) {
        valider(incident);
        incident.setId(null);
        if (incident.getStatus() == null) incident.setStatus(Statut.OUVERT);
        return incidentDAO.save(incident);
    }

    public Incident modifier(Incident incident) {
        if (incident.getId() == null || incidentDAO.findById(incident.getId()) == null) {
            throw new IllegalArgumentException("Incident introuvable.");
        }
        valider(incident);
        return incidentDAO.update(incident);
    }

    public void supprimer(Long id) {
        if (incidentDAO.findById(id) == null) {
            throw new IllegalArgumentException("Incident introuvable.");
        }
        incidentDAO.delete(id);
    }

    // ---------- Suivi ----------

    /** Un incident FERME est archivé : son statut ne peut plus changer. */
    public Incident changerStatut(Long id, Statut nouveau) {
        Incident incident = incidentDAO.findById(id);
        if (incident == null) throw new IllegalArgumentException("Incident introuvable.");
        if (nouveau == null) throw new IllegalArgumentException("Statut obligatoire.");
        if (incident.getStatus() == Statut.FERME && nouveau != Statut.FERME) {
            throw new IllegalArgumentException("Un incident fermé ne peut plus changer de statut.");
        }
        incident.setStatus(nouveau);
        return incidentDAO.update(incident);
    }

    /**
     * Affecte un analyste (userId null = retirer l'affectation).
     * Un incident OUVERT qui reçoit un analyste passe EN_COURS.
     */
    public Incident affecter(Long incidentId, Long userId) {
        Incident incident = incidentDAO.findById(incidentId);
        if (incident == null) throw new IllegalArgumentException("Incident introuvable.");
        User analyste = null;
        if (userId != null) {
            analyste = userDAO.findById(userId);
            if (analyste == null || !analyste.isActif()) {
                throw new IllegalArgumentException("Utilisateur introuvable ou désactivé.");
            }
        }
        incident.setAssignedUser(analyste);
        if (analyste != null && incident.getStatus() == Statut.OUVERT) {
            incident.setStatus(Statut.EN_COURS);
        }
        return incidentDAO.update(incident);
    }

    // ---------- Comptages (contrat avec Youssef) ----------

    public long compterTotal() {
        return incidentDAO.countAll();
    }

    public Map<Statut, Long> compterParStatut() {
        return incidentDAO.countParStatut();
    }

    public Map<Gravite, Long> compterParGravite() {
        return incidentDAO.countParGravite();
    }

    public long compterCritiques() {
        return incidentDAO.countParGravite().get(Gravite.CRITIQUE);
    }

    // ---------- Outils ----------

    private void valider(Incident incident) {
        if (incident == null) throw new IllegalArgumentException("Incident manquant.");
        if (incident.getTitle() == null || incident.getTitle().isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire.");
        }
        if (incident.getTitle().length() > 150) {
            throw new IllegalArgumentException("Le titre ne doit pas dépasser 150 caractères.");
        }
        if (incident.getSeverity() == null) {
            throw new IllegalArgumentException("La gravité est obligatoire.");
        }
        String ip = incident.getIpAddress();
        if (ip != null && !ip.isBlank() && !ip.matches("[0-9a-fA-F:.]{2,45}")) {
            throw new IllegalArgumentException("Adresse IP invalide.");
        }
    }

    private static String tronquer(String texte, int max) {
        return texte.length() <= max ? texte : texte.substring(0, max);
    }
}
