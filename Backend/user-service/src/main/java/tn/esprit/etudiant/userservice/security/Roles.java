package tn.esprit.etudiant.userservice.security;

public final class Roles {
    private Roles() {}
    public static final String ADMIN = "hasRole('ADMIN')";
    public static final String TOUS_ET_SERVICE = "hasAnyRole('ADMIN','ENSEIGNANT','ETUDIANT','BIBLIOTHECAIRE','SERVICE')";
    public static final String TOUS = "hasAnyRole('ADMIN','ENSEIGNANT','ETUDIANT','BIBLIOTHECAIRE')";
}
