package ma.ensaj.stages.repository;

import ma.ensaj.stages.entity.Candidature;
import ma.ensaj.stages.entity.Stage;
import ma.ensaj.stages.entity.StatutStage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StageRepository extends JpaRepository<Stage, Long> {

    // --- Méthodes de la personne 1 (ne pas supprimer) ---
    Optional<Stage> findByCandidature(Candidature candidature);

    long countByStatut(StatutStage statut);

    // --- Personne 4 ---
    List<Stage> findAllByOrderByIdDesc();

    List<Stage> findByStatutOrderByIdDesc(StatutStage statut);

    // Le stage le plus récent d'un étudiant (candidature -> etudiant -> utilisateur -> email)
    Optional<Stage> findFirstByCandidature_Etudiant_Utilisateur_EmailOrderByIdDesc(String email);

    // Les stages d'une entreprise (candidature -> offre -> entreprise -> utilisateur -> email)
    List<Stage> findByCandidature_Offre_Entreprise_Utilisateur_EmailOrderByIdDesc(String email);
}