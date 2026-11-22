package ma.ensaj.stages.repository;

import ma.ensaj.stages.entity.Categorie;
import ma.ensaj.stages.entity.Entreprise;
import ma.ensaj.stages.entity.OffreStage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OffreStageRepository extends JpaRepository<OffreStage, Long> {

    List<OffreStage> findByEntrepriseOrderByDatePublicationDesc(Entreprise entreprise);

    List<OffreStage> findAllByOrderByDatePublicationDesc();

    boolean existsByCategorie(Categorie categorie);

    long countByActive(boolean active);
}