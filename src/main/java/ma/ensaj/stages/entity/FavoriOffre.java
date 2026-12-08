package ma.ensaj.stages.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "favoris_offres", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"etudiant_id", "offre_id"})
})
@Getter
@Setter
@NoArgsConstructor
public class FavoriOffre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private ProfilEtudiant etudiant;

    @ManyToOne(optional = false)
    @JoinColumn(name = "offre_id", nullable = false)
    private OffreStage offre;

    @Column(nullable = false)
    private LocalDateTime dateAjout = LocalDateTime.now();
}
