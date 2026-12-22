package com.securityapp.service;

import com.securityapp.dao.DetectionRuleDAO;
import com.securityapp.dao.LogDAO;
import com.securityapp.model.Alerte;
import com.securityapp.model.DetectionRule;

import java.time.LocalDateTime;

/**
 * Compare les échecs de connexion d'une adresse IP aux règles actives.
 * Quand un seuil est atteint, envoie une Alerte à IncidentService (Hiba),
 * qui crée l'incident sauf s'il en existe déjà un actif pour la même IP et la même règle.
 */
public class DetectionService {

    private final DetectionRuleDAO ruleDAO = new DetectionRuleDAO();
    private final LogDAO logDAO = new LogDAO();
    private final IncidentService incidentService = new IncidentService();

    /** A appeler après l'enregistrement de l'échec, pour qu'il soit compté. */
    public void analyser(String ip) {
        LocalDateTime maintenant = LocalDateTime.now();
        for (DetectionRule rule : ruleDAO.findActives()) {
            long echecs = logDAO.countEchecs(ip, maintenant.minusMinutes(rule.getTimeWindowMinutes()));
            if (echecs >= rule.getThreshold()) {
                String description = echecs + " echecs de connexion en moins de " + rule.getTimeWindowMinutes()
                        + " minutes depuis " + ip + " (seuil : " + rule.getThreshold() + ").";
                incidentService.creerDepuisAlerte(new Alerte(
                        rule.getName(), rule.getSeverity(), maintenant, ip, description, rule.getId()));
            }
        }
    }
}
