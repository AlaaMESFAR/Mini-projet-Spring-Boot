package spring.stages.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;

import spring.stages.model.Etape;

public class EtapeControllerTest extends ControllerTest {

    private MockHttpSession enseignant;
    private MockHttpSession etudiant;
    private Long id;
    private Long idLeila;

    @BeforeEach
    public void ouvrirLesSessions() throws Exception {
        enseignant = session("triki", "secret");
        etudiant = session("sami", "secret");
        id = etapesDeSami().get(0).getId();
        idLeila = etapeService.listerPourEtudiant("leila").get(0).getId();
        relireDepuisMySQL();
    }

    @Test
    public void declarerUnAvancement() throws Exception {
        mockMvc.perform(get("/etudiant/etapes/edit?id=" + id).session(etudiant))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Démarrage")));

        declarer(id, "40").andExpect(redirectedUrl("/etudiant/stage"))
                .andExpect(flash().attribute("message", "Avancement enregistré"));

        assertEquals(40, relire().getPourcentage());
        assertEquals("Mon commentaire", relire().getCommentaire());
    }

    @Test
    public void lesErreursSontDansLeFormulaire() throws Exception {
        for (String valeur : new String[] { "101", "-1", "abc", "" }) {
            declarer(id, valeur).andExpect(status().isOk())
                    .andExpect(content().string(containsString("class=\"red\">")))
                    .andExpect(content().string(containsString("Démarrage")))
                    .andExpect(content().string(containsString("Mon commentaire")));
        }
        declarer(id, "abc").andExpect(content().string(containsString("Nombre incorrect")));
        assertEquals(0, relire().getPourcentage());
    }

    @Test
    public void letudiantNeChangePasLetapeDunAutre() throws Exception {
        mockMvc.perform(get("/etudiant/etapes/edit?id=" + idLeila).session(etudiant))
                .andExpect(status().isForbidden());
        declarer(idLeila, "40").andExpect(status().isForbidden());
        // Same refusal when the form also has an error
        declarer(idLeila, "101").andExpect(status().isForbidden());
        relireDepuisMySQL();

        assertEquals(0, etapeService.listerPourEtudiant("leila").get(0).getPourcentage());
    }

    @Test
    public void lesChampsAjoutesSontIgnores() throws Exception {
        mockMvc.perform(post("/etudiant/etapes/update").session(etudiant)
                .param("id", "" + id).param("pourcentage", "40").param("commentaire", "Mon commentaire")
                .param("etape", "" + idLeila).param("validee", "true").param("libelle", "Pirate")
                .param("stage", "" + stageLeila.getId()).param("username", "leila"))
                .andExpect(redirectedUrl("/etudiant/stage"));

        Etape etape = relire();
        assertEquals(40, etape.getPourcentage());
        assertEquals("Démarrage", etape.getLibelle());
        assertFalse(etape.isValidee());
        assertEquals(0, etapeService.listerPourEtudiant("leila").get(0).getPourcentage());
    }

    @Test
    public void uneEtapeValideeNeSeModifiePlus() throws Exception {
        terminer();
        valider(id);
        relireDepuisMySQL();

        mockMvc.perform(get("/etudiant/etapes/edit?id=" + id).session(etudiant))
                .andExpect(redirectedUrl("/etudiant/stage"))
                .andExpect(flash().attribute("erreur", "Cette étape est déjà validée"));
        declarer(id, "10").andExpect(flash().attribute("erreur", "Cette étape est déjà validée"));
        declarer(id, "101").andExpect(flash().attribute("erreur", "Cette étape est déjà validée"));
        assertEquals(100, relire().getPourcentage());
        mockMvc.perform(get("/etudiant/stage").session(etudiant))
                .andExpect(content().string(not(containsString("/etapes/edit?id=" + id + "\""))));
    }

    @Test
    public void leBoutonValiderApparaitSeulementA100() throws Exception {
        verifierBouton(false);
        terminer();
        verifierBouton(true);

        valider(id).andExpect(redirectedUrl("/enseignant/stages/detail?id=" + stageSami.getId()))
                .andExpect(flash().attribute("message", "Étape validée"));
        assertTrue(relire().isValidee());
        verifierBouton(false);
    }

    @Test
    public void leServiceRefuseDeValiderAvant100() throws Exception {
        valider(id).andExpect(redirectedUrl("/enseignant/stages/detail?id=" + stageSami.getId()))
                .andExpect(flash().attributeExists("erreur"));
        assertFalse(relire().isValidee());
    }

    @Test
    public void lenseignantNeValidePasLetapeDunAutre() throws Exception {
        etapeService.declarerAvancement(idLeila, 100, "", "leila");
        relireDepuisMySQL();

        valider(idLeila).andExpect(status().isForbidden());
        relireDepuisMySQL();
        assertFalse(etapeService.listerPourEtudiant("leila").get(0).isValidee());
    }

    @Test
    public void uneModificationSeFaitSeulementAvecPost() throws Exception {
        mockMvc.perform(get("/enseignant/etapes/valider?id=" + id + "&stageId=1").session(enseignant))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(get("/etudiant/etapes/update?id=" + id + "&pourcentage=5").session(etudiant))
                .andExpect(status().isMethodNotAllowed());
    }

    private ResultActions declarer(Long idEtape, String pourcentage) throws Exception {
        return mockMvc.perform(post("/etudiant/etapes/update").session(etudiant)
                .param("id", "" + idEtape).param("pourcentage", pourcentage)
                .param("commentaire", "Mon commentaire"));
    }

    private ResultActions valider(Long idEtape) throws Exception {
        return mockMvc.perform(post("/enseignant/etapes/valider").session(enseignant)
                .param("id", "" + idEtape).param("stageId", "" + stageSami.getId()));
    }

    private void verifierBouton(boolean visible) throws Exception {
        String page = mockMvc.perform(get("/enseignant/stages/detail?id=" + stageSami.getId()).session(enseignant))
                .andReturn().getResponse().getContentAsString();
        assertEquals(visible, page.contains("/enseignant/etapes/valider"));
    }

    private void terminer() {
        etapeService.declarerAvancement(id, 100, "Fini", "sami");
        relireDepuisMySQL();
    }

    private Etape relire() {
        relireDepuisMySQL();
        return etapesDeSami().get(0);
    }
}
