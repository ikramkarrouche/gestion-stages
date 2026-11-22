package ma.ensaj.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/entreprise")
public class EntrepriseController {

    // Personne 2 : ajoute ici les pages profil, offres et candidatures reçues

    @GetMapping
    public String accueil() {
        return "entreprise/accueil";
    }
}