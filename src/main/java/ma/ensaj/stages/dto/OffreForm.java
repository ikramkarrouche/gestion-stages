package ma.ensaj.stages.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import ma.ensaj.stages.entity.ModeTravail;
import ma.ensaj.stages.entity.TypeStage;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class OffreForm {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 255, message = "255 caractères maximum")
    private String titre;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 3000, message = "3000 caractères maximum")
    private String description;

    @Size(max = 1000, message = "1000 caractères maximum")
    private String competencesRequises;

    @NotNull(message = "La durée est obligatoire")
    @Min(value = 1, message = "1 mois minimum")
    @Max(value = 12, message = "12 mois maximum")
    private Integer dureeMois;

    @NotNull(message = "La date de début est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDebut;

    @NotBlank(message = "La localisation est obligatoire")
    private String localisation;

    @PositiveOrZero(message = "La rémunération ne peut pas être négative")
    private Double remuneration;   // facultative

    @NotNull(message = "Choisissez un type de stage")
    private TypeStage type;

    @NotNull(message = "Choisissez un mode de travail")
    private ModeTravail modeTravail = ModeTravail.SUR_SITE;

    private String niveauEtudes;

    private Long categorieId;      // facultative
}