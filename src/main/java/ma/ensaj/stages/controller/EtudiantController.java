package ma.ensaj.stages.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.service.EtudiantService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/etudiant")
@RequiredArgsConstructor
public class EtudiantController {

    private final EtudiantService etudiantService;

    @GetMapping
    public String accueil() {
        return "etudiant/accueil";
    }

    @GetMapping("/profil")
    public String profil(Principal principal, Model model) {
        model.addAttribute("profil", etudiantService.profilDe(principal.getName()));
        return "etudiant/profil";
    }

    @PostMapping("/profil")
    public String enregistrerProfil(Principal principal,
                                    @RequestParam("nom") String nom,
                                    @RequestParam("prenom") String prenom,
                                    @RequestParam(value = "telephone", required = false) String telephone,
                                    @RequestParam(value = "formation", required = false) String formation,
                                    @RequestParam(value = "niveauEtudes", required = false) String niveauEtudes,
                                    @RequestParam(value = "photo", required = false) MultipartFile photo,
                                    @RequestParam(value = "cv", required = false) MultipartFile cv,
                                    RedirectAttributes ra) {
        try {
            etudiantService.mettreAJourProfil(principal.getName(), nom, prenom, telephone,
                    formation, niveauEtudes, photo, cv);
            ra.addFlashAttribute("succes", "Profil enregistré");
        } catch (IllegalArgumentException | IllegalStateException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/etudiant/profil";
    }

    @PostMapping("/profil/competences")
    public String ajouterCompetence(Principal principal, @RequestParam("nom") String nom, RedirectAttributes ra) {
        try {
            etudiantService.ajouterCompetence(principal.getName(), nom);
            ra.addFlashAttribute("succes", "Compétence ajoutée");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/etudiant/profil";
    }

    @PostMapping("/profil/competences/{id}/supprimer")
    public String retirerCompetence(Principal principal, @PathVariable("id") Long id, RedirectAttributes ra) {
        etudiantService.retirerCompetence(principal.getName(), id);
        ra.addFlashAttribute("succes", "Compétence retirée");
        return "redirect:/etudiant/profil";
    }
}