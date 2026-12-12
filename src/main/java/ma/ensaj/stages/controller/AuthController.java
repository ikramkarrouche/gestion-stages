package ma.ensaj.stages.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.dto.InscriptionForm;
import ma.ensaj.stages.entity.Role;
import ma.ensaj.stages.service.UtilisateurService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UtilisateurService utilisateurService;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String choisirProfil() {
        return "auth/register-choice";
    }

    @GetMapping("/register/stagiaire")
    public String registerStagiaire(Model model) {
        return registerForm(Role.ETUDIANT, model);
    }

    @GetMapping("/register/entreprise")
    public String registerEntreprise(Model model) {
        return registerForm(Role.ENTREPRISE, model);
    }

    private String registerForm(Role role, Model model) {
        InscriptionForm form = new InscriptionForm();
        form.setRole(role);
        model.addAttribute("form", form);
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") InscriptionForm form,
                           BindingResult result,
                           RedirectAttributes redirectAttributes) {

        // Règles en plus des annotations du DTO
        if (!Objects.equals(form.getMotDePasse(), form.getConfirmation())) {
            result.rejectValue("confirmation", "different", "Les mots de passe ne correspondent pas");
        }
        if (form.getRole() != Role.ETUDIANT && form.getRole() != Role.ENTREPRISE) {
            result.rejectValue("role", "interdit", "Type de compte non autorisé");
        }
        if (form.getRole() == Role.ENTREPRISE
                && (form.getNomEntreprise() == null || form.getNomEntreprise().isBlank())) {
            result.rejectValue("nomEntreprise", "obligatoire", "Le nom de l'entreprise est obligatoire");
        }
        if (result.hasErrors()) {
            return "auth/register";   // on réaffiche le formulaire avec les erreurs
        }

        try {
            utilisateurService.inscrire(form);
        } catch (IllegalArgumentException e) {
            result.rejectValue("email", "existe", e.getMessage());
            return "auth/register";
        }

        redirectAttributes.addFlashAttribute("succes", "Compte créé ! Vous pouvez vous connecter.");
        return "redirect:/login";
    }
}