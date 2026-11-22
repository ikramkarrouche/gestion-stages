package ma.ensaj.stages.repository;

import ma.ensaj.stages.entity.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    boolean existsByNomIgnoreCase(String nom);

    List<Categorie> findAllByOrderByNomAsc();
}