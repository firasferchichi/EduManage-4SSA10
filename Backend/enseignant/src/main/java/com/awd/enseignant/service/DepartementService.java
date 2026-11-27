package com.awd.enseignant.service;

import com.awd.enseignant.dto.DepartementRequest;
import com.awd.enseignant.dto.DepartementResponse;

import java.util.List;

public interface DepartementService {

    DepartementResponse create(DepartementRequest request);

    List<DepartementResponse> findAll();

    DepartementResponse findById(Long id);

    DepartementResponse update(Long id, DepartementRequest request);

    void delete(Long id);
}
