package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.ActiviteStage;
import ma.ensaj.stages.entity.Role;
import ma.ensaj.stages.entity.Stage;
import ma.ensaj.stages.entity.StatutStage;
import ma.ensaj.stages.repository.ActiviteStageRepository;
import ma.ensaj.stages.repository.StageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SuiviStageService {

    private final StageRepository stageRepository;
    private final ActiviteStageRepository activiteStageRepository;
    private final FileStorageService fileStorageService;
    private final NotificationUtilisateurService notificationService;

    public Optional<Stage> stageDe(String emailEtudiant) {
        return stageRepository.findFirstByCandidature_Etudiant_Utilisateur_EmailOrderByIdDesc(emailEtudiant);
    }

    public List<ActiviteStage> activites(Stage stage) {
        return activiteStageRepository.findByStageOrderByDateDesc(stage);
    }

    @Transactional
    public void ajouterActivite(String emailEtudiant, LocalDate date, String description) {
        Stage stage = stageModifiable(emailEtudiant);
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Décrivez l'activité");
        }
        if (description.length() > 2000) {
            throw new IllegalArgumentException("2000 caractères maximum");
        }
        ActiviteStage activite = new ActiviteStage();
        activite.setStage(stage);
        activite.setDate(date != null ? date : LocalDate.now());
        activite.setDescription(description.trim());
        activiteStageRepository.save(activite);
    }

    @Transactional
    public void deposerRapport(String emailEtudiant, MultipartFile rapport) {
        Stage stage = stageModifiable(emailEtudiant);
        String chemin = fileStorageService.enregistrer(rapport, "rapports", ".pdf");
        if (chemin == null) {
            throw new IllegalArgumentException("Choisissez un fichier PDF");
        }
        stage.setRapport(chemin);
        stage.setStatut(StatutStage.TERMINE);   // le responsable peut maintenant valider
        stageRepository.save(stage);
        String message = "Le rapport de stage de "
                + stage.getCandidature().getEtudiant().getUtilisateur().getPrenom() + " "
                + stage.getCandidature().getEtudiant().getUtilisateur().getNom()
                + " est prêt à être validé.";
        if (stage.getEncadrantPedagogique() != null) {
            notificationService.creer(stage.getEncadrantPedagogique(), message,
                    "/responsable/stages/" + stage.getId());
        } else {
            notificationService.creerPourRole(Role.RESPONSABLE, message,
                    "/responsable/stages/" + stage.getId());
        }
    }

    // Le stage de l'étudiant, s'il existe et n'est pas encore validé
    private Stage stageModifiable(String emailEtudiant) {
        Stage stage = stageDe(emailEtudiant)
                .orElseThrow(() -> new IllegalArgumentException("Vous n'avez pas encore de stage accepté"));
        if (stage.getStatut() == StatutStage.VALIDE) {
            throw new IllegalArgumentException("Votre stage est validé : il n'est plus modifiable");
        }
        return stage;
    }
}