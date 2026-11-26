package com.awd.enseignant.mapper;

import com.awd.enseignant.dto.*;
import com.awd.enseignant.entity.Absence;
import com.awd.enseignant.entity.Departement;
import com.awd.enseignant.entity.Disponibilite;
import com.awd.enseignant.entity.Enseignant;

import java.time.temporal.ChronoUnit;

/**
 * Conversion entités ↔ DTOs. Les entités ne sortent jamais du service.
 */
public final class EnseignantMapper {

    private EnseignantMapper() {
    }

    // ------------------------- Département -------------------------

    public static Departement toEntity(DepartementRequest req) {
        return Departement.builder()
                .code(req.code().trim().toUpperCase())
                .nom(req.nom().trim())
                .description(req.description())
                .build();
    }

    public static void update(Departement d, DepartementRequest req) {
        d.setCode(req.code().trim().toUpperCase());
        d.setNom(req.nom().trim());
        d.setDescription(req.description());
    }

    public static DepartementResponse toResponse(Departement d, long nombreEnseignants) {
        return new DepartementResponse(d.getId(), d.getCode(), d.getNom(), d.getDescription(), nombreEnseignants);
    }

    // ------------------------- Enseignant -------------------------

    public static Enseignant toEntity(EnseignantRequest req, Departement departement) {
        Enseignant e = new Enseignant();
        update(e, req, departement);
        return e;
    }

    public static void update(Enseignant e, EnseignantRequest req, Departement departement) {
        e.setMatricule(req.matricule().trim().toUpperCase());
        e.setNom(req.nom().trim());
        e.setPrenom(req.prenom().trim());
        e.setEmail(req.email().trim().toLowerCase());
        e.setTelephone(blankToNull(req.telephone()));
        e.setGrade(req.grade());
        e.setSpecialite(blankToNull(req.specialite()));
        e.setKeycloakId(blankToNull(req.keycloakId()));
        e.setActif(req.actif() == null || req.actif());
        e.setDepartement(departement);
    }

    public static EnseignantResponse toResponse(Enseignant e) {
        Departement d = e.getDepartement();
        return new EnseignantResponse(
                e.getId(),
                e.getMatricule(),
                e.getNom(),
                e.getPrenom(),
                e.getPrenom() + " " + e.getNom(),
                e.getEmail(),
                e.getTelephone(),
                e.getGrade(),
                e.getSpecialite(),
                e.getKeycloakId(),
                e.isActif(),
                e.getDateCreation(),
                d != null ? d.getId() : null,
                d != null ? d.getCode() : null,
                d != null ? d.getNom() : null
        );
    }

    // ------------------------- Disponibilité -------------------------

    public static Disponibilite toEntity(DisponibiliteRequest req) {
        return Disponibilite.builder()
                .jour(req.jour())
                .heureDebut(req.heureDebut())
                .heureFin(req.heureFin())
                .build();
    }

    public static DisponibiliteResponse toResponse(Disponibilite d) {
        return new DisponibiliteResponse(d.getId(), d.getJour(), d.getHeureDebut(), d.getHeureFin());
    }

    // ------------------------- Absence -------------------------

    public static Absence toEntity(AbsenceRequest req) {
        return Absence.builder()
                .dateDebut(req.dateDebut())
                .dateFin(req.dateFin())
                .motif(req.motif().trim())
                .justifiee(Boolean.TRUE.equals(req.justifiee()))
                .build();
    }

    public static AbsenceResponse toResponse(Absence a) {
        long jours = ChronoUnit.DAYS.between(a.getDateDebut(), a.getDateFin()) + 1;
        return new AbsenceResponse(
                a.getId(),
                a.getEnseignant() != null ? a.getEnseignant().getId() : null,
                a.getDateDebut(),
                a.getDateFin(),
                jours,
                a.getMotif(),
                a.isJustifiee(),
                a.getDateDeclaration()
        );
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
