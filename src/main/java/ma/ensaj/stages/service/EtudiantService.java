package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.Competence;
import ma.ensaj.stages.entity.ProfilEtudiant;
import ma.ensaj.stages.entity.Utilisateur;
import ma.ensaj.stages.repository.CompetenceRepository;
import ma.ensaj.stages.repository.ProfilEtudiantRepository;
import ma.ensaj.stages.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class EtudiantService {

    private final ProfilEtudiantRepository profilEtudiantRepository;
    private final CompetenceRepository competenceRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final FileStorageService fileStorageService;

    public ProfilEtudiant profilDe(String email) {
        return profilEtudiantRepository.findByUtilisateurEmail(email)
                .orElseThrow(() -> new IllegalStateException("Profil étudiant introuvable pour " + email));
    }

    @Transactional
    public void mettreAJourProfil(String email, String nom, String prenom, String telephone,
                                  String formation, String niveauEtudes,
                                  MultipartFile photo, MultipartFile cv) {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prénom sont obligatoires");
        }
        ProfilEtudiant profil = profilDe(email);

        Utilisateur u = profil.getUtilisateur();
        u.setNom(nom.trim());
        u.setPrenom(prenom.trim());
        u.setTelephone(telephone);
        utilisateurRepository.save(u);

        profil.setFormation(formation);
        profil.setNiveauEtudes(niveauEtudes);

        // Les fichiers ne sont remplacés que si l'étudiant en a choisi un nouveau
        String cheminPhoto = fileStorageService.enregistrer(photo, "photos", ".jpg", ".jpeg", ".png");
        if (cheminPhoto != null) {
            profil.setPhoto(cheminPhoto);
        }
        String cheminCv = fileStorageService.enregistrer(cv, "cv", ".pdf");
        if (cheminCv != null) {
            profil.setCv(cheminCv);
        }
        profilEtudiantRepository.save(profil);
    }

    @Transactional
    public void ajouterCompetence(String email, String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la compétence est obligatoire");
        }
        String nomPropre = nom.trim();
        ProfilEtudiant profil = profilDe(email);
        // On réutilise la compétence si elle existe déjà (ex : "java" = "Java")
        Competence competence = competenceRepository.findByNomIgnoreCase(nomPropre)
                .orElseGet(() -> competenceRepository.save(new Competence(nomPropre)));
        profil.getCompetences().add(competence);
        profilEtudiantRepository.save(profil);
    }

    @Transactional
    public void retirerCompetence(String email, Long competenceId) {
        ProfilEtudiant profil = profilDe(email);
        profil.getCompetences().removeIf(c -> c.getId().equals(competenceId));
        profilEtudiantRepository.save(profil);
    }
}