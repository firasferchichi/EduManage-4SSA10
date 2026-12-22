package com.awd.reclamation.config;

public final class Roles {
    private Roles() {}

    public static final String ADMIN = "hasRole('ADMIN')";
    public static final String DEPOSANTS = "hasAnyRole('ADMIN','ETUDIANT','ENSEIGNANT')";
}