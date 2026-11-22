package ma.ensaj.stages.repository;

import ma.ensaj.stages.entity.ProfilEtudiant;
import ma.ensaj.stages.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfilEtudiantRepository extends JpaRepository<ProfilEtudiant, Long> {

    Optional<ProfilEtudiant> findByUtilisateur(Utilisateur utilisateur);

    Optional<ProfilEtudiant> findByUtilisateurEmail(String email);
}