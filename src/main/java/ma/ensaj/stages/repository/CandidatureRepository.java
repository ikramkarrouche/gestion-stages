package ma.ensaj.stages.repository;

import ma.ensaj.stages.entity.Candidature;
import ma.ensaj.stages.entity.OffreStage;
import ma.ensaj.stages.entity.ProfilEtudiant;
import ma.ensaj.stages.entity.StatutCandidature;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    List<Candidature> findByOffreOrderByDateCandidatureDesc(OffreStage offre);

    List<Candidature> findByEtudiantOrderByDateCandidatureDesc(ProfilEtudiant etudiant);

    boolean existsByEtudiantAndOffre(ProfilEtudiant etudiant, OffreStage offre);

    boolean existsByOffre(OffreStage offre);

    long countByStatut(StatutCandidature statut);
}