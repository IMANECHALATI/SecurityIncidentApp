package com.securityapp.model;

/**
 * Type d'événement enregistré dans les logs.
 * Valeurs identiques aux contraintes CHECK du script SQL : ne pas les renommer.
 */
public enum EventType {
    LOGIN_SUCCESS,
    LOGIN_FAILURE,
    LOGOUT
}
