package ma.ensaj.stages.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "stages")
@Getter
@Setter
@NoArgsConstructor
public class Stage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "candidature_id", unique = true)
    private Candidature candidature;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDebut;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateFin;

    private String encadrantEntreprise;   // nom de l'encadrant côté entreprise

    @ManyToOne
    @JoinColumn(name = "encadrant_pedagogique_id")
    private Utilisateur encadrantPedagogique;   // un utilisateur de rôle RESPONSABLE

    private String rapport;   // chemin du rapport PDF

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutStage statut = StatutStage.EN_COURS;
}