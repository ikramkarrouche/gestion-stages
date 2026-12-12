package ma.ensaj.stages.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.dto.OffreForm;
import ma.ensaj.stages.entity.ModeTravail;
import ma.ensaj.stages.entity.TypeStage;
import ma.ensaj.stages.repository.CategorieRepository;
import ma.ensaj.stages.service.OffreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/entreprise/offres")
@RequiredArgsConstructor
public class OffreController {

    private final OffreService offreService;
    private final CategorieRepository categorieRepository;

    @GetMapping
    public String liste(Principal principal, Model model) {
        model.addAttribute("entreprise", offreService.entrepriseDe(principal.getName()));
        model.addAttribute("offres", offreService.offresDe(principal.getName()));
        return "entreprise/offres";
    }

    @GetMapping("/nouvelle")
    public String nouvelle(Principal principal, Model model, RedirectAttributes ra) {
        if (!offreService.entrepriseDe(principal.getName()).isValidee()) {
            ra.addFlashAttribute("erreur", "Votre entreprise doit être validée par l'administrateur avant de publier.");
            return "redirect:/entreprise/offres";
        }
        model.addAttribute("form", new OffreForm());
        preparerFormulaire(model, null);
        return "entreprise/offre-form";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("form") OffreForm form, BindingResult result,
                        Principal principal, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            preparerFormulaire(model, null);
            return "entreprise/offre-form";   // on réaffiche avec les erreurs
        }
        try {
            offreService.creer(principal.getName(), form);
            ra.addFlashAttribute("succes", "Offre publiée");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/entreprise/offres";
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable("id") Long id, Principal principal,
                                         Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("form", offreService.versFormulaire(offreService.offreDe(principal.getName(), id)));
            preparerFormulaire(model, id);
            return "entreprise/offre-form";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/entreprise/offres";
        }
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable("id") Long id, @Valid @ModelAttribute("form") OffreForm form,
                           BindingResult result, Principal principal, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            preparerFormulaire(model, id);
            return "entreprise/offre-form";
        }
        try {
            offreService.modifier(principal.getName(), id, form);
            ra.addFlashAttribute("succes", "Offre modifiée");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/entreprise/offres";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable("id") Long id, Principal principal, RedirectAttributes ra) {
        try {
            ra.addFlashAttribute("succes", offreService.supprimer(principal.getName(), id));
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/entreprise/offres";
    }

    private void preparerFormulaire(Model model, Long offreId) {
        model.addAttribute("categories", categorieRepository.findAllByOrderByNomAsc());
        model.addAttribute("types", TypeStage.values());
        model.addAttribute("modesTravail", ModeTravail.values());
        model.addAttribute("offreId", offreId);   // null = création, sinon modification
    }
}