package ma.ensaj.stages.repository;

import ma.ensaj.stages.entity.Entreprise;
import ma.ensaj.stages.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    Optional<Entreprise> findByUtilisateur(Utilisateur utilisateur);

    Optional<Entreprise> findByUtilisateurEmail(String email);

    List<Entreprise> findAllByOrderByValideeAscNomEntrepriseAsc();   // non validées en premier

    long countByValidee(boolean validee);

    @Query("""
            SELECT e.id AS id,
                   e.nomEntreprise AS nomEntreprise,
                   e.logo AS logo,
                   e.description AS description,
                   e.adresse AS adresse,
                   e.secteur AS secteur,
                   e.validee AS validee,
                   COUNT(o.id) AS offresActives
            FROM Entreprise e
            LEFT JOIN OffreStage o ON o.entreprise = e AND o.active = true
            WHERE e.validee = true
              AND (:motCle IS NULL
                   OR LOWER(e.nomEntreprise) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(COALESCE(e.description, '')) LIKE LOWER(CONCAT('%', :motCle, '%')))
              AND (:secteur IS NULL OR LOWER(COALESCE(e.secteur, '')) = LOWER(:secteur))
              AND (:recrute = false OR o.id IS NOT NULL)
            GROUP BY e.id, e.nomEntreprise, e.logo, e.description, e.adresse, e.secteur, e.validee
            ORDER BY e.nomEntreprise
            """)
    List<EntrepriseAnnuaireView> rechercherPourAnnuaire(@Param("motCle") String motCle,
                                                        @Param("secteur") String secteur,
                                                        @Param("recrute") boolean recrute);

    @Query("""
            SELECT DISTINCT e.secteur FROM Entreprise e
            WHERE e.validee = true AND e.secteur IS NOT NULL AND e.secteur <> ''
            ORDER BY e.secteur
            """)
    List<String> secteursValides();
}