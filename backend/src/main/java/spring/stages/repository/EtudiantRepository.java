package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    Page<Etudiant> findByNomLike(String motCle, Pageable pageable);

    List<Etudiant> findByEnseignantUserUsername(String username);

    boolean existsByEnseignantId(Long enseignantId);

    // Is this email used by someone other than this user?
    boolean existsByEmailAndUserUsernameNot(String email, String username);
}
