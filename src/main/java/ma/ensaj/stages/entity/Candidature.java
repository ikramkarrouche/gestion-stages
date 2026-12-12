package ma.ensaj.stages.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "candidatures",
        uniqueConstraints = @UniqueConstraint(columnNames = {"etudiant_id", "offre_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "etudiant_id")
    private ProfilEtudiant etudiant;

    @ManyToOne(optional = false)
    @JoinColumn(name = "offre_id")
    private OffreStage offre;

    private String cv;

    @Column(length = 3000)
    private String lettreMotivation;

    private LocalDateTime dateCandidature = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutCandidature statut = StatutCandidature.ENVOYEE;
}