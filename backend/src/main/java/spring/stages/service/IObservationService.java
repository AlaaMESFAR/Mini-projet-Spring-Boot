package spring.stages.service;

import java.util.List;

import spring.stages.model.Observation;

public interface IObservationService {

    List<Observation> listerPourEtudiant(String username);

    List<Observation> listerPourEnseignant(Long stageId, String username);

    // By the teacher. The date is today.
    Observation ajouter(Long stageId, Observation donnees, String username);
}
