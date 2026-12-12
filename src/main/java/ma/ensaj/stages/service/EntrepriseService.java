package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.Entreprise;
import ma.ensaj.stages.entity.Utilisateur;
import ma.ensaj.stages.repository.EntrepriseRepository;
import ma.ensaj.stages.repository.OffreStageRepository;
import ma.ensaj.stages.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final OffreStageRepository offreStageRepository;
    private final FileStorageService fileStorageService;

    public Entreprise entrepriseDe(String email) {
        return entrepriseRepository.findByUtilisateurEmail(email)
                .orElseThrow(() -> new IllegalStateException("Entreprise introuvable pour " + email));
    }

    public int nombreOffres(String email) {
        return offreStageRepository.findByEntrepriseOrderByDatePublicationDesc(entrepriseDe(email)).size();
    }

    @Transactional
    public void mettreAJourProfil(String email, String nomEntreprise, String description, String adresse,
                                  String secteur, String siteWeb, String telephone, MultipartFile logo) {
        if (nomEntreprise == null || nomEntreprise.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'entreprise est obligatoire");
        }
        if (description != null && description.length() > 2000) {
            throw new IllegalArgumentException("La description ne doit pas dépasser 2000 caractères");
        }
        Entreprise entreprise = entrepriseDe(email);
        entreprise.setNomEntreprise(nomEntreprise.trim());
        entreprise.setDescription(description);
        entreprise.setAdresse(adresse);
        entreprise.setSecteur(secteur);
        entreprise.setSiteWeb(siteWeb);

        // Le logo n'est remplacé que si un nouveau fichier a été choisi
        String cheminLogo = fileStorageService.enregistrer(logo, "logos", ".jpg", ".jpeg", ".png");
        if (cheminLogo != null) {
            entreprise.setLogo(cheminLogo);
        }
        entrepriseRepository.save(entreprise);

        Utilisateur contact = entreprise.getUtilisateur();
        contact.setTelephone(telephone);
        utilisateurRepository.save(contact);
    }
}