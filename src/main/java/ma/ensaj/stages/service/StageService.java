package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.*;
import ma.ensaj.stages.repository.ActiviteStageRepository;
import ma.ensaj.stages.repository.StageRepository;
import ma.ensaj.stages.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StageService {

    private final StageRepository stageRepository;
    private final ActiviteStageRepository activiteStageRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationUtilisateurService notificationService;

    // ================= Création (appelée par la personne 2) =================

    @Transactional
    public Stage creerStage(Candidature candidature) {
        return stageRepository.findByCandidature(candidature).orElseGet(() -> {
            Stage stage = new Stage();
            stage.setCandidature(candidature);
            OffreStage offre = candidature.getOffre();
            stage.setDateDebut(offre.getDateDebut());
            if (offre.getDateDebut() != null && offre.getDureeMois() != null) {
                stage.setDateFin(offre.getDateDebut().plusMonths(offre.getDureeMois()));
            }
            stage.setStatut(StatutStage.EN_COURS);
            Stage stageEnregistre = stageRepository.save(stage);
            String nomEtudiant = candidature.getEtudiant().getUtilisateur().getPrenom()
                    + " " + candidature.getEtudiant().getUtilisateur().getNom();
            notificationService.creerPourRole(Role.RESPONSABLE,
                    "Un nouveau stage de " + nomEtudiant + " (« " + offre.getTitre()
                            + " ») attend une prise en charge.",
                    "/responsable/stages/" + stageEnregistre.getId());
            return stageEnregistre;
        });
    }

    // ================= Responsable pédagogique =================

    public List<Stage> stages(StatutStage statut) {
        return statut == null
                ? stageRepository.findAllByOrderByIdDesc()
                : stageRepository.findByStatutOrderByIdDesc(statut);
    }

    public Stage stage(Long id) {
        return stageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stage introuvable"));
    }

    public List<ActiviteStage> activites(Stage stage) {
        return activiteStageRepository.findByStageOrderByDateDesc(stage);
    }

    @Transactional
    public void prendreEnCharge(Long stageId, String emailResponsable) {
        Stage stage = stage(stageId);
        if (stage.getEncadrantPedagogique() != null) {
            throw new IllegalArgumentException("Ce stage a déjà un encadrant pédagogique");
        }
        Utilisateur responsable = utilisateurRepository.findByEmail(emailResponsable)
                .orElseThrow(() -> new IllegalStateException("Responsable introuvable"));
        stage.setEncadrantPedagogique(responsable);
        stageRepository.save(stage);
    }

    @Transactional
    public void valider(Long stageId, String emailResponsable) {
        Stage stage = stage(stageId);
        if (stage.getEncadrantPedagogique() == null
                || !stage.getEncadrantPedagogique().getEmail().equals(emailResponsable)) {
            throw new IllegalArgumentException("Seul l'encadrant pédagogique de ce stage peut le valider : prenez-le d'abord en charge");
        }
        if (stage.getStatut() == StatutStage.VALIDE) {
            throw new IllegalArgumentException("Ce stage est déjà validé");
        }
        if (stage.getRapport() == null) {
            throw new IllegalArgumentException("L'étudiant n'a pas encore déposé son rapport");
        }
        stage.setStatut(StatutStage.VALIDE);
        stageRepository.save(stage);
        notificationService.creer(stage.getCandidature().getEtudiant().getUtilisateur(),
                "Votre stage pour « " + stage.getCandidature().getOffre().getTitre() + " » a été validé.",
                "/etudiant/stage");
        notificationService.creer(stage.getCandidature().getOffre().getEntreprise().getUtilisateur(),
                "Le stage de " + stage.getCandidature().getEtudiant().getUtilisateur().getPrenom()
                        + " " + stage.getCandidature().getEtudiant().getUtilisateur().getNom()
                        + " a été validé par le responsable pédagogique.",
                "/entreprise/stages");
    }

    // ================= Entreprise (étape 5) =================

    public List<Stage> stagesDeLEntreprise(String emailEntreprise) {
        return stageRepository.findByCandidature_Offre_Entreprise_Utilisateur_EmailOrderByIdDesc(emailEntreprise);
    }

    @Transactional
    public void mettreAJourParEntreprise(String emailEntreprise, Long stageId, String encadrantEntreprise,
                                         LocalDate dateDebut, LocalDate dateFin) {
        Stage stage = stage(stageId);
        String proprietaire = stage.getCandidature().getOffre().getEntreprise().getUtilisateur().getEmail();
        if (!proprietaire.equals(emailEntreprise)) {
            throw new IllegalArgumentException("Ce stage ne concerne pas votre entreprise");
        }
        if (dateDebut != null && dateFin != null && dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début");
        }
        stage.setEncadrantEntreprise(encadrantEntreprise == null || encadrantEntreprise.isBlank()
                ? null : encadrantEntreprise.trim());
        stage.setDateDebut(dateDebut);
        stage.setDateFin(dateFin);
        stageRepository.save(stage);
    }
}