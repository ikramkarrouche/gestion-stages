package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.Candidature;
import ma.ensaj.stages.entity.OffreStage;
import ma.ensaj.stages.entity.Stage;
import ma.ensaj.stages.entity.StatutStage;
import ma.ensaj.stages.repository.StageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StageService {

    private final StageRepository stageRepository;

    /**
     * Appelée par la personne 2 quand une candidature passe à ACCEPTEE.
     * Si un stage existe déjà pour cette candidature, on le renvoie sans en créer un deuxième.
     */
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
            return stageRepository.save(stage);
        });
    }
}