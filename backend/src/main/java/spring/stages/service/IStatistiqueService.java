package spring.stages.service;

import java.util.List;

public interface IStatistiqueService {

    long compterStages();

    long compterStagesTermines();

    long compterStagesEnCours();

    // Each line contains a name and a number
    List<Object[]> compterStagesParEntreprise();

    List<Object[]> compterEtudiantsParEnseignant();
}
