package tn.esprit.etudiant.etudiantservice.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.etudiant.etudiantservice.entity.Parcours;
import tn.esprit.etudiant.etudiantservice.repository.ParcoursRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class ParcoursServiceImpl implements ParcoursService {

    private final ParcoursRepository parcoursRepository;

    @Override
    public Parcours ajouterParcours(Parcours parcours) {
        return parcoursRepository.save(parcours);
    }

    @Override
    public Parcours modifierParcours(Parcours parcours) {
        if (!parcoursRepository.existsById(parcours.getId())) {
            throw new RuntimeException("Parcours introuvable");
        }
        return parcoursRepository.save(parcours);
    }


    @Override
    public void supprimerParcours(Long id) {
        parcoursRepository.deleteById(id);
    }

    @Override
    public Parcours afficherParcours(Long id) {
        return parcoursRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parcours introuvable avec id : " + id));
    }

    @Override
    public List<Parcours> afficherListeParcours() {
        return parcoursRepository.findAll();
    }
}
