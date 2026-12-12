package ma.ensaj.stages.config;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.Utilisateur;
import ma.ensaj.stages.repository.UtilisateurRepository;
import ma.ensaj.stages.service.NotificationUtilisateurService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAdvice {

    private final UtilisateurRepository utilisateurRepository;
    private final NotificationUtilisateurService notificationService;

    // Exécutée avant chaque page : met l'utilisateur connecté dans le modèle
    @ModelAttribute("utilisateurConnecte")
    public Utilisateur utilisateurConnecte(Principal principal) {
        if (principal == null) {
            return null;   // personne n'est connecté (page login, inscription)
        }
        return utilisateurRepository.findByEmail(principal.getName()).orElse(null);
    }

    @ModelAttribute("currentUri")
    public String currentUri(HttpServletRequest request) {
        return request.getRequestURI();
    }

    @ModelAttribute("notificationsNonLues")
    public long notificationsNonLues(Principal principal) {
        return principal == null ? 0 : notificationService.compterNonLues(principal.getName());
    }
}