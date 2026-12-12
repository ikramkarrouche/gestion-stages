package ma.ensaj.stages.repository;

import ma.ensaj.stages.entity.NotificationUtilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationUtilisateurRepository extends JpaRepository<NotificationUtilisateur, Long> {

    List<NotificationUtilisateur> findByDestinataireEmailOrderByDateCreationDesc(String email);

    long countByDestinataireEmailAndLueFalse(String email);

    Optional<NotificationUtilisateur> findByIdAndDestinataireEmail(Long id, String email);
}
