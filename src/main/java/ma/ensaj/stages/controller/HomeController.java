package ma.ensaj.stages.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String racine() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        for (GrantedAuthority autorite : authentication.getAuthorities()) {
            switch (autorite.getAuthority()) {
                case "ROLE_ADMIN":       return "redirect:/admin";
                case "ROLE_ENTREPRISE":  return "redirect:/entreprise";
                case "ROLE_ETUDIANT":    return "redirect:/etudiant";
                case "ROLE_RESPONSABLE": return "redirect:/responsable";
                default: break;
            }
        }
        return "redirect:/login";
    }
}
