package tn.esprit.cours.coursservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.cours.coursservice.entity.Salle;
import tn.esprit.cours.coursservice.exception.ConflictException;
import tn.esprit.cours.coursservice.exception.ResourceNotFoundException;
import tn.esprit.cours.coursservice.repository.SalleRepository;
import tn.esprit.cours.coursservice.repository.SeanceRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SalleServiceImpl implements SalleService {

    private final SalleRepository salleRepository;
    private final SeanceRepository seanceRepository;

    @Override
    public Salle create(Salle salle) {
        if (salleRepository.existsByCode(salle.getCode())) {
            throw new ConflictException("Une salle avec le code '" + salle.getCode() + "' existe déjà");
        }
        salle.setId(null); // on ignore un éventuel id envoyé par le client
        return salleRepository.save(salle);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Salle> getAll() {
        return salleRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Salle getById(Long id) {
        return salleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Salle introuvable avec l'id " + id));
    }

    @Override
    public Salle update(Long id, Salle salle) {
        Salle existante = getById(id);
        if (salleRepository.existsByCodeAndIdNot(salle.getCode(), id)) {
            throw new ConflictException("Une autre salle utilise déjà le code '" + salle.getCode() + "'");
        }
        existante.setCode(salle.getCode());
        existante.setCapacite(salle.getCapacite());
        existante.setBatiment(salle.getBatiment());
        return salleRepository.save(existante);
    }

    @Override
    public void delete(Long id) {
        Salle salle = getById(id);
        if (seanceRepository.existsBySalleId(id)) {
            throw new ConflictException("Impossible de supprimer la salle : des séances y sont planifiées");
        }
        salleRepository.delete(salle);
    }
}
