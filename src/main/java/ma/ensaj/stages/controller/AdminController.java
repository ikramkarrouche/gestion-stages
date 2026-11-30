package ma.ensaj.stages.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.Role;
import ma.ensaj.stages.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ---------- Tableau de bord ----------

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("stats", adminService.statistiquesGenerales());
        Map<String, Long> parStatut = adminService.candidaturesParStatut();
        model.addAttribute("statutsLabels", new ArrayList<>(parStatut.keySet()));
        model.addAttribute("statutsValeurs", new ArrayList<>(parStatut.values()));
        return "admin/dashboard";
    }

    // ---------- Utilisateurs ----------

    @GetMapping("/utilisateurs")
    public String utilisateurs(Model model) {
        model.addAttribute("utilisateurs", adminService.tousLesUtilisateurs());
        model.addAttribute("roles", Role.values());
        return "admin/utilisateurs";
    }

    @PostMapping("/utilisateurs/{id}/actif")
    public String basculerActif(@PathVariable("id") Long id, Principal principal, RedirectAttributes ra) {
        try {
            adminService.basculerActif(id, principal.getName());
            ra.addFlashAttribute("succes", "Statut du compte modifié");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/utilisateurs/{id}/role")
    public String changerRole(@PathVariable("id") Long id, @RequestParam("role") Role role,
                              Principal principal, RedirectAttributes ra) {
        try {
            adminService.changerRole(id, role, principal.getName());
            ra.addFlashAttribute("succes", "Rôle modifié");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/utilisateurs/nouveau")
    public String creerCompte(@RequestParam("nom") String nom, @RequestParam("prenom") String prenom,
                              @RequestParam("email") String email, @RequestParam("motDePasse") String motDePasse,
                              @RequestParam("role") Role role, RedirectAttributes ra) {
        try {
            adminService.creerCompteInterne(nom, prenom, email, motDePasse, role);
            ra.addFlashAttribute("succes", "Compte créé pour " + email);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/utilisateurs";
    }

    // ---------- Entreprises ----------

    @GetMapping("/entreprises")
    public String entreprises(Model model) {
        model.addAttribute("entreprises", adminService.toutesLesEntreprises());
        return "admin/entreprises";
    }

    @PostMapping("/entreprises/{id}/valider")
    public String validerEntreprise(@PathVariable("id") Long id, RedirectAttributes ra) {
        adminService.changerValidation(id, true);
        ra.addFlashAttribute("succes", "Entreprise validée : elle peut maintenant publier des offres");
        return "redirect:/admin/entreprises";
    }

    @PostMapping("/entreprises/{id}/retirer")
    public String retirerValidation(@PathVariable("id") Long id, RedirectAttributes ra) {
        adminService.changerValidation(id, false);
        ra.addFlashAttribute("succes", "Validation retirée");
        return "redirect:/admin/entreprises";
    }

    // ---------- Catégories ----------

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("categories", adminService.toutesLesCategories());
        return "admin/categories";
    }

    @PostMapping("/categories")
    public String ajouterCategorie(@RequestParam("nom") String nom, RedirectAttributes ra) {
        try {
            adminService.ajouterCategorie(nom);
            ra.addFlashAttribute("succes", "Catégorie ajoutée");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/renommer")
    public String renommerCategorie(@PathVariable("id") Long id, @RequestParam("nom") String nom,
                                    RedirectAttributes ra) {
        try {
            adminService.renommerCategorie(id, nom);
            ra.addFlashAttribute("succes", "Catégorie renommée");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/supprimer")
    public String supprimerCategorie(@PathVariable("id") Long id, RedirectAttributes ra) {
        try {
            adminService.supprimerCategorie(id);
            ra.addFlashAttribute("succes", "Catégorie supprimée");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    // ---------- Offres ----------

    @GetMapping("/offres")
    public String offres(Model model) {
        model.addAttribute("offres", adminService.toutesLesOffres());
        return "admin/offres";
    }

    @PostMapping("/offres/{id}/visibilite")
    public String basculerOffre(@PathVariable("id") Long id, RedirectAttributes ra) {
        adminService.basculerVisibiliteOffre(id);
        ra.addFlashAttribute("succes", "Visibilité de l'offre modifiée");
        return "redirect:/admin/offres";
    }

    @PostMapping("/offres/{id}/supprimer")
    public String supprimerOffre(@PathVariable("id") Long id, RedirectAttributes ra) {
        try {
            adminService.supprimerOffre(id);
            ra.addFlashAttribute("succes", "Offre supprimée");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/offres";
    }
}