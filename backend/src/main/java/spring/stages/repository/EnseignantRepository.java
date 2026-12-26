package spring.stages.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import spring.stages.model.Enseignant;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    Page<Enseignant> findByNomLike(String motCle, Pageable pageable);

    long countByNomLike(String motCle);

    // left join: a teacher without students is counted as 0
    @Query("select concat(en.prenom, ' ', en.nom), count(et) from Enseignant en"
            + " left join Etudiant et on et.enseignant = en"
            + " group by en.id, en.prenom, en.nom order by en.nom")
    List<Object[]> compterEtudiantsParEnseignant();

    // Is this email used by someone other than this user?
    boolean existsByEmailAndUserUsernameNot(String email, String username);
}
