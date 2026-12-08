package ma.ensaj.stages.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.service.AnnuaireService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class AnnuaireStagiairesController {

    private static final List<String> DOMAINES = List.of(
            "Finance", "Marketing", "Informatique", "Ingénierie",
            "Gestion", "Logistique", "Commerce", "Ressources humaines");
    private static final List<String> NIVEAUX = List.of("Bac+2", "Bac+3", "Bac+4", "Bac+5");

    private final AnnuaireService annuaireService;

    @GetMapping("/entreprise/stagiaires")
    public String stagiaires(Principal principal,
                             @RequestParam(required = false) String motCle,
                             @RequestParam(required = false) String domaine,
                             @RequestParam(required = false) String ville,
                             @RequestParam(required = false) String niveauEtudes,
                             Model model) {
        boolean entrepriseValidee = annuaireService.entrepriseValidee(principal.getName());
        model.addAttribute("entrepriseValidee", entrepriseValidee);
        model.addAttribute("stagiaires", annuaireService.rechercherStagiaires(
                principal.getName(), motCle, domaine, ville, niveauEtudes));
        model.addAttribute("domaines", DOMAINES);
        model.addAttribute("niveaux", NIVEAUX);
        model.addAttribute("motCle", motCle);
        model.addAttribute("domaine", domaine);
        model.addAttribute("ville", ville);
        model.addAttribute("niveauEtudes", niveauEtudes);
        return "entreprise/stagiaires-annuaire";
    }
}
