package ma.ensaj.stages.service;

import ma.ensaj.stages.entity.StatutCandidature;
import ma.ensaj.stages.entity.StatutStage;
import org.springframework.stereotype.Component;

// Utilisable dans les pages Thymeleaf : ${@statutHelper.libelle(c.statut)}
@Component("statutHelper")
public class StatutHelper {

    public String libelle(StatutCandidature statut) {
        if (statut == null) {
            return "";
        }
        return switch (statut) {
            case ENVOYEE -> "Envoyée";
            case EN_COURS_EXAMEN -> "En cours d'examen";
            case PRESELECTIONNEE -> "Présélectionnée";
            case ENTRETIEN_PLANIFIE -> "Entretien planifié";
            case ACCEPTEE -> "Acceptée";
            case REFUSEE -> "Refusée";
        };
    }

    public String couleur(StatutCandidature statut) {
        if (statut == null) {
            return "bg-secondary";
        }
        return switch (statut) {
            case ENVOYEE -> "bg-secondary";
            case EN_COURS_EXAMEN -> "bg-info text-dark";
            case PRESELECTIONNEE -> "bg-primary";
            case ENTRETIEN_PLANIFIE -> "bg-warning text-dark";
            case ACCEPTEE -> "bg-success";
            case REFUSEE -> "bg-danger";
        };
    }

    public String libelle(StatutStage statut) {
        if (statut == null) {
            return "";
        }
        return switch (statut) {
            case EN_COURS -> "En cours";
            case TERMINE -> "Terminé (rapport déposé)";
            case VALIDE -> "Validé";
        };
    }

    public String couleur(StatutStage statut) {
        if (statut == null) {
            return "bg-secondary";
        }
        return switch (statut) {
            case EN_COURS -> "bg-primary";
            case TERMINE -> "bg-info text-dark";
            case VALIDE -> "bg-success";
        };
    }
}