package tn.esprit.etudiant.etudiantservice.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.etudiant.etudiantservice.entity.Tuteur;
import tn.esprit.etudiant.etudiantservice.repository.TuteurRepository;

import java.util.List;
@Service
@AllArgsConstructor
public class TuteurServiceImpl implements TuteurService {

    private final TuteurRepository tuteurRepository;

    @Override
    public Tuteur ajouterTuteur(Tuteur tuteur) {
        return tuteurRepository.save(tuteur);
    }

    @Override
    public Tuteur modifierTuteur(Tuteur tuteur) {
        if (!tuteurRepository.existsById(tuteur.getId())) {
            throw new RuntimeException("Tuteur introuvable");
        }
        return tuteurRepository.save(tuteur);
    }

    @Override
    public Tuteur afficherTuteur(Long id) {
        return tuteurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tuteur introuvable avec id : " + id));
    }

    @Override
    public void supprimerTuteur(Long id) {
        tuteurRepository.deleteById(id);
    }

    @Override
    public List<Tuteur> afficherListeTuteurs() {
        return tuteurRepository.findAll();
    }
}
