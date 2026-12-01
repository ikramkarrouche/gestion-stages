package ma.ensaj.stages.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.service.CandidatureService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/etudiant")
@RequiredArgsConstructor
public class CandidatureEtudiantController {

    private final CandidatureService candidatureService;

    @PostMapping("/offres/{id}/postuler")
    public String postuler(@PathVariable("id") Long offreId,
                           @RequestParam("lettreMotivation") String lettreMotivation,
                           @RequestParam(value = "cv", required = false) MultipartFile cv,
                           Principal principal, RedirectAttributes ra) {
        try {
            candidatureService.postuler(principal.getName(), offreId, lettreMotivation, cv);
            ra.addFlashAttribute("succes", "Candidature envoyée !");
            return "redirect:/etudiant/candidatures";
        } catch (IllegalArgumentException | IllegalStateException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/etudiant/offres/" + offreId;
        }
    }

    @GetMapping("/candidatures")
    public String mesCandidatures(Principal principal, Model model) {
        model.addAttribute("candidatures", candidatureService.candidaturesDe(principal.getName()));
        return "etudiant/candidatures";
    }
}