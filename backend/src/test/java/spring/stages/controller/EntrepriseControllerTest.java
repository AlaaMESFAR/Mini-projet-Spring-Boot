package spring.stages.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import spring.stages.model.Entreprise;

public class EntrepriseControllerTest extends ControllerTest {

    private static final String BASE = "/admin/entreprises";

    private MockHttpSession admin;

    @BeforeEach
    public void ouvrirLaSession() throws Exception {
        admin = sessionAdmin();
    }

    @Test
    public void lesPagesInexistantesMontrentUnePageExistante() throws Exception {
        verifierPagesInexistantes(BASE, "Sofrecom");
    }

    @Test
    public void supprimerLaDerniereLigneMontreLaPagePrecedente() throws Exception {
        for (int i = 1; i <= 5; i++) {
            entrepriseService.ajouter(new Entreprise("Entreprise" + i, "", "", ""));
        }
        Long id = entrepriseService.ajouter(new Entreprise("Zzz", "", "", "")).getId();
        relireDepuisMySQL();

        verifierSuppressionDerniereLigne(BASE, id, "Sofrecom");
    }

    @Test
    public void reserveAladmin() throws Exception {
        verifierReserveAdmin(BASE);
    }

    @Test
    public void ajouterPuisChercher() throws Exception {
        mockMvc.perform(get(BASE + "/form").session(admin)).andExpect(status().isOk());
        mockMvc.perform(post(BASE + "/save").session(admin)
                .param("nom", "Vermeg").param("adresse", "Tunis").param("email", "").param("telephone", ""))
                .andExpect(redirectedUrl("index"));

        mockMvc.perform(get(BASE + "/index?motCle=Ver").session(admin))
                .andExpect(content().string(containsString("Vermeg")))
                .andExpect(content().string(not(containsString("Sofrecom"))));
    }

    @Test
    public void lesErreursSontDansLeFormulaire() throws Exception {
        mockMvc.perform(post(BASE + "/save").session(admin)
                .param("nom", "").param("adresse", "Adresse tapee").param("email", "faux").param("telephone", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ne doit pas être vide")))
                .andExpect(content().string(containsString("adresse électronique")))
                .andExpect(content().string(containsString("Adresse tapee")));
        assertEquals(1, compter("Entreprise"));
    }

    @Test
    public void modifier() throws Exception {
        mockMvc.perform(get(BASE + "/edit?id=" + entreprise.getId()).session(admin)).andExpect(status().isOk());
        mockMvc.perform(post(BASE + "/update").session(admin).param("id", "" + entreprise.getId())
                .param("nom", "Sofrecom Tunisie").param("adresse", "").param("email", "").param("telephone", ""))
                .andExpect(redirectedUrl("index"));

        assertEquals("Sofrecom Tunisie", entrepriseService.trouver(entreprise.getId()).getNom());
    }

    @Test
    public void refuserDeSupprimerAvecUnStage() throws Exception {
        mockMvc.perform(post(BASE + "/delete").session(admin)
                .param("id", "" + entreprise.getId()).param("page", "0").param("motCle", ""))
                .andExpect(flash().attribute("erreur", "Cette entreprise a un stage : suppression impossible"));
    }
}
