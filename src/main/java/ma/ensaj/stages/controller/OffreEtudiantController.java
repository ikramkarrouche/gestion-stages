package ma.ensaj.stages.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.ModeTravail;
import ma.ensaj.stages.entity.OffreStage;
import ma.ensaj.stages.entity.TypeStage;
import ma.ensaj.stages.repository.CategorieRepository;
import ma.ensaj.stages.repository.ProfilEtudiantRepository;
import ma.ensaj.stages.service.AnnuaireService;
import ma.ensaj.stages.service.FavoriOffreService;
import ma.ensaj.stages.service.OffreConsultationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/etudiant/offres")
@RequiredArgsConstructor
public class OffreEtudiantController {

    private final OffreConsultationService offreConsultationService;
    private final AnnuaireService annuaireService;
    private final FavoriOffreService favoriOffreService;
    private final CategorieRepository categorieRepository;
    private final ProfilEtudiantRepository profilEtudiantRepository;

    @GetMapping
    public String liste(@RequestParam(value = "motCle", required = false) String motCle,
                        @RequestParam(value = "categorieId", required = false) Long categorieId,
                        @RequestParam(value = "localisation", required = false) String localisation,
                        @RequestParam(value = "dureeMax", required = false) Integer dureeMax,
                        @RequestParam(value = "nomEntreprise", required = false) String nomEntreprise,
                        @RequestParam(value = "type", required = false) TypeStage type,
                        @RequestParam(value = "modeTravail", required = false) ModeTravail modeTravail,
                        @RequestParam(value = "niveauEtudes", required = false) String niveauEtudes,
                        Principal principal, Model model) {
        model.addAttribute("offres", offreConsultationService.rechercher(
                motCle, categorieId, localisation, dureeMax, nomEntreprise, type, modeTravail, niveauEtudes));
        model.addAttribute("categories", categorieRepository.findAllByOrderByNomAsc());
        model.addAttribute("types", TypeStage.values());
        model.addAttribute("modesTravail", ModeTravail.values());
        model.addAttribute("niveauxEtudes", new String[]{"Bac+2", "Bac+3", "Bac+4", "Bac+5", "Bac+6"});
        model.addAttribute("entreprisesEnRecrutement",
                annuaireService.rechercherEntreprises(null, null, true));
        model.addAttribute("favoris", favoriOffreService.identifiantsFavoris(principal.getName()));
        // On renvoie les critères pour les réafficher dans le formulaire
        model.addAttribute("motCle", motCle);
        model.addAttribute("categorieId", categorieId);
        model.addAttribute("localisation", localisation);
        model.addAttribute("dureeMax", dureeMax);
        model.addAttribute("nomEntreprise", nomEntreprise);
        model.addAttribute("type", type);
        model.addAttribute("modeTravail", modeTravail);
        model.addAttribute("niveauEtudes", niveauEtudes);
        return "etudiant/offres";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable("id") Long id, Principal principal, Model model, RedirectAttributes ra) {
        try {
            OffreStage offre = offreConsultationService.offreVisible(id);
            model.addAttribute("offre", offre);
            model.addAttribute("dejaPostule", offreConsultationService.aDejaPostule(principal.getName(), offre));
            model.addAttribute("profil", profilEtudiantRepository.findByUtilisateurEmail(principal.getName()).orElse(null));
            model.addAttribute("favoris", favoriOffreService.identifiantsFavoris(principal.getName()));
            model.addAttribute("sourceFavoris", false);
            return "etudiant/offre-detail";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/etudiant/offres";
        }
    }
}