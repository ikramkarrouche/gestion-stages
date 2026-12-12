package ma.ensaj.stages.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.service.FavoriOffreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/etudiant/favoris")
@RequiredArgsConstructor
public class FavorisEtudiantController {

    private final FavoriOffreService favoriOffreService;

    @GetMapping
    public String liste(Principal principal, Model model) {
        model.addAttribute("offres", favoriOffreService.offresFavoris(principal.getName()));
        model.addAttribute("favoris", favoriOffreService.identifiantsFavoris(principal.getName()));
        model.addAttribute("sourceFavoris", true);
        return "etudiant/favoris";
    }

    @PostMapping("/{offreId}")
    public String basculer(@PathVariable Long offreId,
                           @RequestParam(defaultValue = "offres") String retour,
                           Principal principal, RedirectAttributes redirectAttributes) {
        String destination = "favoris".equals(retour)
                ? "redirect:/etudiant/favoris"
                : "redirect:/etudiant/offres";
        try {
            boolean ajoute = favoriOffreService.basculer(principal.getName(), offreId);
            redirectAttributes.addFlashAttribute("succes",
                    ajoute ? "Offre ajoutée à vos favoris" : "Offre retirée de vos favoris");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
        }
        return destination;
    }
}
