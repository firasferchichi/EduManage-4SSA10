package tn.esprit.cours.coursservice.entity;

/**
 * Cycle de vie d'une séance.
 * PLANIFIEE -> CONFIRMEE -> TERMINEE
 * Une séance peut être ANNULEE tant qu'elle n'est pas TERMINEE.
 */
public enum StatutSeance {
    PLANIFIEE,
    CONFIRMEE,
    TERMINEE,
    ANNULEE
}
