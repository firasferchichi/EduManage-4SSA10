package tn.esprit.cours.coursservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.cours.coursservice.entity.Cours;
import tn.esprit.cours.coursservice.entity.InscriptionCours;
import tn.esprit.cours.coursservice.exception.ConflictException;
import tn.esprit.cours.coursservice.repository.InscriptionCoursRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InscriptionCoursServiceImpl implements InscriptionCoursService {

    private final InscriptionCoursRepository inscriptionCoursRepository;
    private final CoursService coursService;

    @Override
    public InscriptionCours inscrire(Long coursId, Long etudiantId) {
        Cours cours = coursService.getById(coursId); // 404 si le cours n'existe pas
        if (inscriptionCoursRepository.existsByCoursIdAndEtudiantId(coursId, etudiantId)) {
            throw new ConflictException("L'étudiant " + etudiantId + " est déjà inscrit au cours " + coursId);
        }
        InscriptionCours inscription = InscriptionCours.builder()
                .cours(cours)
                .etudiantId(etudiantId)
                .dateInscription(LocalDate.now())
                .build();
        return inscriptionCoursRepository.save(inscription);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InscriptionCours> getByCours(Long coursId) {
        coursService.getById(coursId); // 404 si le cours n'existe pas
        return inscriptionCoursRepository.findByCoursId(coursId);
    }
}
