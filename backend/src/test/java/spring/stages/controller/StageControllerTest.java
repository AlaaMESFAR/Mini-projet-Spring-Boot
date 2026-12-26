package spring.stages.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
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
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import spring.stages.model.Etape;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;

public class StageControllerTest extends ControllerTest {

    private static final String BASE = "/admin/stages";

    private MockHttpSession admin;

    @BeforeEach
    public void ouvrirLaSession() throws Exception {
        admin = sessionAdmin();
    }

    @Test
    public void reserveAladmin() throws Exception {
        verifierReserveAdmin(BASE);
    }

    @Test
    public void lesPagesInexistantesMontrentUnePageExistante() throws Exception {
        verifierPagesInexistantes(BASE, "Application web");
    }

    @Test
    public void supprimerLaDerniereLigneMontreLaPagePrecedente() throws Exception {
        Long id = null;
        for (int i = 1; i <= 5; i++) {
            Stage donnees = nouveauStage();
            donnees.setSujet("Projet" + i);
            Etudiant etudiant = creerEtudiant("etudiant" + i, triki);
            id = stageService.ajouter(donnees, etudiant.getId(), entreprise.getId()).getId();
        }
        relireDepuisMySQL();

        verifierSuppressionDerniereLigne(BASE, id, "Projet4");
    }

    @Test
    public void laListeMontreLesNomsEtLetat() throws Exception {
        mockMvc.perform(get(BASE + "/index").session(admin))
                .andExpect(content().string(containsString("Prenom sami")))
                .andExpect(content().string(containsString("Sofrecom")))
                .andExpect(content().string(containsString("Prenom triki")))
                .andExpect(content().string(containsString("En cours")))
                .andExpect(content().string(not(containsString("Terminé"))))
                .andExpect(content().string(containsString(
                        "étapes, réunions, observations et livrables seront aussi supprimés")));

        terminerLeStageDeSami();

        mockMvc.perform(get(BASE + "/index").session(admin))
                .andExpect(content().string(containsString("En cours")))
                .andExpect(content().string(containsString("Terminé")));
    }

    @Test
    public void chercherParSujet() throws Exception {
        Stage donnees = nouveauStage();
        donnees.setSujet("Robotique");
        stageService.modifier(stageLeila.getId(), donnees, entreprise.getId());
        relireDepuisMySQL();

        mockMvc.perform(get(BASE + "/index?motCle=Robot").session(admin))
                .andExpect(content().string(containsString("Prenom leila")))
                .andExpect(content().string(not(containsString("Prenom sami"))));
    }

    @Test
    public void leFormulaireProposeSeulementLesEtudiantsSansStage() throws Exception {
        creerEtudiant("nouveau", triki);
        relireDepuisMySQL();

        mockMvc.perform(get(BASE + "/form").session(admin))
                .andExpect(content().string(containsString("Prenom nouveau")))
                .andExpect(content().string(containsString("Sofrecom")))
                .andExpect(content().string(not(containsString("Prenom sami"))));
    }

    @Test
    public void unMessageRemplaceLeFormulaireSiUneListeEstVide() throws Exception {
        mockMvc.perform(get(BASE + "/form").session(admin))
                .andExpect(content().string(containsString("Aucun étudiant sans stage")))
                .andExpect(content().string(not(containsString("<select"))));

        creerEtudiant("nouveau", triki);
        stageService.supprimer(stageSami.getId());
        stageService.supprimer(stageLeila.getId());
        entrepriseService.supprimer(entreprise.getId());
        relireDepuisMySQL();

        mockMvc.perform(get(BASE + "/form").session(admin))
                .andExpect(content().string(containsString("Aucune entreprise")))
                .andExpect(content().string(not(containsString("<select"))));
    }

    @Test
    public void ajouterUnStage() throws Exception {
        Long id = creerEtudiant("nouveau", triki).getId();
        relireDepuisMySQL();

        mockMvc.perform(formulaire("/save", "Robotique", "2027-02-01", "2027-06-30")
                .param("etudiantId", "" + id).param("entrepriseId", "" + entreprise.getId()))
                .andExpect(redirectedUrl("index"));
        relireDepuisMySQL();

        assertEquals("Robotique", stageService.trouverPourEtudiant("nouveau").getSujet());
        assertEquals(4, etapeService.listerPourEtudiant("nouveau").size());
    }

    @Test
    public void lesErreursSontAfficheesEtLaSaisieGardee() throws Exception {
        Long id = creerEtudiant("nouveau", triki).getId();
        relireDepuisMySQL();

        mockMvc.perform(formulaire("/save", "", "2027-02-01", "")
                .param("etudiantId", "" + id).param("entrepriseId", "" + entreprise.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ne doit pas être vide")))
                .andExpect(content().string(containsString("ne doit pas être nul")))
                .andExpect(content().string(containsString("value=\"2027-02-01\"")))
                .andExpect(content().string(containsString("value=\"" + id + "\" selected=\"selected\"")));
        mockMvc.perform(formulaire("/save", "Robotique", "pas-une-date", "2027-06-30"))
                .andExpect(content().string(containsString("Date incorrecte")));
        assertEquals(2, compter("Stage"));
    }

    @Test
    public void lesRefusDuServiceSontAffiches() throws Exception {
        Long id = creerEtudiant("nouveau", triki).getId();
        relireDepuisMySQL();
        String idEntreprise = "" + entreprise.getId();

        mockMvc.perform(formulaire("/save", "Robotique", "2027-06-30", "2027-02-01")
                .param("etudiantId", "" + id).param("entrepriseId", idEntreprise))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("La date de fin est avant la date de début")));
        mockMvc.perform(formulaire("/save", "Robotique", "2027-02-01", "2027-06-30")
                .param("entrepriseId", idEntreprise))
                .andExpect(content().string(containsString("Choisissez un étudiant")));
        mockMvc.perform(formulaire("/save", "Robotique", "2027-02-01", "2027-06-30")
                .param("etudiantId", "" + id))
                .andExpect(content().string(containsString("Choisissez une entreprise")));
        mockMvc.perform(formulaire("/save", "Robotique", "2027-02-01", "2027-06-30")
                .param("etudiantId", "" + sami.getId()).param("entrepriseId", idEntreprise))
                .andExpect(content().string(containsString("Cet étudiant a déjà un stage")));
        assertEquals(2, compter("Stage"));
    }

    @Test
    public void modifierNeChangeJamaisLetudiant() throws Exception {
        Long idNouveau = creerEtudiant("nouveau", triki).getId();
        relireDepuisMySQL();

        mockMvc.perform(formulaire("/update", "Nouveau sujet", "2027-02-01", "2027-06-30")
                .param("id", "" + stageSami.getId()).param("entrepriseId", "" + entreprise.getId())
                .param("etudiantId", "" + idNouveau).param("etudiant", "" + idNouveau)
                .param("etudiant.id", "" + idNouveau))
                .andExpect(redirectedUrl("index"));
        relireDepuisMySQL();

        Stage stage = stageService.trouver(stageSami.getId());
        assertEquals("Nouveau sujet", stage.getSujet());
        assertEquals("sami", stage.getEtudiant().getNom());
    }

    @Test
    public void leFormulaireDeModificationAfficheLeStage() throws Exception {
        mockMvc.perform(get(BASE + "/edit?id=" + stageSami.getId()).session(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Prenom sami")))
                .andExpect(content().string(containsString("Application web")));
        mockMvc.perform(formulaire("/update", "Sujet", "2027-06-30", "2027-02-01")
                .param("id", "" + stageSami.getId()).param("entrepriseId", "" + entreprise.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("La date de fin est avant la date de début")))
                .andExpect(content().string(containsString("Prenom sami")));
    }

    @Test
    public void supprimerSeulementAvecPost() throws Exception {
        String id = "" + stageSami.getId();
        mockMvc.perform(get(BASE + "/delete?page=0&motCle=&id=" + id).session(admin))
                .andExpect(status().isMethodNotAllowed());
        assertEquals(2, compter("Stage"));

        mockMvc.perform(post(BASE + "/delete").session(admin)
                .param("id", id).param("page", "0").param("motCle", ""))
                .andExpect(flash().attribute("message", "Stage supprimé"));
        relireDepuisMySQL();
        assertEquals(1, compter("Stage"));
        assertEquals(4, compter("Etape"));
    }

    @Test
    public void statistiques() throws Exception {
        terminerLeStageDeSami();

        mockMvc.perform(get("/admin/statistiques/index").session(admin))
                .andExpect(status().isOk())
                .andExpect(carte("Stages", 2))
                .andExpect(carte("En cours", 1))
                .andExpect(carte("Terminés", 1))
                .andExpect(ligne("Sofrecom", 2))
                .andExpect(ligne("Prenom triki", 1));
    }

    @Test
    public void lesStatistiquesSontReserveesAladmin() throws Exception {
        for (String username : new String[] { "triki", "sami" }) {
            mockMvc.perform(get("/admin/statistiques/index").session(session(username, "secret")))
                    .andExpect(status().isForbidden());
        }
        mockMvc.perform(get("/admin/statistiques/index")).andExpect(status().isFound());
    }

    private ResultMatcher carte(String titre, int nombre) {
        return content().string(matchesPattern(
                "(?s).*card-header\">" + titre + "</div>\\s*<div class=\"card-body fs-2\">" + nombre + "</div>.*"));
    }

    private ResultMatcher ligne(String nom, int nombre) {
        return content().string(matchesPattern(
                "(?s).*<td>" + nom + "</td>\\s*<td>" + nombre + "</td>.*"));
    }

    private MockHttpServletRequestBuilder formulaire(String action, String sujet, String debut, String fin) {
        return post(BASE + action).session(admin)
                .param("sujet", sujet).param("dateDebut", debut).param("dateFin", fin);
    }

    private void terminerLeStageDeSami() {
        for (Etape etape : etapesDeSami()) {
            etapeService.declarerAvancement(etape.getId(), 100, "Fini", "sami");
            etapeService.valider(etape.getId(), "triki");
        }
        relireDepuisMySQL();
    }
}
