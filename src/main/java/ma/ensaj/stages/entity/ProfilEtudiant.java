package ma.ensaj.stages.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "profils_etudiants")
@Getter
@Setter
@NoArgsConstructor
public class ProfilEtudiant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "utilisateur_id", unique = true)
    private Utilisateur utilisateur;

    private String photo;          // chemin du fichier image
    private String cv;             // chemin du fichier PDF
    private String formation;      // ex : Cycle ingénieur ISIC
    private String niveauEtudes;   // ex : Bac+4
    private String etablissement;
    private String specialite;

    @Column(length = 1200)
    private String description;

    private String ville;
    private boolean mobilite;
    private String disponibilite;
    private String typeStageRecherche;
    private boolean visibleAuxEntreprises;

    @ManyToMany
    @JoinTable(name = "etudiant_competences",
            joinColumns = @JoinColumn(name = "profil_id"),
            inverseJoinColumns = @JoinColumn(name = "competence_id"))
    private Set<Competence> competences = new HashSet<>();
}