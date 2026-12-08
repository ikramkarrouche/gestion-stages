package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.ProfilEtudiant;
import ma.ensaj.stages.repository.EntrepriseAnnuaireView;
import ma.ensaj.stages.repository.EntrepriseRepository;
import ma.ensaj.stages.repository.ProfilEtudiantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnuaireService {

    private final EntrepriseRepository entrepriseRepository;
    private final ProfilEtudiantRepository profilEtudiantRepository;

    public boolean entrepriseValidee(String email) {
        return entrepriseRepository.findByUtilisateurEmail(email)
                .map(entreprise -> entreprise.isValidee())
                .orElse(false);
    }

    public List<ProfilEtudiant> rechercherStagiaires(String emailEntreprise, String motCle, String domaine,
                                                       String ville, String niveauEtudes) {
        if (!entrepriseValidee(emailEntreprise)) {
            return List.of();
        }
        return profilEtudiantRepository.rechercherVisibles(vide(motCle), vide(domaine), vide(ville),
                vide(niveauEtudes));
    }

    public List<EntrepriseAnnuaireView> rechercherEntreprises(String motCle, String secteur, boolean recrute) {
        return entrepriseRepository.rechercherPourAnnuaire(vide(motCle), vide(secteur), recrute);
    }

    public List<String> secteursEntreprises() {
        return entrepriseRepository.secteursValides();
    }

    private String vide(String texte) {
        return texte == null || texte.isBlank() ? null : texte.trim();
    }
}
