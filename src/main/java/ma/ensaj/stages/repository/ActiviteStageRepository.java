package ma.ensaj.stages.repository;

import ma.ensaj.stages.entity.ActiviteStage;
import ma.ensaj.stages.entity.Stage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActiviteStageRepository extends JpaRepository<ActiviteStage, Long> {

    List<ActiviteStage> findByStageOrderByDateDesc(Stage stage);
}