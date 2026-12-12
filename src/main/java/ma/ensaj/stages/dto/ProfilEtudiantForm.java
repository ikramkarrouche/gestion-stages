package ma.ensaj.stages.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfilEtudiantForm {

    private String nom;
    private String prenom;
    private String telephone;
    private String formation;
    private String niveauEtudes;
    private String etablissement;
    private String specialite;
    private String description;
    private String ville;
    private boolean mobilite;
    private String disponibilite;
    private String typeStageRecherche;
    private boolean visibleAuxEntreprises;
}
