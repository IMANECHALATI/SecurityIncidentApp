package com.securityapp.model;

/**
 * Rôle d'un utilisateur : l'ADMIN a tous les droits, l'ANALYSTE traite les incidents.
 * Valeurs identiques aux contraintes CHECK du script SQL : ne pas les renommer.
 */
public enum Role {
    ADMIN,
    ANALYSTE
}
