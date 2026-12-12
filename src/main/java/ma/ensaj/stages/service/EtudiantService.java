package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.Competence;
import ma.ensaj.stages.dto.ProfilEtudiantForm;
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
    public void mettreAJourProfil(String email, ProfilEtudiantForm form,
                                  MultipartFile photo, MultipartFile cv) {
        if (form.getNom() == null || form.getNom().isBlank()
                || form.getPrenom() == null || form.getPrenom().isBlank()) {
            throw new IllegalArgumentException("Le nom et le prénom sont obligatoires");
        }
        if (form.getDescription() != null && form.getDescription().length() > 1200) {
            throw new IllegalArgumentException("La description ne doit pas dépasser 1200 caractères");
        }
        ProfilEtudiant profil = profilDe(email);

        Utilisateur u = profil.getUtilisateur();
        u.setNom(form.getNom().trim());
        u.setPrenom(form.getPrenom().trim());
        u.setTelephone(form.getTelephone());
        utilisateurRepository.save(u);

        profil.setFormation(form.getFormation());
        profil.setNiveauEtudes(form.getNiveauEtudes());
        profil.setEtablissement(form.getEtablissement());
        profil.setSpecialite(form.getSpecialite());
        profil.setDescription(form.getDescription());
        profil.setVille(form.getVille());
        profil.setMobilite(form.isMobilite());
        profil.setDisponibilite(form.getDisponibilite());
        profil.setTypeStageRecherche(form.getTypeStageRecherche());
        profil.setVisibleAuxEntreprises(form.isVisibleAuxEntreprises());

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