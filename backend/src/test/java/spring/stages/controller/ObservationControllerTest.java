package spring.stages.controller;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;

import spring.stages.model.Observation;
import spring.stages.service.IObservationService;

public class ObservationControllerTest extends ControllerTest {

    private static final String BASE = "/enseignant/observations";

    @Autowired
    private IObservationService observationService;

    private MockHttpSession enseignant;

    @BeforeEach
    public void ouvrirLaSession() throws Exception {
        enseignant = session("triki", "secret");
    }

    @Test
    public void ajouterUneObservation() throws Exception {
        mockMvc.perform(get(BASE + "/form?stageId=" + stageSami.getId()).session(enseignant))
                .andExpect(content().string(containsString("Prenom sami")));
        mockMvc.perform(post(BASE + "/save").session(enseignant).param("stageId", "" + stageSami.getId())
                .param("contenu", "Bon travail").param("recommandation", "Continuez"))
                .andExpect(redirectedUrl("/enseignant/stages/detail?id=" + stageSami.getId()));
        relireDepuisMySQL();

        Observation observation = observationService.listerPourEtudiant("sami").get(0);
        assertEquals("Bon travail", observation.getContenu());
        assertEquals("Continuez", observation.getRecommandation());
    }

    @Test
    public void lesErreursSontDansLeFormulaire() throws Exception {
        mockMvc.perform(post(BASE + "/save").session(enseignant).param("stageId", "" + stageSami.getId())
                .param("contenu", "").param("recommandation", "Texte garde"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ne doit pas être vide")))
                .andExpect(content().string(containsString("Texte garde")));
        assertEquals(0, compter("Observation"));
    }

    @Test
    public void lenseignantNecritPasSurLeStageDunAutre() throws Exception {
        String stage = "" + stageLeila.getId();
        mockMvc.perform(get(BASE + "/form?stageId=" + stage).session(enseignant)).andExpect(status().isForbidden());
        for (String contenu : new String[] { "Pirate", "" }) {
            mockMvc.perform(post(BASE + "/save").session(enseignant).param("stageId", stage)
                    .param("contenu", contenu)).andExpect(status().isForbidden());
        }
        assertEquals(0, compter("Observation"));
    }
}
