package spring.stages.service;

import java.util.List;

import spring.stages.model.Etape;

public interface IEtapeService {

    List<Etape> listerPourEtudiant(String username);

    List<Etape> listerPourEnseignant(Long stageId, String username);

    // The step of this student, refused if it is already validated
    Etape trouverModifiable(Long id, String username);

    // By the student, on their own stage
    Etape declarerAvancement(Long id, int pourcentage, String commentaire, String username);

    // By the teacher, on a stage of their students
    Etape valider(Long id, String username);
}
