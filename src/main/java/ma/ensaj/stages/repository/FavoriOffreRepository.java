package ma.ensaj.stages.repository;

import ma.ensaj.stages.entity.FavoriOffre;
import ma.ensaj.stages.entity.OffreStage;
import ma.ensaj.stages.entity.ProfilEtudiant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriOffreRepository extends JpaRepository<FavoriOffre, Long> {

    List<FavoriOffre> findByEtudiantOrderByDateAjoutDesc(ProfilEtudiant etudiant);

    Optional<FavoriOffre> findByEtudiantAndOffre(ProfilEtudiant etudiant, OffreStage offre);
}
