package spring.stages.service;

import java.util.List;

import spring.stages.model.Reunion;

// Meetings are only for the teacher of the student
public interface IReunionService {

    List<Reunion> listerPourEnseignant(Long stageId, String username);

    Reunion trouver(Long id, String username);

    Reunion ajouter(Long stageId, Reunion donnees, String username);

    Reunion modifier(Long id, Reunion donnees, String username);

    void supprimer(Long id, String username);
}
