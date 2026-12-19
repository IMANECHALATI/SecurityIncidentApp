package com.securityapp.model;

/**
 * Niveau de gravité d'une règle de détection et d'un incident.
 * Valeurs identiques aux contraintes CHECK du script SQL : ne pas les renommer.
 */
public enum Gravite {
    FAIBLE,
    MOYENNE,
    ELEVEE,
    CRITIQUE
}
