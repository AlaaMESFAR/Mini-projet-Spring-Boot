package spring.stages.service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import spring.stages.model.Observation;
import spring.stages.model.Stage;
import spring.stages.repository.ObservationRepository;

@Service
@Transactional
public class ObservationServiceImpl implements IObservationService {

    @Autowired
    private ObservationRepository observationRepos;

    @Autowired
    private IStageService stageService;

    @Override
    public List<Observation> listerPourEtudiant(String username) {
        Stage stage = stageService.trouverPourEtudiant(username);
        return observationRepos.findByStageIdOrderById(stage.getId());
    }

    @Override
    public List<Observation> listerPourEnseignant(Long stageId, String username) {
        Stage stage = stageService.trouverPourEnseignant(stageId, username);
        return observationRepos.findByStageIdOrderById(stage.getId());
    }

    @Override
    public Observation ajouter(Long stageId, Observation donnees, String username) {
        Stage stage = stageService.trouverPourEnseignant(stageId, username);
        Observation observation = new Observation(new Date(), donnees.getContenu(),
                donnees.getRecommandation(), stage);
        stage.getObservations().add(observation);
        return observationRepos.save(observation);
    }
}
