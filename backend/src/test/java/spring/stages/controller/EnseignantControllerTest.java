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

import spring.stages.model.Enseignant;

public class EnseignantControllerTest extends ControllerTest {

    private static final String BASE = "/admin/enseignants";

    private MockHttpSession admin;

    @BeforeEach
    public void ouvrirLaSession() throws Exception {
        admin = sessionAdmin();
    }

    @Test
    public void lesPagesInexistantesMontrentUnePageExistante() throws Exception {
        verifierPagesInexistantes(BASE, "triki@test.tn");
    }

    @Test
    public void supprimerLaDerniereLigneMontreLaPagePrecedente() throws Exception {
        for (int i = 1; i <= 4; i++) {
            creerEnseignant("prof" + i);
        }
        Long id = creerEnseignant("zzz").getId();
        relireDepuisMySQL();

        verifierSuppressionDerniereLigne(BASE, id, "triki@test.tn");
    }

    @Test
    public void unAjoutSansUsernameMontreUneErreur() throws Exception {
        mockMvc.perform(post(BASE + "/save").session(admin)
                .param("nom", "Zied").param("prenom", "P").param("email", "zied@test.tn"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("sont obligatoires")));
        assertEquals(2, compter("Enseignant"));
    }

    @Test
    public void reserveAladmin() throws Exception {
        verifierReserveAdmin(BASE);
    }

    @Test
    public void ajouterPuisChercher() throws Exception {
        mockMvc.perform(post(BASE + "/save").session(admin)
                .param("nom", "Zied").param("prenom", "P").param("email", "zied@test.tn")
                .param("user.username", "zied").param("motDePasse", "secret"))
                .andExpect(redirectedUrl("index"));
        relireDepuisMySQL();

        mockMvc.perform(get(BASE + "/index?motCle=Zi").session(admin))
                .andExpect(content().string(containsString("zied@test.tn")))
                .andExpect(content().string(not(containsString("triki@test.tn"))));
        Enseignant zied = enseignantService.chercher("Zied", 0).getContent().get(0);
        assertEquals("ENSEIGNANT", zied.getUser().getRoles().iterator().next().getRole());
    }

    @Test
    public void lesErreursSontDansLeFormulaire() throws Exception {
        mockMvc.perform(post(BASE + "/save").session(admin)
                .param("nom", "").param("prenom", "Prenom tape").param("email", "z@test.tn")
                .param("user.username", "zied").param("motDePasse", "secret"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ne doit pas être vide")))
                .andExpect(content().string(containsString("Prenom tape")));
        mockMvc.perform(post(BASE + "/save").session(admin)
                .param("nom", "Zied").param("prenom", "P").param("email", "sami@test.tn")
                .param("user.username", "zied").param("motDePasse", "secret"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cet email est déjà utilisé")));
    }

    @Test
    public void modifier() throws Exception {
        mockMvc.perform(get(BASE + "/edit?id=" + triki.getId()).session(admin)).andExpect(status().isOk());
        mockMvc.perform(post(BASE + "/update").session(admin).param("id", "" + triki.getId())
                .param("nom", "Triki2").param("prenom", "P").param("email", "triki@test.tn")
                .param("motDePasse", ""))
                .andExpect(redirectedUrl("index"));
        relireDepuisMySQL();

        assertEquals("Triki2", enseignantService.trouver(triki.getId()).getNom());
    }

    @Test
    public void refuserDeSupprimerAvecDesEtudiants() throws Exception {
        mockMvc.perform(post(BASE + "/delete").session(admin)
                .param("id", "" + triki.getId()).param("page", "0").param("motCle", ""))
                .andExpect(flash().attribute("erreur",
                        "Cet enseignant encadre des étudiants : suppression impossible"));
    }
}
