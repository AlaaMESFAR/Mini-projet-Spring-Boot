package spring.stages.controller;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import spring.stages.model.Reunion;
import spring.stages.service.IReunionService;

public class ReunionControllerTest extends ControllerTest {

    private static final String BASE = "/enseignant/reunions";

    @Autowired
    private IReunionService reunionService;

    private MockHttpSession enseignant;
    private String retour;
    private Long id;
    private Long idLeila;

    @BeforeEach
    public void preparerDeuxReunions() throws Exception {
        enseignant = session("triki", "secret");
        retour = "/enseignant/stages/detail?id=" + stageSami.getId();
        id = reunionService.ajouter(stageSami.getId(), new Reunion(new Date(), "Suivi", "", null), "triki").getId();
        idLeila = reunionService.ajouter(stageLeila.getId(),
                new Reunion(new Date(), "Secret de leila", "", null), "autre").getId();
        relireDepuisMySQL();
    }

    @Test
    public void ajouterModifierEtSupprimer() throws Exception {
        mockMvc.perform(get(BASE + "/form?stageId=" + stageSami.getId()).session(enseignant))
                .andExpect(content().string(containsString("Prenom sami")));
        mockMvc.perform(formulaire("/save", "2027-03-01", "Point").param("stageId", "" + stageSami.getId()))
                .andExpect(redirectedUrl(retour));
        relireDepuisMySQL();
        assertEquals("Point", reunions().get(1).getSujet());

        mockMvc.perform(get(BASE + "/edit?id=" + id).session(enseignant))
                .andExpect(content().string(containsString("value=\"Suivi\"")));
        mockMvc.perform(formulaire("/update", "2027-03-02", "Bilan").param("id", "" + id))
                .andExpect(redirectedUrl(retour));
        relireDepuisMySQL();
        assertEquals("Bilan", reunions().get(0).getSujet());

        mockMvc.perform(formulaire("/delete", "", "").param("id", "" + id)
                .param("stageId", "" + stageSami.getId())).andExpect(redirectedUrl(retour));
        relireDepuisMySQL();
        assertEquals(1, reunions().size());
    }

    @Test
    public void lesErreursSontDansLeFormulaire() throws Exception {
        mockMvc.perform(formulaire("/save", "pas-une-date", "").param("stageId", "" + stageSami.getId())
                .param("compteRendu", "Texte garde"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Date incorrecte")))
                .andExpect(content().string(containsString("ne doit pas être vide")))
                .andExpect(content().string(containsString("Texte garde")));
        mockMvc.perform(formulaire("/update", "", "Bilan").param("id", "" + id))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ne doit pas être nul")))
                .andExpect(content().string(containsString("value=\"" + id + "\"")));
        relireDepuisMySQL();
        assertEquals("Suivi", reunions().get(0).getSujet());
    }

    @Test
    public void lenseignantNeToucheJamaisLesReunionsDunAutre() throws Exception {
        String stage = "" + stageLeila.getId();
        mockMvc.perform(get(BASE + "/form?stageId=" + stage).session(enseignant)).andExpect(status().isForbidden());
        mockMvc.perform(get(BASE + "/edit?id=" + idLeila).session(enseignant)).andExpect(status().isForbidden());
        for (String sujet : new String[] { "Pirate", "" }) {
            mockMvc.perform(formulaire("/save", "2027-03-01", sujet).param("stageId", stage))
                    .andExpect(status().isForbidden());
            mockMvc.perform(formulaire("/update", "2027-03-01", sujet).param("id", "" + idLeila))
                    .andExpect(status().isForbidden());
        }
        mockMvc.perform(formulaire("/delete", "", "").param("id", "" + idLeila)
                .param("stageId", "" + stageSami.getId())).andExpect(status().isForbidden());
        relireDepuisMySQL();

        List<Reunion> reunions = reunionService.listerPourEnseignant(stageLeila.getId(), "autre");
        assertEquals(1, reunions.size());
        assertEquals("Secret de leila", reunions.get(0).getSujet());
    }

    // "reunion" is also the name of the model attribute: Spring could load the meeting with this id
    @Test
    public void lesChampsAjoutesSontIgnores() throws Exception {
        mockMvc.perform(formulaire("/update", "2027-03-02", "Bilan").param("id", "" + id)
                .param("reunion", "" + idLeila).param("stage", "" + stageLeila.getId()))
                .andExpect(redirectedUrl(retour));
        mockMvc.perform(formulaire("/save", "2027-03-02", "Point").param("stageId", "" + stageSami.getId())
                .param("reunion", "" + idLeila).param("stage", "" + stageLeila.getId()))
                .andExpect(redirectedUrl(retour));
        relireDepuisMySQL();

        assertEquals(2, reunions().size());
        assertEquals("Secret de leila",
                reunionService.listerPourEnseignant(stageLeila.getId(), "autre").get(0).getSujet());
    }

    @Test
    public void supprimerSeulementAvecPost() throws Exception {
        mockMvc.perform(get(BASE + "/delete?stageId=1&id=" + id).session(enseignant))
                .andExpect(status().isMethodNotAllowed());
        assertEquals(1, reunions().size());
    }

    private MockHttpServletRequestBuilder formulaire(String action, String date, String sujet) {
        return post(BASE + action).session(enseignant).param("date", date).param("sujet", sujet);
    }

    private List<Reunion> reunions() {
        return reunionService.listerPourEnseignant(stageSami.getId(), "triki");
    }
}
