package com.awd.enseignant.mapper;

import com.awd.enseignant.dto.AbsenceResponse;
import com.awd.enseignant.dto.EnseignantRequest;
import com.awd.enseignant.dto.EnseignantResponse;
import com.awd.enseignant.entity.Absence;
import com.awd.enseignant.entity.Departement;
import com.awd.enseignant.entity.Enseignant;
import com.awd.enseignant.entity.Grade;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test unitaire sans base de données (pas besoin de MySQL ni d'Eureka pour le lancer).
 */
class EnseignantMapperTest {

    @Test
    void toEntity_normaliseLesChamps_etActifParDefaut() {
        Departement info = Departement.builder().id(1L).code("INFO").nom("Informatique").build();
        EnseignantRequest req = new EnseignantRequest(
                " ens-010 ", " Jlassi ", "Doua", " Doua.Jlassi@EduManage.tn ", "",
                Grade.ASSISTANT, "Microservices", null, null, 1L);

        Enseignant e = EnseignantMapper.toEntity(req, info);

        assertThat(e.getMatricule()).isEqualTo("ENS-010");
        assertThat(e.getNom()).isEqualTo("Jlassi");
        assertThat(e.getEmail()).isEqualTo("doua.jlassi@edumanage.tn");
        assertThat(e.getTelephone()).isNull();
        assertThat(e.isActif()).isTrue();

        EnseignantResponse r = EnseignantMapper.toResponse(e);
        assertThat(r.nomComplet()).isEqualTo("Doua Jlassi");
        assertThat(r.departementCode()).isEqualTo("INFO");
    }

    @Test
    void absence_nombreDeJours_inclutLesDeuxBornes() {
        Absence a = Absence.builder()
                .id(1L)
                .dateDebut(LocalDate.of(2026, 12, 1))
                .dateFin(LocalDate.of(2026, 12, 3))
                .motif("Conférence")
                .build();

        AbsenceResponse r = EnseignantMapper.toResponse(a);

        assertThat(r.nombreJours()).isEqualTo(3);
    }
}
