package spring.stages.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.EntrepriseRepository;
import spring.stages.repository.StageRepository;

@Service
@Transactional
public class StatistiqueServiceImpl implements IStatistiqueService {

    @Autowired
    private StageRepository stageRepos;

    @Autowired
    private EntrepriseRepository entrepriseRepos;

    @Autowired
    private EnseignantRepository enseignantRepos;

    @Override
    public long compterStages() {
        return stageRepos.count();
    }

    @Override
    public long compterStagesTermines() {
        return stageRepos.compterStagesTermines();
    }

    @Override
    public long compterStagesEnCours() {
        return compterStages() - compterStagesTermines();
    }

    @Override
    public List<Object[]> compterStagesParEntreprise() {
        return entrepriseRepos.compterStagesParEntreprise();
    }

    @Override
    public List<Object[]> compterEtudiantsParEnseignant() {
        return enseignantRepos.compterEtudiantsParEnseignant();
    }
}
