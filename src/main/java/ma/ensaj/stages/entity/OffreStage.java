package ma.ensaj.stages.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "offres_stage")
@Getter
@Setter
@NoArgsConstructor
public class OffreStage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(length = 3000)
    private String description;

    @Column(length = 1000)
    private String competencesRequises;

    private Integer dureeMois;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)   // pour les champs <input type="date">
    private LocalDate dateDebut;

    private String localisation;

    private Double remuneration;   // facultative : peut rester vide

    @Enumerated(EnumType.STRING)
    private TypeStage type;

    @Enumerated(EnumType.STRING)
    private ModeTravail modeTravail = ModeTravail.SUR_SITE;

    private String niveauEtudes;

    @ManyToOne
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    @ManyToOne(optional = false)
    @JoinColumn(name = "entreprise_id")
    private Entreprise entreprise;

    private LocalDateTime datePublication = LocalDateTime.now();

    private boolean active = true;   // l'admin peut masquer une offre
}