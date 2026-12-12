package ma.ensaj.stages.repository;

import ma.ensaj.stages.entity.Role;
import ma.ensaj.stages.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(Role role);

    List<Utilisateur> findByRole(Role role);

    List<Utilisateur> findByRoleAndActifTrue(Role role);

    List<Utilisateur> findAllByOrderByDateInscriptionDesc();
}