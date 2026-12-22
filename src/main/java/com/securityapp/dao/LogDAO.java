package com.securityapp.dao;

import com.securityapp.model.EventType;
import com.securityapp.model.Log;
import com.securityapp.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Accès à la table logs. Chaque méthode ouvre et ferme son propre EntityManager.
 */
public class LogDAO {

    /** Nombre maximum de lignes affichées dans la page des logs. */
    private static final int MAX_RESULTATS = 500;

    public Log save(Log log) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(log);
            em.getTransaction().commit();
            return log;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Recherche avec filtres facultatifs (null ou vide = pas de filtre), du plus récent au plus ancien.
     * "debut" est inclus, "fin" est exclue.
     */
    public List<Log> findByFiltres(EventType type, String ip, LocalDateTime debut, LocalDateTime fin) {
        boolean avecIp = ip != null && !ip.isBlank();
        StringBuilder jpql = new StringBuilder("SELECT l FROM Log l WHERE 1 = 1");
        if (type != null) jpql.append(" AND l.eventType = :type");
        if (avecIp) jpql.append(" AND l.ipAddress LIKE :ip");
        if (debut != null) jpql.append(" AND l.eventDate >= :debut");
        if (fin != null) jpql.append(" AND l.eventDate < :fin");
        jpql.append(" ORDER BY l.eventDate DESC, l.id DESC");

        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Log> query = em.createQuery(jpql.toString(), Log.class);
            if (type != null) query.setParameter("type", type);
            if (avecIp) query.setParameter("ip", "%" + ip.trim() + "%");
            if (debut != null) query.setParameter("debut", debut);
            if (fin != null) query.setParameter("fin", fin);
            return query.setMaxResults(MAX_RESULTATS).getResultList();
        } finally {
            em.close();
        }
    }

    /** Nombre d'échecs de connexion d'une adresse IP depuis la date donnée. */
    public long countEchecs(String ip, LocalDateTime depuis) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(l) FROM Log l WHERE l.ipAddress = :ip"
                            + " AND l.eventType = :type AND l.eventDate >= :depuis", Long.class)
                     .setParameter("ip", ip)
                     .setParameter("type", EventType.LOGIN_FAILURE)
                     .setParameter("depuis", depuis)
                     .getSingleResult();
        } finally {
            em.close();
        }
    }
}
