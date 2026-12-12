package ma.ensaj.stages.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.service.NotificationUtilisateurService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationUtilisateurService notificationService;

    @GetMapping
    public String liste(Principal principal, Model model) {
        model.addAttribute("notifications", notificationService.lister(principal.getName()));
        return "notifications";
    }

    @PostMapping("/{id}/lue")
    public String marquerLue(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        try {
            notificationService.marquerLue(principal.getName(), id);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/notifications";
    }
}
