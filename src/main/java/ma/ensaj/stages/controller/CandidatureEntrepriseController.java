package ma.ensaj.stages.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.StatutCandidature;
import ma.ensaj.stages.service.OffreService;
import ma.ensaj.stages.service.RecrutementService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/entreprise")
@RequiredArgsConstructor
public class CandidatureEntrepriseController {

    private final RecrutementService recrutementService;
    private final OffreService offreService;

    @GetMapping("/offres/{id}/candidatures")
    public String candidatures(@PathVariable("id") Long offreId, Principal principal,
                               Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("offre", offreService.offreDe(principal.getName(), offreId));
            model.addAttribute("candidatures", recrutementService.candidaturesDeLOffre(principal.getName(), offreId));
            model.addAttribute("statuts", StatutCandidature.values());
            return "entreprise/candidatures";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/entreprise/offres";
        }
    }

    @PostMapping("/candidatures/{id}/statut")
    public String changerStatut(@PathVariable("id") Long candidatureId,
                                @RequestParam("statut") StatutCandidature statut,
                                @RequestParam("offreId") Long offreId,
                                Principal principal, RedirectAttributes ra) {
        try {
            recrutementService.changerStatut(principal.getName(), candidatureId, statut);
            ra.addFlashAttribute("succes", statut == StatutCandidature.ACCEPTEE
                    ? "Candidature acceptée : le stage a été créé"
                    : "Statut mis à jour");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/entreprise/offres/" + offreId + "/candidatures";
    }
}
