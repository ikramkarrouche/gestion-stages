package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.*;
import ma.ensaj.stages.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UtilisateurRepository utilisateurRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final CategorieRepository categorieRepository;
    private final OffreStageRepository offreStageRepository;
    private final CandidatureRepository candidatureRepository;
    private final StageRepository stageRepository;
    private final UtilisateurService utilisateurService;
    private final NotificationUtilisateurService notificationService;

    // ================= Statistiques =================

    public Map<String, Long> statistiquesGenerales() {
        Map<String, Long> stats = new LinkedHashMap<>();   // garde l'ordre d'insertion
        stats.put("Étudiants", utilisateurRepository.countByRole(Role.ETUDIANT));
        stats.put("Entreprises", entrepriseRepository.count());
        stats.put("Entreprises en attente", entrepriseRepository.countByValidee(false));
        stats.put("Offres publiées", offreStageRepository.countByActive(true));
        stats.put("Candidatures", candidatureRepository.count());
        stats.put("Stages en cours", stageRepository.countByStatut(StatutStage.EN_COURS));
        stats.put("Stages validés", stageRepository.countByStatut(StatutStage.VALIDE));
        return stats;
    }

    public Map<String, Long> candidaturesParStatut() {
        Map<String, Long> resultat = new LinkedHashMap<>();
        for (StatutCandidature statut : StatutCandidature.values()) {
            resultat.put(libelle(statut), candidatureRepository.countByStatut(statut));
        }
        return resultat;
    }

    public static String libelle(StatutCandidature statut) {
        return switch (statut) {
            case ENVOYEE -> "Envoyée";
            case EN_COURS_EXAMEN -> "En cours d'examen";
            case PRESELECTIONNEE -> "Présélectionnée";
            case ENTRETIEN_PLANIFIE -> "Entretien planifié";
            case ACCEPTEE -> "Acceptée";
            case REFUSEE -> "Refusée";
        };
    }

    // ================= Utilisateurs =================

    public List<Utilisateur> tousLesUtilisateurs() {
        return utilisateurRepository.findAllByOrderByDateInscriptionDesc();
    }

    @Transactional
    public void basculerActif(Long id, String emailAdminConnecte) {
        Utilisateur u = trouverUtilisateur(id);
        if (u.getEmail().equals(emailAdminConnecte)) {
            throw new IllegalArgumentException("Vous ne pouvez pas désactiver votre propre compte");
        }
        u.setActif(!u.isActif());
        utilisateurRepository.save(u);
    }

    @Transactional
    public void changerRole(Long id, Role nouveauRole, String emailAdminConnecte) {
        Utilisateur u = trouverUtilisateur(id);
        if (u.getEmail().equals(emailAdminConnecte)) {
            throw new IllegalArgumentException("Vous ne pouvez pas changer votre propre rôle");
        }
        u.setRole(nouveauRole);
        utilisateurRepository.save(u);
        utilisateurService.assurerProfil(u, null);   // crée le profil si le nouveau rôle en a besoin
    }

    @Transactional
    public void creerCompteInterne(String nom, String prenom, String email, String motDePasse, Role role) {
        if (role != Role.ADMIN && role != Role.RESPONSABLE) {
            throw new IllegalArgumentException("Ici, on crée seulement des comptes admin ou responsable");
        }
        utilisateurService.creerCompte(nom, prenom, email, motDePasse, null, role, null);
    }

    private Utilisateur trouverUtilisateur(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
    }

    // ================= Entreprises =================

    public List<Entreprise> toutesLesEntreprises() {
        return entrepriseRepository.findAllByOrderByValideeAscNomEntrepriseAsc();
    }

    @Transactional
    public void changerValidation(Long id, boolean validee) {
        Entreprise e = entrepriseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Entreprise introuvable"));
        boolean changement = e.isValidee() != validee;
        e.setValidee(validee);
        entrepriseRepository.save(e);
        if (changement) {
            notificationService.creer(e.getUtilisateur(),
                    validee
                            ? "Votre entreprise a été validée. Vous pouvez maintenant publier des offres."
                            : "La validation de votre entreprise a été retirée. Contactez l'administrateur pour plus d'informations.",
                    "/entreprise");
        }
    }

    // ================= Catégories =================

    public List<Categorie> toutesLesCategories() {
        return categorieRepository.findAllByOrderByNomAsc();
    }

    @Transactional
    public void ajouterCategorie(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        if (categorieRepository.existsByNomIgnoreCase(nom.trim())) {
            throw new IllegalArgumentException("Cette catégorie existe déjà");
        }
        categorieRepository.save(new Categorie(nom.trim()));
    }

    @Transactional
    public void renommerCategorie(Long id, String nom) {
        Categorie c = trouverCategorie(id);
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        if (!c.getNom().equalsIgnoreCase(nom.trim()) && categorieRepository.existsByNomIgnoreCase(nom.trim())) {
            throw new IllegalArgumentException("Cette catégorie existe déjà");
        }
        c.setNom(nom.trim());
        categorieRepository.save(c);
    }

    @Transactional
    public void supprimerCategorie(Long id) {
        Categorie c = trouverCategorie(id);
        if (offreStageRepository.existsByCategorie(c)) {
            throw new IllegalArgumentException("Impossible : des offres utilisent cette catégorie");
        }
        categorieRepository.delete(c);
    }

    private Categorie trouverCategorie(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Catégorie introuvable"));
    }

    // ================= Offres =================

    public List<OffreStage> toutesLesOffres() {
        return offreStageRepository.findAllByOrderByDatePublicationDesc();
    }

    @Transactional
    public void basculerVisibiliteOffre(Long id) {
        OffreStage o = trouverOffre(id);
        o.setActive(!o.isActive());
        offreStageRepository.save(o);
    }

    @Transactional
    public void supprimerOffre(Long id) {
        OffreStage o = trouverOffre(id);
        if (candidatureRepository.existsByOffre(o)) {
            throw new IllegalArgumentException("Cette offre a des candidatures : masquez-la plutôt que de la supprimer");
        }
        offreStageRepository.delete(o);
    }

    private OffreStage trouverOffre(Long id) {
        return offreStageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Offre introuvable"));
    }
}