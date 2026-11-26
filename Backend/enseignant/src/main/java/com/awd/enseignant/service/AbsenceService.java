package com.awd.enseignant.service;

import com.awd.enseignant.dto.AbsenceRequest;
import com.awd.enseignant.dto.AbsenceResponse;

import java.util.List;

public interface AbsenceService {

    AbsenceResponse declarer(Long enseignantId, AbsenceRequest request);

    List<AbsenceResponse> findByEnseignant(Long enseignantId);

    AbsenceResponse justifier(Long enseignantId, Long absenceId, boolean justifiee);

    void delete(Long enseignantId, Long absenceId);
}
