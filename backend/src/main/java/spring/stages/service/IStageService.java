package spring.stages.service;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.stages.model.Stage;

public interface IStageService {

    // For the admin: no ownership check
    Page<Stage> chercher(String motCle, int page);

    List<Stage> listerTous();

    Stage trouver(Long id);

    Stage ajouter(Stage donnees, Long etudiantId, Long entrepriseId);

    // The student of a stage never changes
    Stage modifier(Long id, Stage donnees, Long entrepriseId);

    void supprimer(Long id);

    // For the teacher: refused if the stage is not one of their students'
    Stage trouverPourEnseignant(Long id, String username);

    // For the student: their own stage
    Stage trouverPourEtudiant(String username);
}
