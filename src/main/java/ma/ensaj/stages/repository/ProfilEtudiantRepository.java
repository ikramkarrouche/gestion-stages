package ma.ensaj.stages.repository;

import ma.ensaj.stages.entity.ProfilEtudiant;
import ma.ensaj.stages.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProfilEtudiantRepository extends JpaRepository<ProfilEtudiant, Long> {

    Optional<ProfilEtudiant> findByUtilisateur(Utilisateur utilisateur);

    Optional<ProfilEtudiant> findByUtilisateurEmail(String email);

    @Query("""
            SELECT DISTINCT p FROM ProfilEtudiant p
            JOIN FETCH p.utilisateur u
            LEFT JOIN FETCH p.competences c
            WHERE p.visibleAuxEntreprises = true
              AND (:motCle IS NULL
                   OR LOWER(CONCAT(COALESCE(u.prenom, ''), ' ', COALESCE(u.nom, ''))) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(COALESCE(p.formation, '')) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(COALESCE(p.specialite, '')) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(COALESCE(p.etablissement, '')) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(COALESCE(c.nom, '')) LIKE LOWER(CONCAT('%', :motCle, '%')))
              AND (:domaine IS NULL
                   OR LOWER(COALESCE(p.specialite, '')) LIKE LOWER(CONCAT('%', :domaine, '%'))
                   OR LOWER(COALESCE(p.formation, '')) LIKE LOWER(CONCAT('%', :domaine, '%')))
              AND (:ville IS NULL OR LOWER(COALESCE(p.ville, '')) LIKE LOWER(CONCAT('%', :ville, '%')))
              AND (:niveauEtudes IS NULL OR p.niveauEtudes = :niveauEtudes)
            ORDER BY u.nom, u.prenom
            """)
    List<ProfilEtudiant> rechercherVisibles(@Param("motCle") String motCle,
                                            @Param("domaine") String domaine,
                                            @Param("ville") String ville,
                                            @Param("niveauEtudes") String niveauEtudes);
}