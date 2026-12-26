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

import spring.stages.model.Etudiant;
import spring.stages.model.Livrable;
import spring.stages.service.ILivrableService;

public class LivrableControllerTest extends ControllerTest {

    private static final String BASE = "/etudiant/livrables";

    @Autowired
    private ILivrableService livrableService;

    private MockHttpSession etudiant;

    @BeforeEach
    public void ouvrirLaSession() throws Exception {
        etudiant = session("sami", "secret");
    }

    @Test
    public void deposerUnLivrableSurSonStageSeulement() throws Exception {
        mockMvc.perform(get(BASE + "/form").session(etudiant)).andExpect(status().isOk());
        mockMvc.perform(post(BASE + "/save").session(etudiant).param("titre", "Rapport")
                .param("description", "Version 1").param("lien", "https://test.tn/r")
                .param("stage", "" + stageLeila.getId()).param("stageId", "" + stageLeila.getId())
                .param("username", "leila"))
                .andExpect(redirectedUrl("/etudiant/stage"));
        relireDepuisMySQL();

        assertEquals("Rapport", livrableService.listerPourEtudiant("sami").get(0).getTitre());
        assertEquals(0, livrableService.listerPourEtudiant("leila").size());
    }

    @Test
    public void lesErreursSontDansLeFormulaire() throws Exception {
        mockMvc.perform(post(BASE + "/save").session(etudiant).param("titre", "")
                .param("description", "Texte garde").param("lien", "javascript:alert(1)"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ne doit pas être vide")))
                .andExpect(content().string(containsString("doit commencer par http:// ou https://")))
                .andExpect(content().string(containsString("Texte garde")));
        assertEquals(0, compter("Livrable"));
    }

    @Test
    public void sansStageRetourAuMessageSimple() throws Exception {
        Etudiant nouveau = creerEtudiant("nouveau", triki);
        relireDepuisMySQL();
        MockHttpSession session = session(nouveau.getUser().getUsername(), "secret");

        mockMvc.perform(get(BASE + "/form").session(session)).andExpect(redirectedUrl("/etudiant/stage"));
        mockMvc.perform(post(BASE + "/save").session(session).param("titre", "Rapport"))
                .andExpect(redirectedUrl("/etudiant/stage"));
        assertEquals(0, compter("Livrable"));
    }
}
