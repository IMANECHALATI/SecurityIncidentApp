package com.securityapp.dao;

import com.securityapp.model.Gravite;
import com.securityapp.model.Incident;
import com.securityapp.model.Statut;
import com.securityapp.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Accès à la table incidents. Chaque méthode ouvre et ferme son propre EntityManager.
 */
public class IncidentDAO {

    // ---------- Lecture ----------

    public Incident findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Incident.class, id);
        } finally {
            em.close();
        }
    }

    /** Tous les incidents, du plus récent au plus ancien. */
    public List<Incident> findAll() {
        return findByFiltres(null, null, null);
    }

    /**
     * Recherche avec filtres facultatifs (null ou vide = pas de filtre).
     * Le mot-clé est cherché dans le titre, la description et l'adresse IP.
     */
    public List<Incident> findByFiltres(String motCle, Gravite gravite, Statut statut) {
        StringBuilder jpql = new StringBuilder("SELECT i FROM Incident i WHERE 1 = 1");
        boolean avecMotCle = motCle != null && !motCle.isBlank();
        if (avecMotCle) {
            jpql.append(" AND (LOWER(i.title) LIKE :mc OR LOWER(i.description) LIKE :mc OR i.ipAddress LIKE :mc)");
        }
        if (gravite != null) jpql.append(" AND i.severity = :gravite");
        if (statut != null) jpql.append(" AND i.status = :statut");
        jpql.append(" ORDER BY i.createdAt DESC");

        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Incident> query = em.createQuery(jpql.toString(), Incident.class);
            if (avecMotCle) query.setParameter("mc", "%" + motCle.trim().toLowerCase() + "%");
            if (gravite != null) query.setParameter("gravite", gravite);
            if (statut != null) query.setParameter("statut", statut);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Règle anti-doublon : existe-t-il déjà un incident OUVERT ou EN_COURS
     * pour cette adresse IP et cette règle ?
     */
    public boolean existeOuvert(String ip, Long ruleId) {
        String jpql = "SELECT COUNT(i) FROM Incident i WHERE i.ipAddress = :ip"
                + (ruleId == null ? " AND i.ruleId IS NULL" : " AND i.ruleId = :ruleId")
                + " AND i.status IN (:actifs)";
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery(jpql, Long.class)
                    .setParameter("ip", ip)
                    .setParameter("actifs", List.of(Statut.OUVERT, Statut.EN_COURS));
            if (ruleId != null) query.setParameter("ruleId", ruleId);
            return query.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

    // ---------- Comptages (pour le tableau de bord de Youssef) ----------

    public long countAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(i) FROM Incident i", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }

    /** Nombre d'incidents par statut ; chaque statut est présent, même à 0. */
    public Map<Statut, Long> countParStatut() {
        Map<Statut, Long> resultat = new EnumMap<>(Statut.class);
        for (Statut s : Statut.values()) resultat.put(s, 0L);
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> lignes = em.createQuery(
                    "SELECT i.status, COUNT(i) FROM Incident i GROUP BY i.status", Object[].class).getResultList();
            for (Object[] ligne : lignes) resultat.put((Statut) ligne[0], (Long) ligne[1]);
            return resultat;
        } finally {
            em.close();
        }
    }

    /** Nombre d'incidents par gravité ; chaque gravité est présente, même à 0. */
    public Map<Gravite, Long> countParGravite() {
        Map<Gravite, Long> resultat = new EnumMap<>(Gravite.class);
        for (Gravite g : Gravite.values()) resultat.put(g, 0L);
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> lignes = em.createQuery(
                    "SELECT i.severity, COUNT(i) FROM Incident i GROUP BY i.severity", Object[].class).getResultList();
            for (Object[] ligne : lignes) resultat.put((Gravite) ligne[0], (Long) ligne[1]);
            return resultat;
        } finally {
            em.close();
        }
    }

    // ---------- Écriture ----------

    public Incident save(Incident incident) {
        inTransaction(em -> em.persist(incident));
        return incident;
    }

    public Incident update(Incident incident) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Incident merged = em.merge(incident);
            em.getTransaction().commit();
            return merged;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        inTransaction(em -> {
            Incident incident = em.find(Incident.class, id);
            if (incident != null) em.remove(incident);
        });
    }

    /** Exécute une écriture dans une transaction, annulée en cas d'erreur. */
    private void inTransaction(Consumer<EntityManager> action) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            action.accept(em);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
