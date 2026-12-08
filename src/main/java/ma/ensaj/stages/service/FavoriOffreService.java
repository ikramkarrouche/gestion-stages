package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.FavoriOffre;
import ma.ensaj.stages.entity.OffreStage;
import ma.ensaj.stages.entity.ProfilEtudiant;
import ma.ensaj.stages.repository.FavoriOffreRepository;
import ma.ensaj.stages.repository.ProfilEtudiantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriOffreService {

    private final FavoriOffreRepository favoriOffreRepository;
    private final ProfilEtudiantRepository profilEtudiantRepository;
    private final OffreConsultationService offreConsultationService;

    @Transactional(readOnly = true)
    public List<OffreStage> offresFavoris(String email) {
        return profilEtudiantRepository.findByUtilisateurEmail(email)
                .map(profil -> favoriOffreRepository.findByEtudiantOrderByDateAjoutDesc(profil).stream()
                        .map(FavoriOffre::getOffre)
                        .toList())
                .orElseGet(List::of);
    }

    @Transactional(readOnly = true)
    public Set<Long> identifiantsFavoris(String email) {
        return offresFavoris(email).stream()
                .map(OffreStage::getId)
                .collect(Collectors.toSet());
    }

    @Transactional
    public boolean basculer(String email, Long offreId) {
        ProfilEtudiant profil = profilEtudiantRepository.findByUtilisateurEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Profil étudiant introuvable"));
        OffreStage offre = offreConsultationService.offreVisible(offreId);
        var favori = favoriOffreRepository.findByEtudiantAndOffre(profil, offre);
        if (favori.isPresent()) {
            favoriOffreRepository.delete(favori.get());
            return false;
        }

        FavoriOffre nouveauFavori = new FavoriOffre();
        nouveauFavori.setEtudiant(profil);
        nouveauFavori.setOffre(offre);
        favoriOffreRepository.save(nouveauFavori);
        return true;
    }
}
