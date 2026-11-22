package ma.ensaj.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/etudiant")
public class EtudiantController {

    // Personne 3 : profil, recherche d'offres, candidatures
    // Personne 4 : la page /etudiant/stage peut aller dans un autre contrôleur (SuiviStageController)

    @GetMapping
    public String accueil() {
        return "etudiant/accueil";
    }
}