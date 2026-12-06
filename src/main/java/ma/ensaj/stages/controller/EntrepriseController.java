package ma.ensaj.stages.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.service.EntrepriseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/entreprise")
@RequiredArgsConstructor
public class EntrepriseController {

    private final EntrepriseService entrepriseService;

    @GetMapping
    public String accueil(Principal principal, Model model) {
        model.addAttribute("entreprise", entrepriseService.entrepriseDe(principal.getName()));
        model.addAttribute("nbOffres", entrepriseService.nombreOffres(principal.getName()));
        return "entreprise/accueil";
    }

    @GetMapping("/profil")
    public String profil(Principal principal, Model model) {
        model.addAttribute("entreprise", entrepriseService.entrepriseDe(principal.getName()));
        return "entreprise/profil";
    }

    @PostMapping("/profil")
    public String enregistrerProfil(Principal principal,
                                    @RequestParam("nomEntreprise") String nomEntreprise,
                                    @RequestParam(value = "description", required = false) String description,
                                    @RequestParam(value = "adresse", required = false) String adresse,
                                    @RequestParam(value = "secteur", required = false) String secteur,
                                    @RequestParam(value = "siteWeb", required = false) String siteWeb,
                                    @RequestParam(value = "telephone", required = false) String telephone,
                                    @RequestParam(value = "logo", required = false) MultipartFile logo,
                                    RedirectAttributes ra) {
        try {
            entrepriseService.mettreAJourProfil(principal.getName(), nomEntreprise, description, adresse,
                    secteur, siteWeb, telephone, logo);
            ra.addFlashAttribute("succes", "Profil enregistré");
        } catch (IllegalArgumentException | IllegalStateException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/entreprise/profil";
    }
}