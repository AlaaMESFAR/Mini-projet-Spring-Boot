package spring.stages.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;

import spring.stages.model.Livrable;
import spring.stages.model.Observation;
import spring.stages.model.Reunion;
import spring.stages.service.ILivrableService;
import spring.stages.service.IObservationService;
import spring.stages.service.IReunionService;

public class SuiviControllerTest extends ControllerTest {

    @Autowired
    private ILivrableService livrableService;

    @Autowired
    private IReunionService reunionService;

    @Autowired
    private IObservationService observationService;

    private MockHttpSession enseignant;
    private MockHttpSession etudiant;

    @BeforeEach
    public void ouvrirLesSessions() throws Exception {
        enseignant = session("triki", "secret");
        etudiant = session("sami", "secret");
    }

    @Test
    public void lenseignantVoitSeulementSesEtudiants() throws Exception {
        creerEtudiant("nouveau", triki);
        relireDepuisMySQL();

        mockMvc.perform(get("/enseignant/etudiants/index").session(enseignant))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Prenom sami")))
                .andExpect(content().string(containsString("Application web")))
                .andExpect(content().string(containsString("En cours")))
                .andExpect(content().string(containsString("Prenom nouveau")))
                .andExpect(content().string(containsString("Pas de stage")))
                .andExpect(content().string(not(containsString("leila"))));
    }

    @Test
    public void lenseignantVoitToutLeSuivi() throws Exception {
        ajouterLeSuivi();

        mockMvc.perform(get("/enseignant/stages/detail?id=" + stageSami.getId()).session(enseignant))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Démarrage")))
                .andExpect(content().string(containsString("Mon rapport")))
                .andExpect(content().string(containsString("Point du mois")))
                .andExpect(content().string(containsString("Bon travail")));
    }

    @Test
    public void lenseignantNeVoitPasLeStageDunAutre() throws Exception {
        mockMvc.perform(get("/enseignant/stages/detail?id=" + stageLeila.getId()).session(enseignant))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/enseignant/stages/detail?id=999999").session(enseignant))
                .andExpect(status().isNotFound());
    }

    @Test
    public void letudiantVoitSonStageSansLesReunions() throws Exception {
        ajouterLeSuivi();

        mockMvc.perform(get("/etudiant/stage").session(etudiant))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Application web")))
                .andExpect(content().string(containsString("Sofrecom")))
                .andExpect(content().string(containsString("Prenom triki")))
                .andExpect(content().string(containsString("Démarrage")))
                .andExpect(content().string(containsString("Mon rapport")))
                .andExpect(content().string(containsString("Bon travail")))
                .andExpect(content().string(containsString("Continuez")))
                .andExpect(content().string(not(containsString("Point du mois"))))
                .andExpect(content().string(not(containsString("Réunion"))));
    }

    @Test
    public void unIdOuUnNomDansLurlNeChangePasLetudiant() throws Exception {
        Observation secrete = new Observation(null, "Pour leila seulement", "", null);
        observationService.ajouter(stageLeila.getId(), secrete, "autre");
        relireDepuisMySQL();

        mockMvc.perform(get("/etudiant/stage?username=leila&stage=" + stageLeila.getId()
                + "&id=" + stageLeila.getId()).session(etudiant))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Pour leila seulement"))));
    }

    @Test
    public void sansStageUnMessageSimple() throws Exception {
        creerEtudiant("nouveau", triki);
        relireDepuisMySQL();

        mockMvc.perform(get("/etudiant/stage").session(session("nouveau", "secret")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("pas encore de stage")));
    }

    @Test
    public void unLienSouvreDansUnNouvelOngletSansRisque() throws Exception {
        ajouterLeSuivi();
        String lien = "(?s).*href=\"https://test.tn/r\"\\s+target=\"_blank\" rel=\"noopener noreferrer\".*";

        mockMvc.perform(get("/etudiant/stage").session(etudiant))
                .andExpect(content().string(matchesPattern(lien)));
        mockMvc.perform(get("/enseignant/stages/detail?id=" + stageSami.getId()).session(enseignant))
                .andExpect(content().string(matchesPattern(lien)));
    }

    @Test
    public void leTexteSaisiNestJamaisDuHtml() throws Exception {
        Livrable livrable = new Livrable("<script>alert(1)</script>", "", "", null, null);
        livrableService.ajouter(livrable, "sami");
        relireDepuisMySQL();

        mockMvc.perform(get("/enseignant/stages/detail?id=" + stageSami.getId()).session(enseignant))
                .andExpect(content().string(containsString("&lt;script&gt;alert(1)")))
                .andExpect(content().string(not(containsString("<script>alert(1)"))));
    }

    @Test
    public void chaqueEspaceEstReserveAsonRole() throws Exception {
        String[] pagesEnseignant = { "/enseignant/etudiants/index", "/enseignant/stages/detail?id=1",
                "/enseignant/reunions/form?stageId=1", "/enseignant/reunions/edit?id=1",
                "/enseignant/observations/form?stageId=1" };
        String[] pagesEtudiant = { "/etudiant/stage", "/etudiant/etapes/edit?id=1", "/etudiant/livrables/form" };
        String[] actionsEnseignant = { "/enseignant/etapes/valider", "/enseignant/reunions/save",
                "/enseignant/reunions/update", "/enseignant/reunions/delete", "/enseignant/observations/save" };
        String[] actionsEtudiant = { "/etudiant/etapes/update", "/etudiant/livrables/save" };

        verifierRefus(etudiant, pagesEnseignant, actionsEnseignant);
        verifierRefus(enseignant, pagesEtudiant, actionsEtudiant);
        verifierRefus(sessionAdmin(), pagesEnseignant, actionsEnseignant);
        verifierRefus(sessionAdmin(), pagesEtudiant, actionsEtudiant);
        mockMvc.perform(get("/etudiant/stage")).andExpect(status().isFound());
    }

    private void verifierRefus(MockHttpSession session, String[] pages, String[] actions) throws Exception {
        for (String page : pages) {
            mockMvc.perform(get(page).session(session)).andExpect(status().isForbidden());
        }
        for (String action : actions) {
            mockMvc.perform(post(action).session(session).param("id", "1").param("stageId", "1"))
                    .andExpect(status().isForbidden());
        }
    }

    private void ajouterLeSuivi() {
        livrableService.ajouter(new Livrable("Mon rapport", "", "https://test.tn/r", null, null), "sami");
        reunionService.ajouter(stageSami.getId(), new Reunion(new Date(), "Point du mois", "", null), "triki");
        observationService.ajouter(stageSami.getId(),
                new Observation(null, "Bon travail", "Continuez", null), "triki");
        relireDepuisMySQL();
    }
}
