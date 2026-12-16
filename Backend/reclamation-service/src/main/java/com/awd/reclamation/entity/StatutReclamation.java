package com.awd.reclamation.entity;

public enum StatutReclamation {
    EN_ATTENTE,
    EN_COURS,
    RESOLUE,
    REJETEE;

    /** Une réclamation résolue ou rejetée est clôturée. */
    public boolean estCloturee() {
        return this == RESOLUE || this == REJETEE;
    }
}
