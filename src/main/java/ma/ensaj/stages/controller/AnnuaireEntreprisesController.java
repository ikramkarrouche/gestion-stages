package ma.ensaj.stages.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.service.AnnuaireService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class AnnuaireEntreprisesController {

    private final AnnuaireService annuaireService;

    @GetMapping("/entreprises")
    public String entreprises(@RequestParam(required = false) String motCle,
                              @RequestParam(required = false) String secteur,
                              @RequestParam(defaultValue = "false") boolean recrute,
                              Model model) {
        model.addAttribute("entreprises", annuaireService.rechercherEntreprises(motCle, secteur, recrute));
        model.addAttribute("secteurs", annuaireService.secteursEntreprises());
        model.addAttribute("motCle", motCle);
        model.addAttribute("secteur", secteur);
        model.addAttribute("recrute", recrute);
        return "annuaire/entreprises";
    }
}
