package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.Candidature;
import ma.ensaj.stages.entity.OffreStage;
import ma.ensaj.stages.entity.StatutCandidature;
import ma.ensaj.stages.repository.CandidatureRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecrutementService {

    private final CandidatureRepository candidatureRepository;
    private final OffreService offreService;     // étape 2 : vérifie que l'offre est à l'entreprise
    private final StageService stageService;     // personne 4 : crée le stage
    private final NotificationUtilisateurService notificationService;
    private final StatutHelper statutHelper;

    public List<Candidature> candidaturesDeLOffre(String emailEntreprise, Long offreId) {
        OffreStage offre = offreService.offreDe(emailEntreprise, offreId);
        return candidatureRepository.findByOffreOrderByDateCandidatureDesc(offre);
    }

    @Transactional
    public Candidature changerStatut(String emailEntreprise, Long candidatureId, StatutCandidature nouveauStatut) {
        Candidature candidature = candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> new IllegalArgumentException("Candidature introuvable"));

        String proprietaire = candidature.getOffre().getEntreprise().getUtilisateur().getEmail();
        if (!proprietaire.equals(emailEntreprise)) {
            throw new IllegalArgumentException("Cette candidature ne concerne pas vos offres");
        }
        if (candidature.getStatut() == StatutCandidature.ACCEPTEE) {
            throw new IllegalArgumentException("Cette candidature est déjà acceptée : le stage a été créé, son statut ne peut plus changer");
        }

        StatutCandidature ancienStatut = candidature.getStatut();
        candidature.setStatut(nouveauStatut);
        candidatureRepository.save(candidature);

        if (nouveauStatut == StatutCandidature.ACCEPTEE) {
            stageService.creerStage(candidature);
        }
        if (ancienStatut != nouveauStatut) {
            notificationService.creer(candidature.getEtudiant().getUtilisateur(),
                    "Le statut de votre candidature pour « " + candidature.getOffre().getTitre()
                            + " » est maintenant : " + statutHelper.libelle(nouveauStatut) + ".",
                    "/etudiant/candidatures");
        }
        return candidature;
    }
}