package ma.ensaj.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/responsable")
public class ResponsableController {

    // Personne 4 : liste des stages, prise en charge, validation

    @GetMapping
    public String accueil() {
        return "responsable/accueil";
    }
}