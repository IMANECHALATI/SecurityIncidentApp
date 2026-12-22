package com.securityapp.dao;

import com.securityapp.model.DetectionRule;
import com.securityapp.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.function.Consumer;

/**
 * Accès à la table detection_rules. Chaque méthode ouvre et ferme son propre EntityManager.
 */
public class DetectionRuleDAO {

    public DetectionRule findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(DetectionRule.class, id);
        } finally {
            em.close();
        }
    }

    /** Renvoie la règle, ou null si aucune ne porte ce nom. */
    public DetectionRule findByName(String name) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT r FROM DetectionRule r WHERE r.name = :name", DetectionRule.class)
                     .setParameter("name", name)
                     .getResultStream()
                     .findFirst()
                     .orElse(null);
        } finally {
            em.close();
        }
    }

    public List<DetectionRule> findAll() {
        return lister("SELECT r FROM DetectionRule r ORDER BY r.name");
    }

    /** Seulement les règles actives : ce sont celles que DetectionService applique. */
    public List<DetectionRule> findActives() {
        return lister("SELECT r FROM DetectionRule r WHERE r.active = true ORDER BY r.id");
    }

    public DetectionRule save(DetectionRule rule) {
        inTransaction(em -> em.persist(rule));
        return rule;
    }

    public void update(DetectionRule rule) {
        inTransaction(em -> em.merge(rule));
    }

    /** Les incidents créés par la règle sont gardés : MySQL met leur rule_id à NULL. */
    public void delete(Long id) {
        inTransaction(em -> {
            DetectionRule rule = em.find(DetectionRule.class, id);
            if (rule != null) em.remove(rule);
        });
    }

    private List<DetectionRule> lister(String jpql) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(jpql, DetectionRule.class).getResultList();
        } finally {
            em.close();
        }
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
