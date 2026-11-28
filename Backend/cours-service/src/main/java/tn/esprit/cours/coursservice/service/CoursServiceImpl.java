package tn.esprit.cours.coursservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.cours.coursservice.entity.Cours;
import tn.esprit.cours.coursservice.exception.ConflictException;
import tn.esprit.cours.coursservice.exception.ResourceNotFoundException;
import tn.esprit.cours.coursservice.repository.CoursRepository;
import tn.esprit.cours.coursservice.repository.InscriptionCoursRepository;
import tn.esprit.cours.coursservice.repository.SeanceRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CoursServiceImpl implements CoursService {

    private final CoursRepository coursRepository;
    private final SeanceRepository seanceRepository;
    private final InscriptionCoursRepository inscriptionCoursRepository;

    @Override
    public Cours create(Cours cours) {
        if (coursRepository.existsByCode(cours.getCode())) {
            throw new ConflictException("Un cours avec le code '" + cours.getCode() + "' existe déjà");
        }
        cours.setId(null);
        return coursRepository.save(cours);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cours> getAll() {
        return coursRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cours> getByFiliere(String filiere) {
        return coursRepository.findByFiliereIgnoreCase(filiere);
    }

    @Override
    @Transactional(readOnly = true)
    public Cours getById(Long id) {
        return coursRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cours introuvable avec l'id " + id));
    }

    @Override
    public Cours update(Long id, Cours cours) {
        Cours existant = getById(id);
        if (coursRepository.existsByCodeAndIdNot(cours.getCode(), id)) {
            throw new ConflictException("Un autre cours utilise déjà le code '" + cours.getCode() + "'");
        }
        existant.setCode(cours.getCode());
        existant.setIntitule(cours.getIntitule());
        existant.setFiliere(cours.getFiliere());
        existant.setNiveau(cours.getNiveau());
        existant.setCoefficient(cours.getCoefficient());
        existant.setVolumeHoraire(cours.getVolumeHoraire());
        existant.setEnseignantId(cours.getEnseignantId());
        return coursRepository.save(existant);
    }

    @Override
    public void delete(Long id) {
        Cours cours = getById(id);
        if (seanceRepository.existsByCoursId(id)) {
            throw new ConflictException("Impossible de supprimer le cours : il possède des séances");
        }
        if (inscriptionCoursRepository.existsByCoursId(id)) {
            throw new ConflictException("Impossible de supprimer le cours : des étudiants y sont inscrits");
        }
        coursRepository.delete(cours);
    }
}
