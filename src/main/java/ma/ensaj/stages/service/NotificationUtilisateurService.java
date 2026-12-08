package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.NotificationUtilisateur;
import ma.ensaj.stages.entity.Utilisateur;
import ma.ensaj.stages.repository.NotificationUtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationUtilisateurService {

    private final NotificationUtilisateurRepository notificationRepository;

    @Transactional
    public void creer(Utilisateur destinataire, String message, String lien) {
        NotificationUtilisateur notification = new NotificationUtilisateur();
        notification.setDestinataire(destinataire);
        notification.setMessage(message);
        notification.setLien(lien);
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationUtilisateur> lister(String email) {
        return notificationRepository.findByDestinataireEmailOrderByDateCreationDesc(email);
    }

    @Transactional(readOnly = true)
    public long compterNonLues(String email) {
        return notificationRepository.countByDestinataireEmailAndLueFalse(email);
    }

    @Transactional
    public void marquerLue(String email, Long id) {
        NotificationUtilisateur notification = notificationRepository.findByIdAndDestinataireEmail(id, email)
                .orElseThrow(() -> new IllegalArgumentException("Notification introuvable"));
        notification.setLue(true);
    }
}
