package ma.ensaj.stages.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.Stage;
import ma.ensaj.stages.entity.StatutStage;
import ma.ensaj.stages.service.StageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/responsable")
@RequiredArgsConstructor
public class ResponsableController {

    private final StageService stageService;

    @GetMapping
    public String accueil() {
        return "responsable/accueil";
    }

    @GetMapping("/stages")
    public String stages(@RequestParam(value = "statut", required = false) StatutStage statut, Model model) {
        model.addAttribute("stages", stageService.stages(statut));
        model.addAttribute("statutChoisi", statut);
        model.addAttribute("statuts", StatutStage.values());
        return "responsable/stages";
    }

    @GetMapping("/stages/{id}")
    public String detail(@PathVariable("id") Long id, Model model, RedirectAttributes ra) {
        try {
            Stage stage = stageService.stage(id);
            model.addAttribute("stage", stage);
            model.addAttribute("activites", stageService.activites(stage));
            return "responsable/stage-detail";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/responsable/stages";
        }
    }

    @PostMapping("/stages/{id}/prendre-en-charge")
    public String prendreEnCharge(@PathVariable("id") Long id, Principal principal, RedirectAttributes ra) {
        try {
            stageService.prendreEnCharge(id, principal.getName());
            ra.addFlashAttribute("succes", "Vous êtes maintenant l'encadrant pédagogique de ce stage");
        } catch (IllegalArgumentException | IllegalStateException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/responsable/stages/" + id;
    }

    @PostMapping("/stages/{id}/valider")
    public String valider(@PathVariable("id") Long id, Principal principal, RedirectAttributes ra) {
        try {
            stageService.valider(id, principal.getName());
            ra.addFlashAttribute("succes", "Stage validé");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/responsable/stages/" + id;
    }
}