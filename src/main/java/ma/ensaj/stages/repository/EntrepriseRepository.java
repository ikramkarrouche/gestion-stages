package ma.ensaj.stages.repository;

import ma.ensaj.stages.entity.Entreprise;
import ma.ensaj.stages.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    Optional<Entreprise> findByUtilisateur(Utilisateur utilisateur);

    Optional<Entreprise> findByUtilisateurEmail(String email);

    List<Entreprise> findAllByOrderByValideeAscNomEntrepriseAsc();   // non validées en premier

    long countByValidee(boolean validee);
}