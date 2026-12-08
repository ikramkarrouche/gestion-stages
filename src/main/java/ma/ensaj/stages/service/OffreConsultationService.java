package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.ModeTravail;
import ma.ensaj.stages.entity.OffreStage;
import ma.ensaj.stages.entity.TypeStage;
import ma.ensaj.stages.repository.CandidatureRepository;
import ma.ensaj.stages.repository.OffreStageRepository;
import ma.ensaj.stages.repository.ProfilEtudiantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OffreConsultationService {

    private final OffreStageRepository offreStageRepository;
    private final CandidatureRepository candidatureRepository;
    private final ProfilEtudiantRepository profilEtudiantRepository;

    public List<OffreStage> rechercher(String motCle, Long categorieId, String localisation,
                                       Integer dureeMax, String nomEntreprise, TypeStage type,
                                       ModeTravail modeTravail, String niveauEtudes) {
        return offreStageRepository.rechercher(vide(motCle), categorieId, vide(localisation),
                dureeMax, vide(nomEntreprise), type, modeTravail, vide(niveauEtudes));
    }

    // Une offre est visible si elle est active et si son entreprise est validée
    public OffreStage offreVisible(Long id) {
        OffreStage offre = offreStageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Offre introuvable"));
        if (!offre.isActive() || !offre.getEntreprise().isValidee()) {
            throw new IllegalArgumentException("Cette offre n'est plus disponible");
        }
        return offre;
    }

    public boolean aDejaPostule(String email, OffreStage offre) {
        return profilEtudiantRepository.findByUtilisateurEmail(email)
                .map(profil -> candidatureRepository.existsByEtudiantAndOffre(profil, offre))
                .orElse(false);
    }

    // Un champ vide du formulaire devient null (= critère ignoré)
    private String vide(String texte) {
        return (texte == null || texte.isBlank()) ? null : texte.trim();
    }
}