package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import spring.stages.model.Entreprise;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    Page<Entreprise> findByNomLike(String motCle, Pageable pageable);

    long countByNomLike(String motCle);

    // left join: a company without internships is counted as 0
    @Query("select en.nom, count(s) from Entreprise en"
            + " left join Stage s on s.entreprise = en"
            + " group by en.id, en.nom order by en.nom")
    List<Object[]> compterStagesParEntreprise();
}
