package spring.stages.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import spring.stages.model.Stage;

public interface StageRepository extends JpaRepository<Stage, Long> {

    Page<Stage> findBySujetLike(String motCle, Pageable pageable);

    long countBySujetLike(String motCle);

    Optional<Stage> findByEtudiantUserUsername(String username);

    boolean existsByEtudiantId(Long etudiantId);

    boolean existsByEntrepriseId(Long entrepriseId);

    // Finished = no step is still waiting for validation
    @Query("select count(s) from Stage s where s.etapes is not empty"
            + " and not exists (select e from Etape e where e.stage = s and e.validee = false)")
    long compterStagesTermines();
}
