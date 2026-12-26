package spring.stages.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import spring.stages.exception.IntrouvableException;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.repository.ReunionRepository;

@Service
@Transactional
public class ReunionServiceImpl implements IReunionService {

    @Autowired
    private ReunionRepository reunionRepos;

    @Autowired
    private IStageService stageService;

    @Override
    public List<Reunion> listerPourEnseignant(Long stageId, String username) {
        Stage stage = stageService.trouverPourEnseignant(stageId, username);
        return reunionRepos.findByStageIdOrderById(stage.getId());
    }

    @Override
    public Reunion trouver(Long id, String username) {
        Reunion reunion = reunionRepos.findById(id)
                .orElseThrow(() -> new IntrouvableException("Réunion introuvable"));
        stageService.trouverPourEnseignant(reunion.getStage().getId(), username);
        return reunion;
    }

    @Override
    public Reunion ajouter(Long stageId, Reunion donnees, String username) {
        Stage stage = stageService.trouverPourEnseignant(stageId, username);
        // A new object: an id sent by the form cannot overwrite an existing meeting
        Reunion reunion = new Reunion(donnees.getDate(), donnees.getSujet(), donnees.getCompteRendu(), stage);
        stage.getReunions().add(reunion);
        return reunionRepos.save(reunion);
    }

    @Override
    public Reunion modifier(Long id, Reunion donnees, String username) {
        Reunion reunion = trouver(id, username);
        reunion.setDate(donnees.getDate());
        reunion.setSujet(donnees.getSujet());
        reunion.setCompteRendu(donnees.getCompteRendu());
        return reunionRepos.save(reunion);
    }

    @Override
    public void supprimer(Long id, String username) {
        Reunion reunion = trouver(id, username);
        // The stage must forget the meeting, or its cascade would save it again
        reunion.getStage().getReunions().remove(reunion);
        reunionRepos.delete(reunion);
    }
}
