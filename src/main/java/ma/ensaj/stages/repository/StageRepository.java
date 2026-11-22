package ma.ensaj.stages.repository;

import ma.ensaj.stages.entity.Candidature;
import ma.ensaj.stages.entity.Stage;
import ma.ensaj.stages.entity.StatutStage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StageRepository extends JpaRepository<Stage, Long> {

    Optional<Stage> findByCandidature(Candidature candidature);

    long countByStatut(StatutStage statut);
}