package com.securityapp.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Point d'accès unique à JPA. Tous les DAO l'utilisent :
 *
 * <pre>
 * EntityManager em = JPAUtil.getEntityManager();
 * try {
 *     em.getTransaction().begin();
 *     em.persist(objet);
 *     em.getTransaction().commit();
 * } catch (RuntimeException e) {
 *     if (em.getTransaction().isActive()) em.getTransaction().rollback();
 *     throw e;
 * } finally {
 *     em.close();
 * }
 * </pre>
 */
public final class JPAUtil {

    private static final String PERSISTENCE_UNIT = "securityappPU";
    private static EntityManagerFactory emf;

    private JPAUtil() { }

    /** Crée la factory au premier appel, puis la réutilise (elle est coûteuse à créer). */
    private static synchronized EntityManagerFactory getFactory() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
        }
        return emf;
    }

    /** Un nouvel EntityManager par opération ; à fermer avec em.close(). */
    public static EntityManager getEntityManager() {
        return getFactory().createEntityManager();
    }

    /** A appeler à l'arrêt de l'application. */
    public static synchronized void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            emf = null;
        }
    }
}
