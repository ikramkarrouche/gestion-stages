package ma.ensaj.stages.repository;

import ma.ensaj.stages.entity.Categorie;
import ma.ensaj.stages.entity.Entreprise;
import ma.ensaj.stages.entity.ModeTravail;
import ma.ensaj.stages.entity.OffreStage;
import ma.ensaj.stages.entity.TypeStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OffreStageRepository extends JpaRepository<OffreStage, Long> {

    // --- Méthodes de la personne 1 (ne pas supprimer) ---
    List<OffreStage> findByEntrepriseOrderByDatePublicationDesc(Entreprise entreprise);

    List<OffreStage> findAllByOrderByDatePublicationDesc();

    boolean existsByCategorie(Categorie categorie);

    long countByActive(boolean active);

    // --- Personne 3 : recherche multicritère ---
    @Query("""
            SELECT o FROM OffreStage o
            JOIN o.entreprise e
            LEFT JOIN o.categorie c
            WHERE o.active = true
              AND e.validee = true
              AND (:motCle IS NULL
                   OR LOWER(o.titre) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(o.description) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(o.competencesRequises) LIKE LOWER(CONCAT('%', :motCle, '%')))
              AND (:categorieId IS NULL OR c.id = :categorieId)
              AND (:localisation IS NULL OR LOWER(o.localisation) LIKE LOWER(CONCAT('%', :localisation, '%')))
              AND (:dureeMax IS NULL OR o.dureeMois <= :dureeMax)
              AND (:nomEntreprise IS NULL OR LOWER(e.nomEntreprise) LIKE LOWER(CONCAT('%', :nomEntreprise, '%')))
              AND (:type IS NULL OR o.type = :type)
              AND (:modeTravail IS NULL OR o.modeTravail = :modeTravail)
              AND (:niveauEtudes IS NULL OR LOWER(o.niveauEtudes) = LOWER(:niveauEtudes))
            ORDER BY o.datePublication DESC
            """)
    List<OffreStage> rechercher(@Param("motCle") String motCle,
                                @Param("categorieId") Long categorieId,
                                @Param("localisation") String localisation,
                                @Param("dureeMax") Integer dureeMax,
                                @Param("nomEntreprise") String nomEntreprise,
                                @Param("type") TypeStage type,
                                @Param("modeTravail") ModeTravail modeTravail,
                                @Param("niveauEtudes") String niveauEtudes);
}