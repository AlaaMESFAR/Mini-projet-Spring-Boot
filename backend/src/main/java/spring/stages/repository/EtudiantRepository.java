package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import spring.stages.model.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    Page<Etudiant> findByNomLike(String motCle, Pageable pageable);

    long countByNomLike(String motCle);

    List<Etudiant> findByEnseignantUserUsername(String username);

    @Query("select e from Etudiant e where not exists (select s from Stage s where s.etudiant = e)"
            + " order by e.nom, e.id")
    List<Etudiant> trouverSansStage();

    boolean existsByEnseignantId(Long enseignantId);

    // Is this email used by someone other than this user?
    boolean existsByEmailAndUserUsernameNot(String email, String username);
}
