package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.Candidature;
import ma.ensaj.stages.entity.OffreStage;
import ma.ensaj.stages.entity.ProfilEtudiant;
import ma.ensaj.stages.entity.StatutCandidature;
import ma.ensaj.stages.repository.CandidatureRepository;
import ma.ensaj.stages.repository.OffreStageRepository;
import ma.ensaj.stages.repository.ProfilEtudiantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CandidatureService {

    private final CandidatureRepository candidatureRepository;
    private final OffreStageRepository offreStageRepository;
    private final ProfilEtudiantRepository profilEtudiantRepository;
    private final FileStorageService fileStorageService;
    private final NotificationUtilisateurService notificationService;

    @Transactional
    public Candidature postuler(String emailEtudiant, Long offreId, String lettreMotivation, MultipartFile cv) {
        ProfilEtudiant profil = profilEtudiantRepository.findByUtilisateurEmail(emailEtudiant)
                .orElseThrow(() -> new IllegalStateException("Profil étudiant introuvable"));
        OffreStage offre = offreStageRepository.findById(offreId)
                .orElseThrow(() -> new IllegalArgumentException("Offre introuvable"));

        if (!offre.isActive() || !offre.getEntreprise().isValidee()) {
            throw new IllegalArgumentException("Cette offre n'est plus disponible");
        }
        if (candidatureRepository.existsByEtudiantAndOffre(profil, offre)) {
            throw new IllegalArgumentException("Vous avez déjà postulé à cette offre");
        }
        if (lettreMotivation == null || lettreMotivation.isBlank()) {
            throw new IllegalArgumentException("La lettre de motivation est obligatoire");
        }

        // CV joint au formulaire, sinon celui du profil
        String cheminCv = fileStorageService.enregistrer(cv, "cv", ".pdf");
        if (cheminCv == null) {
            cheminCv = profil.getCv();
        }
        if (cheminCv == null) {
            throw new IllegalArgumentException("Joignez un CV (PDF) ou ajoutez-en un dans votre profil");
        }

        Candidature candidature = new Candidature();
        candidature.setEtudiant(profil);
        candidature.setOffre(offre);
        candidature.setCv(cheminCv);
        candidature.setLettreMotivation(lettreMotivation.trim());
        candidature.setDateCandidature(LocalDateTime.now());
        candidature.setStatut(StatutCandidature.ENVOYEE);
        Candidature candidatureEnregistree = candidatureRepository.save(candidature);
        notificationService.creer(offre.getEntreprise().getUtilisateur(),
                "Nouvelle candidature reçue pour « " + offre.getTitre() + " ».",
                "/entreprise/offres/" + offre.getId() + "/candidatures");
        return candidatureEnregistree;
    }

    public List<Candidature> candidaturesDe(String emailEtudiant) {
        ProfilEtudiant profil = profilEtudiantRepository.findByUtilisateurEmail(emailEtudiant)
                .orElseThrow(() -> new IllegalStateException("Profil étudiant introuvable"));
        return candidatureRepository.findByEtudiantOrderByDateCandidatureDesc(profil);
    }
}