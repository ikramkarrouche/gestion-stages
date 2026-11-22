package ma.ensaj.stages.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "entreprises")
@Getter
@Setter
@NoArgsConstructor
public class Entreprise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "utilisateur_id", unique = true)
    private Utilisateur utilisateur;

    @Column(nullable = false)
    private String nomEntreprise;

    private String logo;

    @Column(length = 2000)
    private String description;

    private String adresse;
    private String secteur;
    private String siteWeb;

    private boolean validee = false;   // passe à true quand l'admin valide
}