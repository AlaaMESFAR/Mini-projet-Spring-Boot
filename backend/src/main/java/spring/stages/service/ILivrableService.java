package spring.stages.service;

import java.util.List;

import spring.stages.model.Livrable;

public interface ILivrableService {

    List<Livrable> listerPourEtudiant(String username);

    List<Livrable> listerPourEnseignant(Long stageId, String username);

    // By the student, on their own stage. The date is today.
    Livrable ajouter(Livrable donnees, String username);
}
