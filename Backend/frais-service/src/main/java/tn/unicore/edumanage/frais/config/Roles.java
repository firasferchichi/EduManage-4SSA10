package tn.unicore.edumanage.frais.config;

public final class Roles {
    private Roles() {}

    public static final String ADMIN = "hasRole('ADMIN')";
    public static final String TOUS = "hasAnyRole('ADMIN','ENSEIGNANT','ETUDIANT','BIBLIOTHECAIRE')";
    public static final String ADMIN_OR_ETUDIANT = "hasAnyRole('ADMIN','ETUDIANT')";
}
