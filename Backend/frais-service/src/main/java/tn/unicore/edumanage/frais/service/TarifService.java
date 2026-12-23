package tn.unicore.edumanage.frais.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.unicore.edumanage.frais.api.dto.CreateTarifRequest;
import tn.unicore.edumanage.frais.api.dto.TarifResponse;
import tn.unicore.edumanage.frais.domain.Tarif;
import tn.unicore.edumanage.frais.repository.TarifRepository;

import java.util.List;

@Service
public class TarifService {
    private final TarifRepository tarifRepository;

    public TarifService(TarifRepository tarifRepository) {
        this.tarifRepository = tarifRepository;
    }

    @Transactional
    public TarifResponse creer(CreateTarifRequest request) {
        var tarif = new Tarif(request.libelle().trim(), request.description(), request.montant(), request.actif(),
                request.filiere(), request.niveau());
        return ApiMapper.toResponse(tarifRepository.save(tarif));
    }

    @Transactional(readOnly = true)
    public List<TarifResponse> lister() {
        return tarifRepository.findAllByOrderByIdAsc().stream().map(ApiMapper::toResponse).toList();
    }
}
