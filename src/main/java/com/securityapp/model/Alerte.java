package com.securityapp.model;

import java.time.LocalDateTime;

/**
 * Alerte produite par DetectionService (Imane) et transmise à
 * IncidentService.creerDepuisAlerte(alerte) (Hiba).
 * Classe simple, non persistée en base.
 */
public class Alerte {

    private String typeIncident;     // nature du comportement suspect, ex. "Force brute"
    private Gravite gravite;         // gravité choisie par la règle
    private LocalDateTime dateHeure; // date et heure de la détection
    private String adresseIP;        // IP observée
    private String description;      // nombre de tentatives et période observée
    private Long ruleId;             // règle qui a déclenché l'alerte (peut être null)

    public Alerte() { }

    public Alerte(String typeIncident, Gravite gravite, LocalDateTime dateHeure,
                  String adresseIP, String description, Long ruleId) {
        this.typeIncident = typeIncident;
        this.gravite = gravite;
        this.dateHeure = dateHeure;
        this.adresseIP = adresseIP;
        this.description = description;
        this.ruleId = ruleId;
    }

    public String getTypeIncident() { return typeIncident; }
    public void setTypeIncident(String typeIncident) { this.typeIncident = typeIncident; }

    public Gravite getGravite() { return gravite; }
    public void setGravite(Gravite gravite) { this.gravite = gravite; }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }

    public String getAdresseIP() { return adresseIP; }
    public void setAdresseIP(String adresseIP) { this.adresseIP = adresseIP; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getRuleId() { return ruleId; }
    public void setRuleId(Long ruleId) { this.ruleId = ruleId; }

    @Override
    public String toString() {
        return "Alerte{" + typeIncident + ", " + gravite + ", " + adresseIP + ", " + dateHeure + ", regle=" + ruleId + "}";
    }
}
