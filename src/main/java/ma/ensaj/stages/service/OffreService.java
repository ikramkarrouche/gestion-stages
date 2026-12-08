package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.dto.OffreForm;
import ma.ensaj.stages.entity.Entreprise;
import ma.ensaj.stages.entity.OffreStage;
import ma.ensaj.stages.repository.CandidatureRepository;
import ma.ensaj.stages.repository.CategorieRepository;
import ma.ensaj.stages.repository.EntrepriseRepository;
import ma.ensaj.stages.repository.OffreStageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OffreService {

    private final OffreStageRepository offreStageRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final CategorieRepository categorieRepository;
    private final CandidatureRepository candidatureRepository;

    public Entreprise entrepriseDe(String email) {
        return entrepriseRepository.findByUtilisateurEmail(email)
                .orElseThrow(() -> new IllegalStateException("Entreprise introuvable pour " + email));
    }

    public List<OffreStage> offresDe(String email) {
        return offreStageRepository.findByEntrepriseOrderByDatePublicationDesc(entrepriseDe(email));
    }

    // Renvoie l'offre seulement si elle appartient à l'entreprise connectée
    public OffreStage offreDe(String email, Long id) {
        OffreStage offre = offreStageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Offre introuvable"));
        if (!offre.getEntreprise().getUtilisateur().getEmail().equals(email)) {
            throw new IllegalArgumentException("Cette offre ne vous appartient pas");
        }
        return offre;
    }

    @Transactional
    public OffreStage creer(String email, OffreForm form) {
        Entreprise entreprise = entrepriseDe(email);
        if (!entreprise.isValidee()) {
            throw new IllegalArgumentException("Votre entreprise n'est pas encore validée par l'administrateur : vous ne pouvez pas publier d'offre.");
        }
        OffreStage offre = new OffreStage();
        offre.setEntreprise(entreprise);
        offre.setDatePublication(LocalDateTime.now());
        offre.setActive(true);
        remplir(offre, form);
        return offreStageRepository.save(offre);
    }

    @Transactional
    public void modifier(String email, Long id, OffreForm form) {
        OffreStage offre = offreDe(email, id);
        remplir(offre, form);
        offreStageRepository.save(offre);
    }

    // Renvoie le message à afficher
    @Transactional
    public String supprimer(String email, Long id) {
        OffreStage offre = offreDe(email, id);
        if (candidatureRepository.existsByOffre(offre)) {
            offre.setActive(false);
            offreStageRepository.save(offre);
            return "Cette offre a déjà reçu des candidatures : elle a été retirée (masquée aux étudiants) au lieu d'être supprimée.";
        }
        offreStageRepository.delete(offre);
        return "Offre supprimée";
    }

    // Pour pré-remplir le formulaire de modification
    public OffreForm versFormulaire(OffreStage offre) {
        OffreForm form = new OffreForm();
        form.setTitre(offre.getTitre());
        form.setDescription(offre.getDescription());
        form.setCompetencesRequises(offre.getCompetencesRequises());
        form.setDureeMois(offre.getDureeMois());
        form.setDateDebut(offre.getDateDebut());
        form.setLocalisation(offre.getLocalisation());
        form.setRemuneration(offre.getRemuneration());
        form.setType(offre.getType());
        form.setModeTravail(offre.getModeTravail() != null ? offre.getModeTravail() : ma.ensaj.stages.entity.ModeTravail.SUR_SITE);
        form.setNiveauEtudes(offre.getNiveauEtudes());
        form.setCategorieId(offre.getCategorie() != null ? offre.getCategorie().getId() : null);
        return form;
    }

    private void remplir(OffreStage offre, OffreForm form) {
        offre.setTitre(form.getTitre().trim());
        offre.setDescription(form.getDescription().trim());
        offre.setCompetencesRequises(form.getCompetencesRequises());
        offre.setDureeMois(form.getDureeMois());
        offre.setDateDebut(form.getDateDebut());
        offre.setLocalisation(form.getLocalisation().trim());
        offre.setRemuneration(form.getRemuneration());
        offre.setType(form.getType());
        offre.setModeTravail(form.getModeTravail());
        offre.setNiveauEtudes(form.getNiveauEtudes());
        offre.setCategorie(form.getCategorieId() == null ? null
                : categorieRepository.findById(form.getCategorieId()).orElse(null));
    }
}