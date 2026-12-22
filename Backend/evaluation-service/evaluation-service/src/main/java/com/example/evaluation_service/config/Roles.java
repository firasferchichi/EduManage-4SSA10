package com.example.evaluation_service.config;

public final class Roles {
    private Roles() {}

    public static final String ADMIN = "hasRole('ADMIN')";
    public static final String ADMIN_OR_ENSEIGNANT = "hasAnyRole('ADMIN','ENSEIGNANT')";
    public static final String ADMIN_OR_BIBLIO = "hasAnyRole('ADMIN','BIBLIOTHECAIRE')";
    public static final String TOUS = "hasAnyRole('ADMIN','ENSEIGNANT','ETUDIANT','BIBLIOTHECAIRE')";
    public static final String CONSULTATION_NOTES = "hasAnyRole('ADMIN','ENSEIGNANT','ETUDIANT')";
}