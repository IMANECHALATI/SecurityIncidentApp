package com.securityapp.model;

/**
 * Etat de traitement d'un incident : OUVERT -> EN_COURS -> RESOLU -> FERME.
 * Valeurs identiques aux contraintes CHECK du script SQL : ne pas les renommer.
 */
public enum Statut {
    OUVERT,
    EN_COURS,
    RESOLU,
    FERME
}
