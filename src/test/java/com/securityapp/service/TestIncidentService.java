package com.securityapp.service;

import com.securityapp.model.Alerte;
import com.securityapp.model.Gravite;
import com.securityapp.model.Incident;
import com.securityapp.util.JPAUtil;

import java.time.LocalDateTime;

/**
 * Test manuel de l'étape 3, à lancer dans IntelliJ (clic droit -> Run 'TestIncidentService.main()').
 * Il faut que la base securityapp existe et que le mot de passe soit dans persistence.xml.
 * Le test supprime l'incident qu'il a créé à la fin.
 */
public class TestIncidentService {

    public static void main(String[] args) {
        IncidentService service = new IncidentService();
        try {
            System.out.println("Avant : " + service.compterTotal() + " incidents, par statut " + service.compterParStatut());

            Alerte alerte = new Alerte("Force brute", Gravite.ELEVEE, LocalDateTime.now(),
                    "198.51.100.9", "Test : 5 echecs en 10 minutes", 1L);

            Incident premier = service.creerDepuisAlerte(alerte);
            Incident second = service.creerDepuisAlerte(alerte);

            System.out.println("1er appel : " + premier);
            System.out.println("2e appel  : " + second + (second == null ? "  -> OK, doublon bloqué" : "  -> ERREUR, doublon créé"));
            System.out.println("Après : " + service.compterTotal() + " incidents, critiques = " + service.compterCritiques());

            if (premier != null) {
                service.supprimer(premier.getId());
                System.out.println("Incident de test supprimé. Total = " + service.compterTotal());
            }
        } finally {
            JPAUtil.close();
        }
    }
}
