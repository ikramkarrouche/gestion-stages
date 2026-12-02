package ma.ensaj.stages.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.Stage;
import ma.ensaj.stages.service.SuiviStageService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/etudiant/stage")
@RequiredArgsConstructor
public class SuiviStageController {

    private final SuiviStageService suiviStageService;

    @GetMapping
    public String monStage(Principal principal, Model model) {
        Optional<Stage> stage = suiviStageService.stageDe(principal.getName());
        model.addAttribute("stage", stage.orElse(null));
        model.addAttribute("activites", stage.map(suiviStageService::activites).orElse(List.of()));
        model.addAttribute("aujourdhui", LocalDate.now());
        return "etudiant/stage";
    }

    @PostMapping("/activites")
    public String ajouterActivite(Principal principal,
                                  @RequestParam(value = "date", required = false)
                                  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                  @RequestParam("description") String description,
                                  RedirectAttributes ra) {
        try {
            suiviStageService.ajouterActivite(principal.getName(), date, description);
            ra.addFlashAttribute("succes", "Activité ajoutée");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/etudiant/stage";
    }

    @PostMapping("/rapport")
    public String deposerRapport(Principal principal,
                                 @RequestParam(value = "rapport", required = false) MultipartFile rapport,
                                 RedirectAttributes ra) {
        try {
            suiviStageService.deposerRapport(principal.getName(), rapport);
            ra.addFlashAttribute("succes", "Rapport déposé : votre encadrant pédagogique peut maintenant valider le stage");
        } catch (IllegalArgumentException | IllegalStateException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/etudiant/stage";
    }
}