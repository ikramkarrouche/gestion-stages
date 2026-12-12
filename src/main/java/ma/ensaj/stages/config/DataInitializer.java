package ma.ensaj.stages.config;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.Categorie;
import ma.ensaj.stages.entity.Role;
import ma.ensaj.stages.entity.Utilisateur;
import ma.ensaj.stages.repository.CategorieRepository;
import ma.ensaj.stages.repository.EntrepriseRepository;
import ma.ensaj.stages.repository.UtilisateurRepository;
import ma.ensaj.stages.service.UtilisateurService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final CategorieRepository categorieRepository;
    private final UtilisateurService utilisateurService;

    // S'exécute une fois, juste après le démarrage de l'application
    @Override
    public void run(String... args) {
        creerSiAbsent("Admin", "Plateforme", "admin@stagehub.ma", "admin123", Role.ADMIN, null);
        creerSiAbsent("Alaoui", "Karim", "responsable@stagehub.ma", "resp123", Role.RESPONSABLE, null);
        creerSiAbsent("Benali", "Sara", "etudiant@stagehub.ma", "etud123", Role.ETUDIANT, null);

        Utilisateur entreprise = creerSiAbsent("Tazi", "Youssef", "entreprise@stagehub.ma", "entr123",
                Role.ENTREPRISE, "TechMaroc");
        if (entreprise != null) {
            // L'entreprise de test est déjà validée pour que P2 puisse publier tout de suite
            entrepriseRepository.findByUtilisateur(entreprise).ifPresent(e -> {
                e.setValidee(true);
                e.setSecteur("Informatique");
                e.setAdresse("Casablanca");
                entrepriseRepository.save(e);
            });
        }

        if (categorieRepository.count() == 0) {
            List.of("Développement web", "Développement mobile", "Réseaux et télécoms",
                    "Cybersécurité", "Data et IA", "Systèmes embarqués", "Cloud et DevOps")
                .forEach(nom -> categorieRepository.save(new Categorie(nom)));
        }
    }

    private Utilisateur creerSiAbsent(String nom, String prenom, String email, String motDePasse,
                                      Role role, String nomEntreprise) {
        if (utilisateurRepository.existsByEmail(email)) {
            return null;   // déjà créé lors d'un lancement précédent
        }
        return utilisateurService.creerCompte(nom, prenom, email, motDePasse, null, role, nomEntreprise);
    }
}