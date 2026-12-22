package com.securityapp.service;

import com.securityapp.model.Gravite;
import com.securityapp.model.Statut;

import java.util.Map;

/**
 * Indicateurs du tableau de bord. Aucun calcul ici : les comptages viennent d'IncidentService (Hiba).
 */
public class DashboardService {

    private final IncidentService incidentService = new IncidentService();

    public long total() {
        return incidentService.compterTotal();
    }

    public long critiques() {
        return incidentService.compterCritiques();
    }

    public Map<Statut, Long> parStatut() {
        return incidentService.compterParStatut();
    }

    public Map<Gravite, Long> parGravite() {
        return incidentService.compterParGravite();
    }
}
