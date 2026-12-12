package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.dto.InscriptionForm;
import ma.ensaj.stages.entity.Entreprise;
import ma.ensaj.stages.entity.ProfilEtudiant;
import ma.ensaj.stages.entity.Role;
import ma.ensaj.stages.entity.Utilisateur;
import ma.ensaj.stages.repository.EntrepriseRepository;
import ma.ensaj.stages.repository.ProfilEtudiantRepository;
import ma.ensaj.stages.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final ProfilEtudiantRepository profilEtudiantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationUtilisateurService notificationService;

    @Transactional
    public Utilisateur inscrire(InscriptionForm form) {
        return creerCompte(form.getNom(), form.getPrenom(), form.getEmail(), form.getMotDePasse(),
                form.getTelephone(), form.getRole(), form.getNomEntreprise());
    }

    @Transactional
    public Utilisateur creerCompte(String nom, String prenom, String email, String motDePasse,
                                   String telephone, Role role, String nomEntreprise) {
        String emailNormalise = email.trim().toLowerCase();
        if (utilisateurRepository.existsByEmail(emailNormalise)) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }
        Utilisateur u = new Utilisateur();
        u.setNom(nom);
        u.setPrenom(prenom);
        u.setEmail(emailNormalise);
        u.setMotDePasse(passwordEncoder.encode(motDePasse));   // chiffrement BCrypt
        u.setTelephone(telephone);
        u.setRole(role);
        u = utilisateurRepository.save(u);

        assurerProfil(u, nomEntreprise);
        if (role == Role.ENTREPRISE) {
            String nomEntrepriseAffiche = nomEntreprise != null && !nomEntreprise.isBlank()
                    ? nomEntreprise : nom;
            notificationService.creerPourRole(Role.ADMIN,
                    "Une nouvelle entreprise (« " + nomEntrepriseAffiche + " ») attend votre validation.",
                    "/admin/entreprises");
        }
        return u;
    }

    // Crée le profil étudiant ou la fiche entreprise s'ils n'existent pas encore
    @Transactional
    public void assurerProfil(Utilisateur u, String nomEntreprise) {
        if (u.getRole() == Role.ETUDIANT && profilEtudiantRepository.findByUtilisateur(u).isEmpty()) {
            ProfilEtudiant profil = new ProfilEtudiant();
            profil.setUtilisateur(u);
            profilEtudiantRepository.save(profil);
        }
        if (u.getRole() == Role.ENTREPRISE && entrepriseRepository.findByUtilisateur(u).isEmpty()) {
            Entreprise e = new Entreprise();
            e.setUtilisateur(u);
            e.setNomEntreprise(nomEntreprise != null && !nomEntreprise.isBlank() ? nomEntreprise : u.getNom());
            e.setValidee(false);   // l'admin doit valider avant toute publication
            entrepriseRepository.save(e);
        }
    }
}