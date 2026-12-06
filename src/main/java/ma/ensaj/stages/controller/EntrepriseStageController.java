package ma.ensaj.stages.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.service.StageService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;

@Controller
@RequestMapping("/entreprise/stages")
@RequiredArgsConstructor
public class EntrepriseStageController {

    private final StageService stageService;

    @GetMapping
    public String stagiaires(Principal principal, Model model) {
        model.addAttribute("stages", stageService.stagesDeLEntreprise(principal.getName()));
        return "entreprise/stages";
    }

    @PostMapping("/{id}")
    public String mettreAJour(@PathVariable("id") Long id, Principal principal,
                              @RequestParam(value = "encadrantEntreprise", required = false) String encadrantEntreprise,
                              @RequestParam(value = "dateDebut", required = false)
                              @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
                              @RequestParam(value = "dateFin", required = false)
                              @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
                              RedirectAttributes ra) {
        try {
            stageService.mettreAJourParEntreprise(principal.getName(), id, encadrantEntreprise, dateDebut, dateFin);
            ra.addFlashAttribute("succes", "Stage mis à jour");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/entreprise/stages";
    }
}